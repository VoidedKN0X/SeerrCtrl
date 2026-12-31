package com.vknxworks.seerrctrl.ui

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TypedNumbersTest {
    @Test fun everyKeyOfAListIsTaken() {
        for (t in listOf("1", "1,", "1, ", "1, 2")) assertTrue(t, TypedNumbers.mayBeList(t))
        assertEquals(listOf(1L), TypedNumbers.list("1,"))
        assertEquals(listOf(1L, 2L), TypedNumbers.list("1,2"))
        assertEquals(listOf(1L, 2L), TypedNumbers.list("1, 2,"))
        assertEquals(listOf(1L, 2L), TypedNumbers.list("1 2"))
        for (t in listOf("1x", "1-", "99999999999999999999")) assertFalse(t, TypedNumbers.mayBeList(t))
        assertEquals(listOf("a b", "c"), TypedNumbers.words("a b, c,"))
    }

    @Test fun aNumberIsWorthWhatIsTyped() {
        assertEquals(7979L, TypedNumbers.one("7979"))
        assertEquals(1.5, TypedNumbers.one("1,5"))
        assertEquals(-1L, TypedNumbers.one("-1"))
        assertNull(TypedNumbers.one("-"))
        assertNull(TypedNumbers.one(""))
        for (t in listOf("7x", "1.2.3", "1-")) assertFalse(t, TypedNumbers.mayBeOne(t))
    }

    @Test fun nothingIsSavedWhileANumberIsMissing() {
        val s = FormState(JSONObject().put("port", 7878).put("name", "Radarr"))
        s.unfinished("port")
        s.set("name", "Films")
        assertFalse(s.complete)
        assertEquals(7878, s.get("port"))
        s.set("port", 7979L)
        assertTrue(s.complete)
        assertEquals(7979L, s.get("port"))
        s.unfinished("port"); s.reset(JSONObject().put("port", 1))
        assertTrue(s.complete)
    }
}
