package com.vknxworks.seerrctrl.notify

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.toBitmap
import com.vknxworks.seerrctrl.App
import com.vknxworks.seerrctrl.R
import com.vknxworks.seerrctrl.data.ApiException
import com.vknxworks.seerrctrl.data.IssueTypes
import com.vknxworks.seerrctrl.data.MediaStatus
import com.vknxworks.seerrctrl.data.Perm
import com.vknxworks.seerrctrl.data.RefusedSignIn
import com.vknxworks.seerrctrl.data.RequestStatus
import com.vknxworks.seerrctrl.data.bool
import com.vknxworks.seerrctrl.data.int
import com.vknxworks.seerrctrl.data.intOrNull
import com.vknxworks.seerrctrl.data.long
import com.vknxworks.seerrctrl.data.obj
import com.vknxworks.seerrctrl.data.objs
import com.vknxworks.seerrctrl.data.str
import com.vknxworks.seerrctrl.ui.MediaCache
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject

/**
 * Runs every 15+ minutes, and straight away when a push from Seerr's webhook arrives through ntfy. Compares what
 * the server says now with what it said last time and notifies about the differences. The first run only records
 * the current state, so you don't get a flood of old news. Pushes and the periodic check share this state, so
 * an event is only ever notified once, whichever of the two sees it first.
 */
class CheckWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    private val store = ctx.getSharedPreferences("notify_state", Context.MODE_PRIVATE)

    override suspend fun doWork(): Result = RUN.withLock { check() }

    private suspend fun check(): Result {
        App.init(applicationContext)
        // Whether notifications are on, or which account it is, can't be read: the next check looks again.
        if (com.vknxworks.seerrctrl.data.Saved.unreadable) return Result.success()
        val pushType = inputData.getString(KEY_PUSH_TYPE)
        // Nothing is asked behind another network's sign-in page. The next check looks again; a push three times.
        if (Notifier.behindSignInPage(applicationContext)) return if (pushType != null && runAttemptCount < 3) Result.retry() else Result.success()
        // A push arrives the moment Seerr acts; give it a moment to finish writing the request or issue.
        if (pushType != null) delay(2_000)
        val event = pushType?.let { PushEvent(it, 0, 0) }
        if (!App.prefs.isConfigured || !App.settings.notifyEnabled) return Result.success()
        // The session is there but can't be read now: nothing to ask the server with. The next check tries again.
        if (App.prefs.session(wait = true) !is com.vknxworks.seerrctrl.data.Secret.Text) return Result.success()
        // Refused before, and still the same sign-in: opening the app asks once more. Until then a notification says so, once.
        val mark = App.api.signInMark()
        if (Refused.get(applicationContext) == mark) { Refused.tell(applicationContext); return Result.success() }
        val me = try { App.api.obj("/auth/me") } catch (e: ApiException) {
            // Not when somebody signed in anew meanwhile: that one wasn't refused.
            if (RefusedSignIn.isRefusal(e) && App.api.signInMark() == mark) { Refused.set(applicationContext, mark); Refused.tell(applicationContext) }
            return if (e.code == 401 || e.code == 403 || pushType != null) Result.success() else Result.retry()
        } catch (_: Exception) { return if (pushType != null) Result.success() else Result.retry() }
        Refused.end(applicationContext)

        // The server's public settings (whether TMDB images go through Seerr's cache), when the app itself
        // hasn't loaded them in this process: otherwise notification posters would always come straight from TMDB.
        if (App.session.public.length() == 0) runCatching { App.session.loadPublic() }

        val myId = me.int("id")
        val perms = me.long("permissions")
        // A different account (or server) than last time: start fresh.
        val who = App.api.baseUrl + "#" + myId
        if (store.getString("who", null) != who) store.edit().clear().putString("who", who).apply()
        val first = !store.getBoolean("primed", false)
        // A push about a request only needs the request lists, one about an issue only the issue lists. The very
        // first run always reads everything, so it records the current state of all of them.
        val requests = first || event == null || !event.aboutIssue
        val issueLists = first || event == null || !event.aboutRequest

        try {
            if (requests && App.settings.notifyMine) myRequests(myId, first)
            if (requests && App.settings.notifyPending && Perm.has(perms, Perm.MANAGE_REQUESTS)) pendingRequests(myId, first)
            if (issueLists && App.settings.notifyIssues) issues(myId, Perm.has(perms, Perm.MANAGE_ISSUES), first)
        } catch (_: Exception) {
            // A push isn't retried in a loop; the periodic check catches up.
            return if (pushType != null) Result.success() else Result.retry()
        }
        store.edit().putBoolean("primed", true).apply()
        Notifier.bump()
        return Result.success()
    }

    companion object {
        const val KEY_PUSH_TYPE = "push_type"
        /** One check at a time (periodic, push or Check now), so the same news is never posted twice. */
        private val RUN = Mutex()
    }

    /** The sign-in Seerr refused, by its mark. In a file of its own: "notify_state" is emptied for another account. */
    object Refused {
        private fun prefs(context: Context) = context.getSharedPreferences("refused_sign_in", Context.MODE_PRIVATE)
        fun get(context: Context): String? = prefs(context).getString("mark", null)
        fun set(context: Context, mark: String) = prefs(context).edit().putString("mark", mark).remove("told").apply()
        fun tell(context: Context) {
            if (!prefs(context).getBoolean("told", false) && Notifier.postRefused(context)) prefs(context).edit().putBoolean("told", true).apply()
        }
        fun end(context: Context) {
            if (get(context) != null) prefs(context).edit().clear().apply()
            Notifier.cancelRefused(context)
        }
    }

    // ---------- state helpers ----------

    private fun getMap(key: String): JSONObject = try { JSONObject(store.getString(key, "{}")!!) } catch (_: Exception) { JSONObject() }
    private fun putMap(key: String, m: JSONObject) = store.edit().putString(key, m.toString()).apply()
    private fun getSet(key: String): MutableSet<String> = store.getStringSet(key, emptySet())!!.toMutableSet()
    /** Saves the ids already notified, trimmed without dropping any of [current] (the ids in this check's list). */
    private fun putSet(key: String, s: Set<String>, current: Set<String>) =
        store.edit().putStringSet(key, SeenIds.trim(s, current)).apply()

    /** [now] plus the entries of [old] it doesn't have, trimmed to the newest ids (all of [now] kept). */
    private fun mergeCapped(now: JSONObject, old: JSONObject): JSONObject {
        val current = now.keys().asSequence().toSet()
        val keep = SeenIds.keysToKeep(old.keys().asSequence().toSet(), current)
        val out = JSONObject()
        for (k in keep) {
            when {
                now.has(k) -> out.put(k, now.get(k))
                old.has(k) -> out.put(k, old.get(k))
            }
        }
        return out
    }

    private suspend fun titleAndPoster(type: String, tmdbId: Int): Pair<String, Bitmap?> {
        val d = try { MediaCache.get(type, tmdbId) } catch (_: Exception) { null }
        val title = d.str("title") ?: d.str("name") ?: if (type == "tv") App.str(R.string.a_series) else App.str(R.string.a_movie)
        val poster = try {
            // Through Seerr's image cache when it's on, like the posters in the app.
            val url = App.session.tmdb(d.str("posterPath"), "w185")
            if (url == null) null else {
                val res = SingletonImageLoader.get(applicationContext).execute(ImageRequest.Builder(applicationContext).data(url).build())
                (res as? SuccessResult)?.image?.toBitmap()
            }
        } catch (_: Exception) { null }
        return title to poster
    }

    private fun mediaRoute(type: String, tmdbId: Int) = (if (type == "tv") "tv/" else "movie/") + tmdbId

    // ---------- your requests ----------

    private suspend fun myRequests(myId: Int, first: Boolean) {
        val list = App.api.obj("/request", mapOf("take" to 40, "sort" to "modified", "requestedBy" to myId, "filter" to "all")).objs("results")
        val old = getMap("mine")
        val now = JSONObject()
        for (r in list) {
            val id = r.int("id").toString()
            val media = r.obj("media")
            val is4k = r.bool("is4k")
            val st = RequestStatus.of(r.int("status"))
            val avail = MediaStatus.of(media.intOrNull(if (is4k) "status4k" else "status"))
            val sig = "${st.code}:${avail.code}"
            now.put(id, sig)
            val prev = old.optString(id, "")
            if (first || prev.isEmpty() || prev == sig) continue
            val (pSt, pAv) = prev.split(':').let { (it.getOrNull(0)?.toIntOrNull() ?: 0) to (it.getOrNull(1)?.toIntOrNull() ?: 0) }
            val type = media.str("mediaType") ?: "movie"
            val tmdbId = media.int("tmdbId")
            val (title, poster) = titleAndPoster(type, tmdbId)
            val what = if (is4k) App.str(R.string.title_in_4k, title) else title
            val text = when {
                avail == MediaStatus.Available && pAv != MediaStatus.Available.code -> App.str(R.string.notify_available, what)
                avail == MediaStatus.Partial && pAv != MediaStatus.Partial.code -> App.str(R.string.notify_partial, what)
                st != RequestStatus.of(pSt) -> when (st) {
                    RequestStatus.Approved -> App.str(R.string.notify_approved, what)
                    RequestStatus.Declined -> App.str(R.string.notify_declined, what)
                    RequestStatus.Failed -> App.str(R.string.notify_failed, what)
                    RequestStatus.Completed -> App.str(R.string.notify_completed, what)
                    RequestStatus.Pending -> null
                }
                else -> null
            } ?: continue
            Notifier.post(applicationContext, 10_000 + r.int("id"), Notifier.CH_MINE, title, text, mediaRoute(type, tmdbId), poster)
        }
        // Keep entries for requests that dropped off the first page, so they don't look new later (the newest 400).
        putMap("mine", mergeCapped(now, old))
    }

    // ---------- requests waiting for approval ----------

    private suspend fun pendingRequests(myId: Int, first: Boolean) {
        val list = App.api.obj("/request", mapOf("take" to 30, "sort" to "added", "filter" to "pending")).objs("results")
        val seen = getSet("pending")
        for (r in list) {
            val id = r.int("id")
            if (!seen.add(id.toString()) || first) continue
            val by = r.obj("requestedBy")
            if (by.int("id") == myId) continue
            val media = r.obj("media")
            val type = media.str("mediaType") ?: "movie"
            val tmdbId = media.int("tmdbId")
            val (title, poster) = titleAndPoster(type, tmdbId)
            val seasons = r.objs("seasons").map { it.int("seasonNumber") }.sorted()
            val who = by.str("displayName") ?: App.str(R.string.someone)
            val what = when {
                type == "tv" && seasons.isNotEmpty() -> App.plural(R.plurals.notify_seasons, seasons.size, seasons.size, seasons.joinToString(", "))
                type == "tv" -> App.str(R.string.notify_this_series)
                else -> App.str(R.string.notify_this_movie)
            }
            val text = if (r.bool("is4k")) App.str(R.string.notify_requested_4k, who, what) else App.str(R.string.notify_requested, who, what)
            val nid = 20_000 + id
            Notifier.post(
                applicationContext, nid, Notifier.CH_PENDING, title, text, mediaRoute(type, tmdbId), poster,
                // With the app lock on there are no buttons: tapping the notification opens the app (and its lock).
                actions = if (App.lock.pinSet) emptyList() else listOf(
                    action(nid, id, ActionReceiver.APPROVE, App.str(R.string.approve), title),
                    action(nid, id, ActionReceiver.DECLINE, App.str(R.string.decline), title),
                ),
            )
        }
        putSet("pending", seen, list.map { it.int("id").toString() }.toSet())
    }

    private fun action(nid: Int, requestId: Int, verb: String, label: String, title: String): NotificationCompat.Action {
        val i = Intent(applicationContext, ActionReceiver::class.java)
            .setAction(verb)
            .putExtra(ActionReceiver.EXTRA_REQUEST, requestId)
            .putExtra(ActionReceiver.EXTRA_NOTIFICATION, nid)
            .putExtra(ActionReceiver.EXTRA_TITLE, title)
            .putExtra(ActionReceiver.EXTRA_TOKEN, Notifier.actionToken(applicationContext))
        val pi = PendingIntent.getBroadcast(
            applicationContext, nid * 2 + if (verb == ActionReceiver.APPROVE) 0 else 1, i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        // Changing a request needs the phone unlocked first (the device lock, not SeerrCtrl's own PIN).
        return NotificationCompat.Action.Builder(if (verb == ActionReceiver.APPROVE) R.drawable.ic_stat_check else R.drawable.ic_stat_close, label, pi)
            .setAuthenticationRequired(true)
            .build()
    }

    // ---------- issues ----------

    private suspend fun issues(myId: Int, manager: Boolean, first: Boolean) {
        if (manager) {
            val open = App.api.obj("/issue", mapOf("take" to 30, "sort" to "added", "filter" to "open")).objs("results")
            val seen = getSet("issues")
            for (i in open) {
                val id = i.int("id")
                if (!seen.add(id.toString()) || first) continue
                if (i.obj("createdBy").int("id") == myId) continue
                val media = i.obj("media")
                val (title, poster) = titleAndPoster(media.str("mediaType") ?: "movie", media.int("tmdbId"))
                val msg = i.objs("comments").firstOrNull()?.str("message")
                Notifier.post(
                    applicationContext, 30_000 + id, Notifier.CH_ISSUES,
                    App.str(R.string.notify_issue, IssueTypes.name(i.int("issueType")), title),
                    App.str(R.string.notify_issue_body, i.obj("createdBy").str("displayName") ?: App.str(R.string.someone), msg ?: App.str(R.string.notify_issue_no_message)),
                    "issue/$id", poster,
                )
            }
            putSet("issues", seen, open.map { it.int("id").toString() }.toSet())
        }

        // Issues you reported: replies and status changes.
        val mine = App.api.obj("/issue", mapOf("take" to 30, "sort" to "modified", "filter" to "all", "createdBy" to myId)).objs("results")
        val old = getMap("myissues")
        val now = JSONObject()
        for (i in mine) {
            val id = i.int("id")
            val sig = "${i.int("status")}:${i.objs("comments").size}"
            now.put(id.toString(), sig)
            val prev = old.optString(id.toString(), "")
            if (first || prev.isEmpty() || prev == sig) continue
            val (pSt, pCount) = prev.split(':').let { (it.getOrNull(0)?.toIntOrNull() ?: 0) to (it.getOrNull(1)?.toIntOrNull() ?: 0) }
            val media = i.obj("media")
            val (title, poster) = titleAndPoster(media.str("mediaType") ?: "movie", media.int("tmdbId"))
            val text = when {
                i.int("status") == 2 && pSt != 2 -> App.str(R.string.your_issue_was_marked_as_resolved)
                i.int("status") == 1 && pSt == 2 -> App.str(R.string.your_issue_was_reopened)
                i.objs("comments").size > pCount -> {
                    // The list doesn't say who wrote a comment; the issue itself does.
                    val full = try { App.api.obj("/issue/$id") } catch (_: Exception) { null }
                    val last = full.objs("comments").lastOrNull()
                    if (last != null && last.obj("user").int("id") == myId) null
                    else App.str(R.string.notify_replied, last.obj("user").str("displayName") ?: App.str(R.string.someone), last.str("message") ?: "")
                }
                else -> null
            } ?: continue
            Notifier.post(applicationContext, 40_000 + id, Notifier.CH_ISSUES, title, text, "issue/$id", poster)
        }
        putMap("myissues", mergeCapped(now, old))
    }
}
