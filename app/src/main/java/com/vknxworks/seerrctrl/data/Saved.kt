package com.vknxworks.seerrctrl.data

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.vknxworks.seerrctrl.data.lock.TwicePrefs
import java.io.IOException

/**
 * What SeerrCtrl saves on the phone besides the app lock's own record: each in two places ([TwicePrefs]). When one of them can't
 * be read in either place, that is not "nothing saved": the app shows nothing else and changes nothing until it can be
 * read ([tryAgain]) or you choose to go on without it ([startOver]).
 */
object Saved {
    private var all: List<TwicePrefs> = emptyList()

    /** Something was saved and can't be read. */
    var unreadable by mutableStateOf(false)
        private set

    /** Before anything else is read. */
    fun look(context: Context) {
        all = listOf("seerrctrl", "app_lock", "seerr_settings").map { TwicePrefs.of(context, it) }
        unreadable = all.any { it.unreadable }
        finishLost(all)
    }

    /**
     * The settings were lost while the app lock is on, and "notifications off" isn't saved yet: they count as off. Kept with
     * the sign-in, whose seal depends on it.
     */
    val settingsLost: Boolean get() = all.firstOrNull()?.getBoolean(LOST, false) == true

    /** What you chose yourself is on the disk. */
    fun chosen() {
        if (settingsLost) all[0].edit().remove(LOST).commit()
    }

    /** At the start: what [startNew] couldn't do any more. When it doesn't work now either, the note stays. */
    internal fun finishLost(all: List<TwicePrefs>) {
        if (all.any { it.unreadable } || !all[0].getBoolean(LOST, false)) return
        if (all[2].edit().putBoolean("notify_enabled", false).commit()) all[0].edit().remove(LOST).commit()
    }

    /** False: still not readable. Otherwise the app opens again, so everything is read as at a start. */
    fun tryAgain(context: Context): Boolean {
        all.forEach { it.reload() }
        if (all.any { it.unreadable }) return false
        openAgain(context)
        return true
    }

    /**
     * Your own choice: goes on without what can't be read, which is kept aside. Throws when that can't be saved.
     * [lockOn]: the app lock is on; [eraseSignIn]: true when the sign-in is gone.
     */
    fun startOver(context: Context, lockOn: Boolean, eraseSignIn: () -> Boolean) {
        if (tryAgain(context)) return
        if (!startNew(all, lockOn, eraseSignIn)) throw IOException("not saved")
        openAgain(context)
    }

    /** [all]: the sign-in, the lock's settings, the rest. */
    internal fun startNew(all: List<TwicePrefs>, lockOn: Boolean, eraseSignIn: () -> Boolean): Boolean {
        // A PIN from a much older version was kept with the lock's settings. Maybe there was one: without it nobody
        // may get to the sign-in, so that goes first.
        if (!lockOn && all[1].unreadable && !all[0].unreadable && !eraseSignIn()) return false
        if (!all[0].startNew() || !all[1].startNew()) return false
        if (!all[2].unreadable) return true
        // Notifications are on unless turned off, and take the lock's seal off the sign-in. Only you may choose that. Noted
        // first: from here on the settings can be read again, also when what follows fails or is cut off.
        if (lockOn && !all[0].edit().putBoolean(LOST, true).commit()) return false
        if (!all[2].startNew()) {
            if (lockOn) all[0].edit().remove(LOST).commit()
            return false
        }
        finishLost(all)
        return true
    }

    /** Signed out: what was put aside goes too. */
    fun dropAsides() = all.forEach { it.dropAsides() }

    /** "Forgot PIN?" needs a place for its note: when the sign-in can't be read, that goes first. False: it is still there. */
    fun forgetSignInIfUnreadable(): Boolean = all.isEmpty() || !all[0].unreadable || all[0].forget()

    /** "Forgot PIN?": what can't be read goes as well, or it could come back later without its lock. */
    fun forgetUnreadable(): Boolean {
        val gone = all.filter { it.unreadable }.all { it.forget() }
        unreadable = all.any { it.unreadable }
        return gone
    }

    private const val LOST = "settings_lost"

    private fun openAgain(context: Context) {
        val main = context.packageManager.getLaunchIntentForPackage(context.packageName)?.component
        if (main != null) runCatching { context.startActivity(Intent.makeRestartActivityTask(main)) }
        Runtime.getRuntime().exit(0)
    }
}
