package com.vknxworks.seerrctrl.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import com.vknxworks.seerrctrl.App
import com.vknxworks.seerrctrl.R

/** [own]: Seerr said this itself, with its own error text, not a page from something in between (a proxy, a hotel's network). */
class ApiException(
    val code: Int,
    message: String,
    /** In a form Seerr uses; a page from something in between isn't. */
    val own: Boolean = false,
    /** Seerr's very own words for somebody who isn't signed in, see [saysSignedOut]. */
    val signedOut: Boolean = false,
) : Exception(message)

/** A change went out, but no answer came: it may have been carried out. */
class NoAnswerException(message: String) : IOException(message)

/** Seerr said yes, but what was asked for isn't in the answer: that isn't "no permissions" or "no settings", which would then be saved like that. */
class UnreadAnswerException(message: String) : IOException(message)

/**
 * Thin client for Seerr's /api/v1. Responses come back as org.json values so the app keeps working
 * when Seerr adds fields. Auth is Seerr's own session cookie (connect.sid), the same one the web UI uses.
 */
class SeerrApi(private val prefs: Prefs) {

    @Volatile var baseUrl: String = prefs.baseUrl.trimEnd('/')
        private set
    /**
     * The session cookie, read from [prefs] (a Keystore decrypt) the first time something needs it instead
     * of when the app starts: that's the first request, on a background thread. Every place that sets it
     * ([reload], [lockDown], setup, a new cookie from the server) still sets it directly.
     */
    private var cookie: String
        get() {
            if (!cookieLoaded) synchronized(cookieLock) {
                if (!cookieLoaded) {
                    val saved = prefs.session(wait = true)
                    cookieValue = (saved as? Secret.Text)?.value.orEmpty()
                    // What couldn't be read is asked for again the next time.
                    cookieLoaded = saved !is Secret.Unreadable
                }
            }
            return cookieValue
        }
        set(v) {
            synchronized(cookieLock) {
                cookieValue = v
                cookieLoaded = true
            }
        }
    private val cookieLock = Any()
    @Volatile private var cookieValue: String = ""
    @Volatile private var cookieLoaded: Boolean = false
    /** SHA-256 of the self-signed certificate the user trusted for this server ("" = normal validation only). */
    @Volatile private var pin: String = prefs.pinnedCert
    /** Plain http to the server is only used after the user confirmed it's unencrypted. */
    @Volatile private var httpOk: Boolean = prefs.httpAcknowledged
    /** While setting up, the cookie is only kept in memory until sign-in succeeds. */
    @Volatile private var persistCookie: Boolean = true

    /** Flips to true when the server rejects our session, so the UI can send the user to sign in. */
    var sessionExpired by mutableStateOf(false)

    /** Set when the server's certificate no longer matches the one the user trusted, so the UI can offer to re-pin. */
    var certChanged by mutableStateOf(false)

    @Volatile private var clientCache: Pair<String, OkHttpClient>? = null

    /** Client for the user's own Seerr server (session cookie, optional pinned certificate). */
    val client: OkHttpClient
        get() {
            val key = "$baseUrl|$pin"
            clientCache?.let { if (it.first == key) return it.second }
            val c = buildClient(pin)
            clientCache = key to c
            return c
        }

    /** Images: the Seerr server's own URLs use [client]; anything else (TMDB, Plex, Gravatar) uses normal TLS checks and no cookie. */
    val imageCallFactory: Call.Factory = object : Call.Factory {
        override fun newCall(request: Request): Call = (if (sameServer(request.url)) client else otherClient).newCall(request)
    }

    /** Exact scheme + host + port match with the configured server. */
    fun sameServer(url: HttpUrl): Boolean {
        val base = baseUrl.toHttpUrlOrNull() ?: return false
        return url.scheme == base.scheme && url.host.equals(base.host, ignoreCase = true) && url.port == base.port
    }

    val isHttp: Boolean get() = baseUrl.startsWith("http://")
    val pinnedFingerprint: String get() = pin

    /** Takes the saved server and session (after sign-in, log out, unlocking, or app start). */
    fun reload() {
        baseUrl = prefs.baseUrl.trimEnd('/')
        synchronized(cookieLock) { cookieValue = ""; cookieLoaded = false }
        pin = prefs.pinnedCert
        httpOk = prefs.httpAcknowledged
        persistCookie = true
        clientCache = null
        sessionExpired = false
        certChanged = false
    }

    /** Signing out: the session is deleted from the phone first, and kept here to end it at the server after that. */
    @Volatile private var leaving = false

    /** Off the main thread: may wait for the secure storage. */
    fun startSignOut() {
        cookie
        leaving = true
        persistCookie = false
    }

    /** Told the server, or couldn't. Not when somebody is signing in again already. */
    fun endSignOut() {
        if (leaving) reload()
        leaving = false
    }

    /** The app locked: forget the session cookie if the lock seals it, until [reload] after unlocking. */
    fun lockDown() {
        if (!persistCookie || !prefs.sealWanted()) return
        cookie = ""
        clientCache = null
    }

    /** The app unlocked: the saved session can be read again. Not in the middle of a sign-in, which goes on where it was. */
    fun unlocked() {
        if (persistCookie) reload()
    }

    /** Points the client at a server that isn't saved yet (setup screen). */
    fun useCandidate(base: String, pinned: String, allowHttp: Boolean) {
        leaving = false
        baseUrl = base.trimEnd('/')
        pin = pinned
        httpOk = allowHttp
        cookie = ""
        persistCookie = false
        clientCache = null
    }

    /** Saves the candidate server and the session it just got. Throws when the phone can't save it; nothing changed then. */
    fun commitCandidate() {
        // First, because this can fail.
        prefs.saveSession(cookie)
        prefs.baseUrl = baseUrl
        prefs.pinnedCert = pin
        prefs.allowInsecureTls = pin.isNotEmpty()
        prefs.httpAcknowledged = httpOk
        persistCookie = true
        sessionExpired = false
    }

    fun abs(path: String): String = if (path.startsWith("http")) path else baseUrl + (if (path.startsWith("/")) path else "/$path")

    // ---------- requests ----------

    suspend fun get(path: String, query: Map<String, Any?> = emptyMap()): Any? = call("GET", path, query, null).also {
        // ("Reset" of the sliders is a GET too, and answers with nothing.)
        if (!isAnswer(it) && path != "/settings/discover/reset") throw unread()
    }
    suspend fun obj(path: String, query: Map<String, Any?> = emptyMap()): JSONObject = get(path, query) as? JSONObject ?: throw unread()
    suspend fun arr(path: String, query: Map<String, Any?> = emptyMap()): JSONArray = get(path, query) as? JSONArray ?: throw unread()
    private fun unread() = UnreadAnswerException(App.str(R.string.answer_unreadable))

    suspend fun post(path: String, body: Any? = JSONObject()): Any? = call("POST", path, emptyMap(), body)
    suspend fun put(path: String, body: Any? = JSONObject()): Any? = call("PUT", path, emptyMap(), body)
    suspend fun delete(path: String, body: Any? = null, query: Map<String, Any?> = emptyMap()): Any? = call("DELETE", path, query, body)

    internal suspend fun call(method: String, path: String, query: Map<String, Any?>, body: Any?): Any? =
        withContext(Dispatchers.IO) {
            val url = "$baseUrl/api/v1$path".toHttpUrl().newBuilder().apply {
                query.forEach { (k, v) -> if (v != null && v.toString().isNotEmpty()) addQueryParameter(k, v.toString()) }
            }.build()
            val rb = when {
                body != null -> body.toString().toRequestBody(JSON)
                method == "GET" || method == "DELETE" -> null
                else -> "{}".toRequestBody(JSON)
            }
            // A change goes out once: OkHttp would repeat it by itself when the connection ends before the answer.
            val once = if (method == "GET" || path.startsWith("/auth/")) null else Once(rb ?: ByteArray(0).toRequestBody())
            val req = Request.Builder().url(url).method(method, once ?: rb).header("Accept", "application/json").build()
            val answer = try {
                (if (once != null) client.forChanges() else client).newCall(req).execute()
            } catch (e: IOException) {
                if (once?.sent == true) throw NoAnswerException(App.str(R.string.no_answer_check_first))
                throw e
            }
            answer.use { r ->
                if (once != null && turnedIntoARead(r, method)) throw ApiException(0, App.str(R.string.error_change_redirected, r.request.url.host))
                val text = r.body?.string().orEmpty()
                if (!r.isSuccessful) {
                    val no = ApiException(r.code, errorMessage(r.code, text), own = seerrSaid(text), signedOut = saysSignedOut(r.code, text))
                    if (persistCookie && cookie.isNotEmpty() && !path.startsWith("/auth/") && RefusedSignIn.isRefusal(no)) askWhetherSignedIn()
                    throw no
                }
                // A page from something in between (a proxy's sign-in) isn't the server's answer, also with "200 OK".
                if (once != null && text.trimStart().startsWith("<")) throw ApiException(r.code, App.str(R.string.page_answered))
                parse(text)
            }
        }

    /** Trusts [fingerprint] for the saved server from now on (after the user confirmed it). */
    fun pinSavedServer(fingerprint: String) {
        prefs.pinnedCert = fingerprint
        prefs.allowInsecureTls = true
        reload()
    }

    /** The user confirmed the saved http server is unencrypted. */
    fun acknowledgeHttp() {
        prefs.httpAcknowledged = true
        httpOk = true
    }

    /** Raw request to plex.tv during Plex sign-in. https only, also across redirects. */
    suspend fun external(verb: String, url: String, headers: Map<String, String>, body: String? = null): JSONObject =
        withContext(Dispatchers.IO) {
            require(url.startsWith("https://")) { App.str(R.string.error_plex_https) }
            val req = Request.Builder().url(url).apply {
                headers.forEach { (k, v) -> header(k, v) }
                header("Accept", "application/json")
                method(verb, body?.toRequestBody(FORM) ?: if (verb == "POST") "".toRequestBody(FORM) else null)
            }.build()
            plainClient.newCall(req).execute().use { r ->
                val text = r.body?.string().orEmpty()
                if (!r.isSuccessful) throw ApiException(r.code, App.str(R.string.plex_answered_http, r.code))
                parse(text) as? JSONObject ?: JSONObject()
            }
        }

    private val plainClient by lazy {
        OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS)
            .addNetworkInterceptor { chain ->
                if (!chain.request().url.isHttps) throw IOException(App.str(R.string.refusing_an_unencrypted_connection, chain.request().url.host))
                chain.proceed(chain.request())
            }
            .build()
    }

    /** Third-party hosts: default certificate checks, no session cookie, and no plain http. */
    private val otherClient by lazy {
        // The same settings as [plainClient] (https only, no cookie) with a longer read timeout. Built from it,
        // so both share one set of connections and threads instead of each keeping its own.
        plainClient.newBuilder().readTimeout(30, TimeUnit.SECONDS).build()
    }

    private fun parse(text: String): Any? = jsonIn(text)

    private val asked = AskedLately()

    /**
     * Seerr says the same to an ended session as to somebody who may not do something. Everybody who is signed in may ask
     * /auth/me, so only a no there means that the session ended. Something in between (a proxy, a hotel's Wi-Fi) never does.
     */
    private suspend fun askWhetherSignedIn() {
        val mark = signInMark()
        if (!asked.mayAsk(mark, android.os.SystemClock.elapsedRealtime())) return
        try {
            obj("/auth/me")
        } catch (e: ApiException) {
            if (e.signedOut && persistCookie && signInMark() == mark) sessionExpired = true
        } catch (_: IOException) {
        }
    }

    /** What a refused sign-in is remembered by, without the sign-in itself. */
    fun signInMark(): String = RefusedSignIn.mark(baseUrl, cookie)

    private fun errorMessage(code: Int, text: String): String {
        val msg = try {
            val j = JSONObject(text)
            j.optString("message").ifBlank { j.optString("error") }.ifBlank { null }
        } catch (_: Exception) { null }
        val friendly = when (msg) {
            "INVALID_CREDENTIALS" -> App.str(R.string.wrong_username_or_password)
            "INVALID_AUTH_TOKEN" -> App.str(R.string.the_sign_in_token_was_rejected)
            "INVALID_EMAIL" -> App.str(R.string.that_email_address_isn_t_valid)
            "INVALID_URL" -> App.str(R.string.the_media_server_address_is_invalid)
            "NOT_ADMIN" -> App.str(R.string.only_an_admin_can_do_that)
            "NO_ADMIN_USER" -> App.str(R.string.this_server_has_no_admin_user_yet)
            "CONNECTION_ERROR" -> App.str(R.string.seerr_couldn_t_reach_the_media)
            "UNAUTHORIZED", "Unauthorized" -> App.str(R.string.error_no_access)
            "UNKNOWN" -> App.str(R.string.error_server_unknown)
            "SYNC_ERROR_GROUPED_FOLDERS" -> App.str(R.string.library_sync_failed_grouped_folders)
            "SYNC_ERROR_NO_LIBRARIES" -> App.str(R.string.library_sync_found_no_libraries)
            else -> msg
        }
        return friendly ?: when (code) {
            401 -> App.str(R.string.not_signed_in)
            403 -> App.str(R.string.you_don_t_have_permission_to_do_that)
            404 -> App.str(R.string.not_found)
            else -> App.str(R.string.server_answered_http, code)
        }
    }

    private fun buildClient(pin: String): OkHttpClient {
        // A network interceptor runs for every hop, so redirects to another host never get the cookie,
        // and plain http is only allowed to the configured server once the user has confirmed it.
        val guard = Interceptor { chain ->
            val req0 = chain.request()
            val same = sameServer(req0.url)
            if (!req0.url.isHttps && !(same && httpOk)) {
                throw IOException(App.str(R.string.refusing_an_unencrypted_connection, req0.url.host))
            }
            // Requests on this client always start at the user's server, so another host here is a redirect.
            // A 307/308 would re-send the body (sign-in passwords, settings with API keys) there: refuse it.
            if (!same && (req0.body != null || (req0.method != "GET" && req0.method != "HEAD"))) {
                throw IOException(App.str(R.string.refusing_a_redirect_to_another_server, req0.url.host))
            }
            val req = if (same && cookie.isNotEmpty()) {
                req0.newBuilder().header("Cookie", "$COOKIE=$cookie").build()
            } else req0.newBuilder().removeHeader("Cookie").build()
            val resp = chain.proceed(req)
            // With a 401 or 403 can come a session for nobody: kept in place of the saved one, the same refused sign-in would look like a new one.
            if (same && !(persistCookie && (resp.code == 401 || resp.code == 403))) {
                resp.headers("Set-Cookie").firstOrNull { it.startsWith("$COOKIE=") }?.let { sc ->
                    val v = sc.substringAfter("=").substringBefore(";")
                    // Asked without our session (locked, or it can't be read now), the answer belongs to nobody: it must
                    // not take the place of the saved one.
                    if (v.isNotEmpty() && v != cookie && !(persistCookie && cookie.isEmpty())) {
                        cookie = v
                        if (persistCookie) prefs.saveNewerCookie(v)
                    }
                }
            }
            resp
        }
        val b = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .addNetworkInterceptor(guard)
        val host = baseUrl.toHttpUrlOrNull()?.takeIf { it.isHttps }?.host
        if (pin.isNotEmpty() && host != null) {
            // Only the user's own server ever reaches this client with a pin; third-party hosts use [otherClient].
            val tm = Tls.PinnedTrustManager(pin) { certChanged = true }
            b.sslSocketFactory(Tls.sslContext(tm).socketFactory, tm)
                .hostnameVerifier(Tls.pinnedHostnameVerifier(host, pin))
        }
        return b.build()
    }

    companion object {
        private const val COOKIE = "connect.sid"
        private val JSON = "application/json; charset=utf-8".toMediaType()
        private val FORM = "application/x-www-form-urlencoded".toMediaType()

        fun hasScheme(input: String): Boolean {
            val s = input.trim().lowercase()
            return s.startsWith("http://") || s.startsWith("https://")
        }

        /**
         * Adds https:// when no scheme was typed (also for LAN names and ports). Falling back to http is
         * up to the caller, and only after the user confirms it.
         */
        fun normalize(input: String): String {
            var s = input.trim().trimEnd('/')
            if (s.isEmpty()) return s
            if (!hasScheme(s)) s = "https://$s"
            return s
        }

        fun toHttp(base: String): String = "http://" + base.substringAfter("://")
    }
}
