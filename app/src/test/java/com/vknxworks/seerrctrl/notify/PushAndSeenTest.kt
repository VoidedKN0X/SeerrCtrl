package com.vknxworks.seerrctrl.notify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PushAndSeenTest {
    @Test fun aWebhookMessageFromSeerr() {
        val e = PushEvent.parse("""{"app":"SeerrCtrl","notification_type":"media_pending","media_type":"movie","media_tmdbid":"603","request_id":"41","issue_id":""}""")
        assertEquals(PushEvent("MEDIA_PENDING", 41, 0), e)
        assertTrue(e.type in PushEvent.REQUEST_TYPES)
        assertFalse(e.aboutIssue)
    }

    @Test fun anIssueMessage() {
        val e = PushEvent.parse("""{"notification_type":" ISSUE_COMMENT ","request_id":"","issue_id":" 7 "}""")
        assertEquals(PushEvent("ISSUE_COMMENT", 0, 7), e)
        assertTrue(e.aboutIssue)
    }

    @Test fun anythingElseIsAnEventWithoutNumbers() {
        assertEquals(PushEvent("", 0, 0), PushEvent.parse(null))
        assertEquals(PushEvent("", 0, 0), PushEvent.parse("hello"))
        assertEquals(PushEvent("", 0, 0), PushEvent.parse("[1,2]"))
        assertEquals(PushEvent("TEST_NOTIFICATION", 0, 0), PushEvent.parse("""{"notification_type":"TEST_NOTIFICATION","request_id":"-3","issue_id":"abc"}"""))
    }

    @Test fun theTemplateIsWhatParseReads() {
        val filled = PushEvent.TEMPLATE.replace("{{notification_type}}", "MEDIA_AVAILABLE").replace("{{request_id}}", "12")
            .replace("{{issue_id}}", "").replace("{{media_type}}", "tv").replace("{{media_tmdbid}}", "1399")
        assertEquals(PushEvent("MEDIA_AVAILABLE", 12, 0), PushEvent.parse(filled))
    }

    @Test fun aShortSeenListIsLeftAlone() {
        val seen = setOf("1", "2", "3")
        assertEquals(seen, SeenIds.trim(seen, setOf("2"), max = 3))
    }

    @Test fun trimmingKeepsWhatIsStillListedAndTheNewestRest() {
        val seen = (1..10).map { it.toString() }.toSet()
        val kept = SeenIds.trim(seen, current = setOf("1", "2"), max = 5)
        assertEquals(setOf("1", "2", "10", "9", "8"), kept)
    }

    @Test fun everythingStillListedIsKeptEvenBeyondTheLimit() {
        val seen = (1..10).map { it.toString() }.toSet()
        assertEquals(seen, SeenIds.trim(seen, current = seen, max = 4))
    }

    @Test fun idsThatAreNotNumbersGoFirst() {
        assertEquals(setOf("9", "8"), SeenIds.trim(setOf("x", "8", "9"), emptySet(), max = 2))
    }

    @Test fun keysToKeepAddsTheCurrentOnes() {
        assertEquals(setOf("50", "3", "2"), SeenIds.keysToKeep(setOf("1", "2", "3"), setOf("50"), max = 3))
    }
}
