package com.vknxworks.seerrctrl.data

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject

/**
 * The media server's libraries, and which of them Seerr looks through.
 *
 * Up to Seerr 3.4 reading /settings/<server>/library WRITES: every library that isn't named in "enable" is switched
 * off. So the list only ever comes from /settings/<server>, which just reads in every version. The addresses to switch
 * one library or to look for new ones exist from Seerr 3.5 on; only an older server gets the old way, with its own list
 * read right before. A list that is missing or partly unreadable is never sent back.
 */
internal class MediaLibraries(
    private val server: String,
    private val unreadable: () -> Exception,
    private val ask: suspend (method: String, path: String, query: Map<String, Any?>, body: JSONObject?) -> Any?,
) {
    suspend fun list(): List<JSONObject> {
        val a = (ask("GET", "/settings/$server", emptyMap(), null) as? JSONObject)?.optJSONArray("libraries") ?: throw unreadable()
        return List(a.length()) { i ->
            a.optJSONObject(i)?.takeIf { it.idOf().isNotBlank() && ',' !in it.idOf() && it.opt("enabled") is Boolean } ?: throw unreadable()
        }
    }

    suspend fun switch(id: String, on: Boolean): Unit = oneAtATime.withLock {
        if (known("PUT", "/settings/$server/library/$id", JSONObject().put("enabled", on))) return@withLock
        val now = list()
        if (now.none { it.idOf() == id }) throw unreadable()
        val after = old(now.filter { if (it.idOf() == id) on else it.optBoolean("enabled") }, sync = false)
        if (List(after.length()) { after.optJSONObject(it) }.none { it != null && it.idOf() == id && it.opt("enabled") == on }) throw unreadable()
    }

    /** Asks the media server which libraries there are. Those that are on stay on. */
    suspend fun sync(): Unit = oneAtATime.withLock {
        if (!known("POST", "/settings/$server/library/sync", JSONObject())) old(list().filter { it.optBoolean("enabled") }, sync = true)
    }

    /** False when this Seerr doesn't have the address. Its other "404"s are about the library itself. */
    private suspend fun known(method: String, path: String, body: JSONObject): Boolean = try {
        ask(method, path, emptyMap(), body)
        true
    } catch (e: ApiException) {
        if (!(e.code == 404 && e.own && e.message.equals("not found", ignoreCase = true))) throw e
        false
    }

    private suspend fun old(on: List<JSONObject>, sync: Boolean): JSONArray {
        val query = mapOf("sync" to if (sync) "true" else null, "enable" to on.joinToString(",") { it.idOf() })
        return ask("GET", "/settings/$server/library", query, null) as? JSONArray ?: throw unreadable()
    }

    private fun JSONObject.idOf(): String = opt("id") as? String ?: ""

    companion object {
        /** The old way writes the whole list: one change at a time. */
        private val oneAtATime = Mutex()

        /** Not sent with the connection: Seerr fills it in itself, refuses it, or would go back to how it was when the page opened. */
        val NOT_SENT = listOf("libraries", "name", "machineId", "serverId", "serverID", "apiKey")
    }
}

/** A copy without [keys], for what Seerr refuses or keeps by itself. */
internal fun JSONObject.without(keys: Collection<String>): JSONObject = JSONObject(toString()).apply { keys.forEach { remove(it) } }
