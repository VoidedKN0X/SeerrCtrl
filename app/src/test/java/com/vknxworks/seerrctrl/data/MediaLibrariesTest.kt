package com.vknxworks.seerrctrl.data

import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Up to Seerr 3.4 asking for ".../library" switches off every library that isn't named: the two ways, with what is sent. */
class MediaLibrariesTest {
    private class Unreadable : Exception()

    private val sent = ArrayList<String>()

    /** Seerr as its source has it: [old] is up to 3.4. */
    private inner class Seerr(val old: Boolean, vararg on: Pair<String, Boolean>) {
        val libs = LinkedHashMap(on.toMap())
        var settings: Any? = null
        var refusal: ApiException? = null

        private fun list() = JSONArray(libs.map { (id, on) -> JSONObject().put("id", id).put("name", "Library $id").put("enabled", on) })

        fun page() = MediaLibraries("jellyfin", { Unreadable() }) { method, path, query, body ->
            val q = query.filterValues { !it?.toString().isNullOrEmpty() }
            if (path != "/settings/jellyfin") sent += "$method ${path.removePrefix("/settings/jellyfin/")} ${q.values.joinToString(" ")}${body ?: ""}".trim()
            refusal?.let { if (path != "/settings/jellyfin") throw it }
            when {
                path == "/settings/jellyfin" -> settings ?: JSONObject().put("libraries", list())
                method == "GET" -> {
                    if (old) (q["enable"]?.toString().orEmpty().split(',')).let { on -> libs.keys.forEach { libs[it] = it in on } }
                    list()
                }
                old -> throw ApiException(404, "not found", own = true)
                method == "PUT" -> path.substringAfterLast('/').let { id ->
                    if (id !in libs) throw ApiException(404, "Library does not exist.", own = true)
                    libs[id] = body!!.getBoolean("enabled")
                    JSONObject()
                }
                else -> list()
            }
        }
    }

    private fun refused(block: suspend () -> Unit): Throwable? = runBlocking { runCatching { block() }.exceptionOrNull() }

    @Test fun `looking changes nothing`() = runBlocking {
        for (old in listOf(true, false)) {
            val s = Seerr(old, "1" to true, "2" to false)
            assertEquals(listOf("1", "2"), s.page().list().map { it.getString("id") })
            assertEquals(mapOf("1" to true, "2" to false), s.libs)
        }
        assertEquals(emptyList<String>(), sent)
    }

    @Test fun `one switch leaves the others`() = runBlocking {
        for (old in listOf(true, false)) {
            val s = Seerr(old, "1" to true, "2" to false, "3" to true)
            s.page().switch("2", true)
            s.page().switch("1", false)
            assertEquals(mapOf("1" to false, "2" to true, "3" to true), s.libs)
        }
        assertEquals(
            listOf("PUT library/2 {\"enabled\":true}", "GET library 1,2,3", "PUT library/1 {\"enabled\":false}", "GET library 2,3",
                "PUT library/2 {\"enabled\":true}", "PUT library/1 {\"enabled\":false}"),
            sent,
        )
    }

    @Test fun `the last one off`() = runBlocking {
        val s = Seerr(true, "1" to true)
        s.page().switch("1", false)
        assertEquals(mapOf("1" to false), s.libs)
    }

    @Test fun `looking for libraries keeps those that are on`() = runBlocking {
        for (old in listOf(true, false)) {
            val s = Seerr(old, "1" to true, "2" to false, "3" to true)
            s.page().sync()
            assertEquals(mapOf("1" to true, "2" to false, "3" to true), s.libs)
        }
        assertEquals(listOf("POST library/sync {}", "GET library true 1,3", "POST library/sync {}"), sent)
    }

    @Test fun `only an unknown address leads to the old way`() {
        for (no in listOf(ApiException(404, "Library does not exist.", own = true), ApiException(404, "SYNC_ERROR_NO_LIBRARIES", own = true),
            ApiException(404, "not found"), ApiException(403, "no", own = true), ApiException(500, "not found", own = true))) {
            val s = Seerr(true, "1" to true, "2" to true).apply { refusal = no }
            assertEquals(no, refused { s.page().switch("1", false) })
            assertEquals(no, refused { s.page().sync() })
            assertEquals(mapOf("1" to true, "2" to true), s.libs)
        }
        assertTrue(sent.none { it.startsWith("GET") })
    }

    @Test fun `a list that can't be read is never sent back`() {
        for (bad in listOf("{}", """{"libraries":null}""", """{"libraries":{}}""", """{"libraries":[{"name":"Films","enabled":true}]}""",
            """{"libraries":[{"id":"1","enabled":true},{"id":"2"}]}""", """{"libraries":[{"id":"1","enabled":true},3]}""", """{"libraries":[{"id":"1,2","enabled":true}]}""")) {
            val s = Seerr(true, "1" to true, "2" to true).apply { settings = JSONObject(bad) }
            for (r in listOf(refused { s.page().list() }, refused { s.page().switch("1", false) }, refused { s.page().sync() })) assertTrue(bad, r is Unreadable)
            assertEquals(mapOf("1" to true, "2" to true), s.libs)
        }
        assertTrue(sent.none { it.startsWith("GET") })
    }

    @Test fun `a library that is gone, and a page instead of an answer`() {
        assertTrue(refused { Seerr(true, "1" to true).page().switch("9", true) } is Unreadable)
        val s = Seerr(true, "1" to true).apply { settings = "<html>" }
        assertTrue(refused { s.page().sync() } is Unreadable)
    }

    @Test fun `the connection goes without what Seerr keeps itself`() {
        val form = JSONObject("""{"name":"Media","hostname":"jelly.example.org","port":8096,"urlBase":"","libraries":[{"id":"1"}],"serverId":"x","apiKey":"k"}""")
        assertEquals(setOf("hostname", "port", "urlBase"), form.without(MediaLibraries.NOT_SENT).keys().asSequence().toSet())
        assertTrue(form.has("libraries"))
    }
}
