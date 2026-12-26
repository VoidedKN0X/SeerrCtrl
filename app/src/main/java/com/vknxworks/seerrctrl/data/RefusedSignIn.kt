package com.vknxworks.seerrctrl.data

import org.json.JSONObject
import java.security.MessageDigest

/** Whether [text] is Seerr's own error answer. */
internal fun seerrSaid(text: String): Boolean =
    runCatching { JSONObject(text).let { it.has("message") || it.has("error") } }.getOrDefault(false)

/**
 * What /auth/me answers when the session ended: {"status":403,"error":"…"}. This deletes the saved session, so it is stricter
 * than [seerrSaid]: gateways answer {"message":"Unauthorized"} and the like too.
 */
internal fun saysSignedOut(code: Int, text: String): Boolean =
    code == 403 && runCatching { JSONObject(text).let { it.optInt("status") == code && it.optString("error").isNotBlank() } }.getOrDefault(false)

/** Whether the session still works is asked at most once a minute, however many answers say no. */
internal class AskedLately {
    private var mark = ""
    private var at = 0L

    @Synchronized fun mayAsk(mark: String, now: Long): Boolean {
        if (mark == this.mark && now - at < 60_000) return false
        this.mark = mark
        at = now
        return true
    }
}

/**
 * A sign-in Seerr refused isn't sent again by the background check: a server that blocks an address after a few tries would
 * lock you out. It ends with a new sign-in (another mark) or once the app itself got through with it.
 */
internal object RefusedSignIn {
    fun mark(server: String, session: String): String =
        MessageDigest.getInstance("SHA-256").digest("$server\n$session".toByteArray()).joinToString("") { "%02x".format(it) }

    /** Only Seerr's own no counts. A page from something in between, a timeout or an error of the server doesn't. */
    fun isRefusal(e: ApiException): Boolean = (e.code == 401 || e.code == 403) && e.own
}
