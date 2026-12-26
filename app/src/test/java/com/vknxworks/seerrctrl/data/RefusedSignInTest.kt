package com.vknxworks.seerrctrl.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RefusedSignInTest {
    private fun answer(code: Int, body: String) = ApiException(code, "", own = seerrSaid(body))

    @Test fun onlySeerrsOwnNoCounts() {
        val own = """{"status":403,"error":"You do not have permission to access this endpoint"}"""
        assertTrue(RefusedSignIn.isRefusal(answer(403, own)))
        assertTrue(RefusedSignIn.isRefusal(answer(401, """{"message":"Unauthorized"}""")))
        assertFalse(RefusedSignIn.isRefusal(answer(403, "<html>Sign in to the network</html>")))
        assertFalse(RefusedSignIn.isRefusal(answer(401, "")))
        assertFalse(RefusedSignIn.isRefusal(answer(500, own)))
        assertFalse(RefusedSignIn.isRefusal(answer(429, own)))
    }

    @Test fun onlySeerrsVeryOwnNoSignsOut() {
        assertTrue(saysSignedOut(403, """{"status":403,"error":"You do not have permission to access this endpoint"}"""))
        // Gateways and pages in between: stays signed in.
        for (between in listOf("""{"message":"Unauthorized"}""", """{"error":"access_denied"}""", """{"status":401,"error":"Unauthorized"}""", """{"status":403,"error":""}""", "<html>Sign in</html>", "")) {
            assertFalse(between, saysSignedOut(401, between))
            assertFalse(between, saysSignedOut(403, between))
        }
        assertFalse(saysSignedOut(500, """{"status":500,"error":"broken"}"""))
    }

    @Test fun whetherTheSessionWorksIsAskedOnceAMinute() {
        val asked = AskedLately()
        assertTrue(asked.mayAsk("a", 5))
        assertFalse(asked.mayAsk("a", 59_000))
        assertTrue(asked.mayAsk("b", 59_000))
        assertTrue(asked.mayAsk("b", 119_000))
    }

    @Test fun aNewSignInOrAnotherServerIsAskedAgain() {
        val old = RefusedSignIn.mark("https://seerr.example.org", "s%3Aone")
        assertEquals(old, RefusedSignIn.mark("https://seerr.example.org", "s%3Aone"))
        assertNotEquals(old, RefusedSignIn.mark("https://seerr.example.org", "s%3Atwo"))
        assertNotEquals(old, RefusedSignIn.mark("https://other.example.org", "s%3Aone"))
        assertFalse(old.contains("one"))
    }
}
