package com.vknxworks.seerrctrl.data

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Reading Seerr's answers: a missing or null value never throws and never turns into the text "null". */
class JsonTest {
    private val o = JSONObject("""{"title":"Dune","empty":"","none":null,"id":438631,"big":7000000000,"vote":7.8,"ok":true,"text":"12",
        "mediaInfo":{"status":5},"genres":[{"id":1},{"id":2},"odd"],"names":["a","b"],"ids":[3,4]}""")

    @Test fun texts() {
        assertEquals("Dune", o.str("title"))
        assertNull(o.str("none"))
        assertNull(o.str("missing"))
        assertNull((null as JSONObject?).str("title"))
    }

    @Test fun numbers() {
        assertEquals(438631, o.int("id"))
        assertEquals(7, o.int("missing", 7))
        assertNull(o.intOrNull("missing"))
        assertNull(o.intOrNull("none"))
        assertEquals(7_000_000_000L, o.long("big"))
        assertEquals(7.8, o.dbl("vote")!!, 1e-9)
        assertNull(o.dbl("missing"))
    }

    @Test fun flagsAndNesting() {
        assertTrue(o.bool("ok"))
        assertFalse(o.bool("missing"))
        assertTrue(o.bool("missing", true))
        assertEquals(5, o.obj("mediaInfo").int("status"))
        assertNull(o.obj("missing"))
        assertEquals(0, o.obj("missing").int("status"))
    }

    @Test fun lists() {
        assertEquals(listOf(1, 2), o.objs("genres").map { it.int("id") })
        assertEquals(emptyList<JSONObject>(), o.objs("missing"))
        assertEquals(listOf("a", "b"), o.arr("names").strings())
        assertEquals(listOf(3, 4), o.arr("ids").ints())
        assertEquals(emptyList<String>(), (null as JSONArray?).strings())
    }

    @Test fun yearOfADate() {
        assertEquals("2021", year("2021-09-15"))
        assertNull(year(""))
        assertNull(year(null))
        assertNull(year("soon"))
    }

    @Test fun aCopyIsItsOwnObject() {
        val copy = o.deepCopy()
        copy.put("title", "Other")
        copy.getJSONObject("mediaInfo").put("status", 1)
        assertEquals("Dune", o.str("title"))
        assertEquals(5, o.obj("mediaInfo").int("status"))
    }

    @Test fun `an answer without what was asked for isn't nothing`() {
        for (no in listOf("", "  ", "null", "<html></html>", "\"text\"")) assertFalse(no, isAnswer(jsonIn(no)))
        for (yes in listOf("{}", "[]", "[1]", "3")) assertTrue(yes, isAnswer(jsonIn(yes)))
    }

    @Test fun `an unknown number stays unknown`() {
        assertEquals(438631L, o.longOrNull("id"))
        assertEquals(0L, JSONObject("""{"permissions":0}""").longOrNull("permissions"))
        for (no in listOf("missing", "none", "title", "ok")) assertNull(no, o.longOrNull(no))
    }
}
