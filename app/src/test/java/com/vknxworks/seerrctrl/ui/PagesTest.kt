package com.vknxworks.seerrctrl.ui

import com.vknxworks.seerrctrl.data.int
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PagesTest {
    private fun answer(total: Int, vararg ids: Int) =
        JSONObject("""{"pageInfo":{"results":$total},"results":[${ids.joinToString { "{\"id\":$it}" }}]}""")

    private fun Pages.ids() = items.map { it.int("id") }

    /** Another filter while the first list still loads: the page has a new list, and the first load is ended. */
    private fun replaced(oldFirst: Boolean) = runBlocking {
        val slow = CompletableDeferred<JSONObject>(); val next = CompletableDeferred<JSONObject>()
        val old = Pages { slow.await() }; val new = Pages { next.await() }
        val a = launch { old.more() }; yield()
        assertTrue(old.loading)
        a.cancel()
        val b = launch { new.more() }; yield()
        assertTrue(new.loading)
        if (oldFirst) { slow.complete(answer(1, 1)); next.complete(answer(2, 7, 8)) } else { next.complete(answer(2, 7, 8)); slow.complete(answer(1, 1)) }
        a.join(); b.join()
        assertEquals(listOf(7, 8), new.ids()); assertNull(new.error); assertFalse(new.loading)
        assertNull(old.error); assertFalse(old.loading)
    }

    @Test fun `a replaced load leaves the new list alone, old answer first`() = replaced(true)
    @Test fun `a replaced load leaves the new list alone, new answer first`() = replaced(false)

    /** The same list: a load that is ended but hasn't stopped yet doesn't hold up the next, and writes nothing any more. */
    private fun within(oldFirst: Boolean) = runBlocking {
        val slow = CompletableDeferred<JSONObject>(); val next = CompletableDeferred<JSONObject>(); var n = 0
        val pages = Pages { if (n++ == 0) withContext(NonCancellable) { slow.await() } else next.await() }
        val a = launch { pages.more() }; yield()
        a.cancel()
        val b = launch { pages.more() }; yield()
        assertEquals(2, n)
        if (oldFirst) {
            slow.complete(answer(1, 1)); a.join()
            assertTrue(pages.loading); assertEquals(emptyList<Int>(), pages.ids())
            next.complete(answer(2, 7, 8))
        } else { next.complete(answer(2, 7, 8)); b.join(); slow.complete(answer(1, 1)) }
        a.join(); b.join()
        assertEquals(listOf(7, 8), pages.ids()); assertEquals(2, pages.total); assertNull(pages.error); assertFalse(pages.loading)
    }

    @Test fun `an ended load of the same list, old answer first`() = within(true)
    @Test fun `an ended load of the same list, new answer first`() = within(false)

    @Test fun `a load that runs isn't started twice`() = runBlocking {
        val slow = CompletableDeferred<JSONObject>(); var n = 0
        val pages = Pages { n++; slow.await() }
        val a = launch { pages.more() }; launch { pages.more() }; yield()
        assertEquals(1, n)
        slow.complete(answer(1, 4)); a.join(); pages.more()
        assertEquals(1, n); assertEquals(listOf(4), pages.ids())
    }

    @Test fun `a fault is shown, and trying again clears it`() = runBlocking {
        var ok = false
        val pages = Pages { if (ok) answer(0) else throw java.io.IOException("no connection") }
        pages.more()
        assertEquals("no connection", pages.error); assertFalse(pages.loading); assertFalse(pages.empty)
        ok = true; pages.more()
        assertNull(pages.error); assertTrue(pages.empty)
    }
}
