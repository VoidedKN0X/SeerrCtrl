package com.vknxworks.seerrctrl

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import com.vknxworks.seerrctrl.data.LockSettings
import com.vknxworks.seerrctrl.data.Prefs
import com.vknxworks.seerrctrl.data.SeerrApi
import com.vknxworks.seerrctrl.data.Session
import com.vknxworks.seerrctrl.data.Settings

/** Tiny service locator. */
object App {
    lateinit var prefs: Prefs
        private set
    lateinit var api: SeerrApi
        private set
    lateinit var session: Session
        private set
    lateinit var settings: Settings
        private set
    lateinit var lock: LockSettings
        private set

    private lateinit var appContext: Context

    /** Text from strings.xml for code that has no Context of its own (data layer, background checks, actions). */
    fun str(@StringRes id: Int, vararg args: Any?): String = appContext.getString(id, *args)

    /** A plural from strings.xml, for code that has no Context of its own. */
    fun plural(@PluralsRes id: Int, count: Int, vararg args: Any?): String = appContext.resources.getQuantityString(id, count, *args)

    /** Seerr took the sign-in: the background check may use it again, and its notification goes. */
    fun signInWorks() = com.vknxworks.seerrctrl.notify.CheckWorker.Refused.end(appContext)

    fun init(ctx: Context) {
        if (::prefs.isInitialized) return
        appContext = ctx.applicationContext
        com.vknxworks.seerrctrl.data.Saved.look(appContext)
        prefs = Prefs(ctx.applicationContext)
        // The Keystore decrypt of the saved session starts now, off the main thread, while the rest of the
        // app starts. The first screen still waits for its result before deciding signed in or not.
        prefs.warmSession()
        settings = Settings(ctx.applicationContext)
        lock = LockSettings(ctx.applicationContext)
        // Background checks need the session while the app is locked, so it's only sealed with notifications off.
        prefs.vault = lock.vault
        prefs.sealWanted = { lock.vault.enabled && !settings.notifyEnabled }
        api = SeerrApi(prefs)
        Thread({ prefs.renewKey() }, "session-key").start()
        session = Session(api)
        com.vknxworks.seerrctrl.notify.UnifiedPush.load(appContext)
    }

    /** The app locked: wipe the lock's key from memory, and the session cookie if it's sealed. */
    fun onLocked() {
        lock.vault.close()
        api.lockDown()
    }

    /** The app unlocked (vault open): read the session again. */
    fun onUnlocked() {
        prefs.sealIfNeeded()
        api.unlocked()
    }

    /** Turns the app lock on with [pin] (or replaces an older PIN) and seals the sign-in. */
    fun enableLock(pin: String) {
        lock.setUp(pin)
        // The PIN counts from here on; what fails now is done at the next unlock.
        prefs.sealIfNeeded()
        // Notifications posted before the lock still show details and Approve/Decline buttons: post them again without.
        runCatching { com.vknxworks.seerrctrl.notify.Notifier.hideDetails(appContext) }
    }

    /**
     * Turns the app lock off (after the PIN was confirmed): the sign-in goes back to Keystore-only encryption first, then
     * the lock's key is forgotten. Throws, with the lock still on, when the sign-in can't be saved now or the app locked.
     */
    fun disableLock() = lock.turnOff(prefs.sealNow, sealAgain = prefs::sealIfNeeded) { prefs.sealSession() }

    /**
     * Notifications on or off. The background checks can only use a session the lock doesn't seal, so that changes too.
     * False when it couldn't just now; the setting is back then.
     */
    fun setNotifications(on: Boolean): Boolean {
        val was = settings.notifyEnabled
        // First, so that a session renewed meanwhile is already written the new way.
        settings.notifyEnabled = on
        if (runCatching { prefs.sealSession() }.isFailure) { settings.notifyEnabled = was; return false }
        return true
    }
}
