package com.vknxworks.seerrctrl.data

import com.vknxworks.seerrctrl.data.lock.LockVault
import com.vknxworks.seerrctrl.data.lock.SealNow
import android.content.Context
import com.vknxworks.seerrctrl.data.lock.TwicePrefs

/** Saved server address and session. The session cookie is encrypted with an Android Keystore key, see [KeystoreCrypto]. */
class Prefs(context: Context) {
    private val sp = TwicePrefs.of(context, "seerrctrl")

    var baseUrl: String
        get() = sp.getString("base_url", "") ?: ""
        set(v) = sp.edit().putString("base_url", v).apply()

    /** The app lock's vault, and whether the session should be sealed with it (set by [com.vknxworks.seerrctrl.App]). */
    var vault: LockVault? = null
    var sealWanted: () -> Boolean = { false }

    /** The same for whoever writes the session, also while the lock is being turned off. */
    val sealNow = SealNow { sealWanted() }

    private val texts = SavedTexts(LastOpened(KeystoreCrypto), object : Sealer {
        // Not known yet right at the start: as if it is.
        override val isOn get() = vault?.enabled != false
        override val isOpen get() = vault?.isOpen == true
        override fun isSealed(plain: String) = LockVault.isSealed(plain)
        override fun seal(plain: String) = vault?.seal(plain)
        override fun open(sealed: String) = vault?.open(sealed)
    })

    private val savedSession: String? get() = sp.getString(SESSION, null)

    /**
     * Seerr's session cookie (connect.sid), encrypted at rest with the Keystore. With the app lock on (and background
     * notifications off) it's also encrypted with the lock's key, so it can't be read while locked. [wait]: when the
     * secure storage doesn't answer, once more a moment later; off the main thread.
     */
    fun session(wait: Boolean = false): Secret = texts.read(savedSession, wait)

    /** The session cookie, or "" when there is none or it can't be read now. */
    val sessionCookie: String get() = (session() as? Secret.Text)?.value.orEmpty()

    /** A new sign-in. Throws when it can't be saved; the one from before then stays. */
    @Synchronized
    fun saveSession(cookie: String) = put(texts.write(cookie, sealNow()))

    /** A newer cookie for the same sign-in. When it can't be saved now, the one from before stays. */
    @Synchronized
    fun saveNewerCookie(cookie: String) {
        // Signed out meanwhile: an answer that comes in late doesn't bring the sign-in back.
        if (savedSession.isNullOrEmpty()) return
        runCatching { put(texts.write(cookie, sealNow())) }
    }

    private fun put(text: String?) = check(sp.edit().putString(SESSION, text).commit()) { "not saved" }

    /** The saved session, sealed by the app lock or not, as wanted once it is this one's turn. Throws rather than losing it. */
    @Synchronized
    fun sealSession() {
        val saved = savedSession ?: return
        val now = texts.again(saved, sealNow())
        if (now != saved) put(now)
    }

    /**
     * On every unlock, and when the app lock was just turned on: seals or unseals the saved session to match
     * [sealWanted], and gives one made with a key from an earlier version a new one. What can't be opened stays as it is.
     */
    fun sealIfNeeded() {
        // Whether the session should be sealed is one of the settings.
        if (Saved.unreadable) return
        runCatching { sealSession() }
    }

    /** At the start, off the main thread: a session the lock doesn't seal gets a new key while the old one still works. */
    fun renewKey() {
        if (!Saved.unreadable && !sealWanted()) runCatching { sealSession() }
    }

    /** "Self-signed certificate" option. Now only means "a certificate is (or should be) pinned". */
    var allowInsecureTls: Boolean
        get() = sp.getBoolean("insecure_tls", false)
        set(v) = sp.edit().putBoolean("insecure_tls", v).apply()

    /** SHA-256 (hex) of the self-signed server certificate the user confirmed; "" when none is pinned. */
    var pinnedCert: String
        get() = sp.getString("pinned_cert", "") ?: ""
        set(v) = sp.edit().putString("pinned_cert", v).apply()

    /** The user confirmed that their http:// server address is unencrypted. */
    var httpAcknowledged: Boolean
        get() = sp.getBoolean("http_ack", false)
        set(v) = sp.edit().putBoolean("http_ack", v).apply()

    /** Stable id this install uses towards plex.tv for the Plex sign-in. */
    val plexClientId: String
        get() = sp.getString("plex_client_id", null) ?: java.util.UUID.randomUUID().toString().also {
            sp.edit().putString("plex_client_id", it).apply()
        }

    /** True once a sign-in has worked; cleared on log out. Also while the phone can't read the saved session. */
    val isConfigured: Boolean get() = baseUrl.isNotBlank() && !savedSession.isNullOrEmpty()

    /** On disk when this returns true: the app lock only comes off after it. */
    @Synchronized
    fun clearSession(): Boolean = sp.edit().remove(SESSION).commit().also { if (it) sp.dropAsides() }

    /** "Forgot PIN?" has started and isn't finished; on disk at once, so the next start can finish it. */
    val resetStarted: Boolean get() = sp.getBoolean("reset_started", false)

    /** False: it isn't on the disk. */
    fun noteReset(started: Boolean): Boolean =
        sp.edit().apply { if (started) putBoolean("reset_started", true) else remove("reset_started") }.commit()

    /**
     * Starts decrypting the saved session on a background thread, so the Keystore's answer is (mostly) there by the
     * time something asks for it: whoever does so first waits in [LastOpened] for this to finish.
     */
    fun warmSession() {
        Thread({ runCatching { session() } }, "session-warm").start()
    }

    private companion object {
        const val SESSION = "session"
    }
}

/**
 * Keeps the last saved text that was decrypted, and what it said: the same text always says the same, so the Keystore
 * (slow) is asked once instead of on every read. What's kept is what the Keystore layer gives back: with the app lock
 * sealing the session that is still the sealed form, not the cookie. A failed decrypt isn't kept, so it's tried again.
 */
private class LastOpened(private val box: SecretBox) : SecretBox by box {
    private var last: Pair<String, Secret.Text>? = null

    /** One at a time: a second reader waits for the first and then finds its answer. */
    @Synchronized
    override fun decrypt(encoded: String): Secret {
        last?.let { if (it.first == encoded) return it.second }
        return box.decrypt(encoded).also { if (it is Secret.Text && encoded.isNotEmpty()) last = encoded to it }
    }
}
