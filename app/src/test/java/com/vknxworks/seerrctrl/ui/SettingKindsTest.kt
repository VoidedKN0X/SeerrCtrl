package com.vknxworks.seerrctrl.ui

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingKindsTest {
    @Test fun whatTheServerHoldsNothingForKeepsItsKind() {
        for (k in listOf("blocklistedTagsLimit", "apiRequestTimeout", "port", "priority")) assertEquals(k, SettingKind.NUMBER, SettingKinds.of(k, null, null))
        assertEquals(SettingKind.NUMBER, SettingKinds.of("port", "50", null))
        assertEquals(SettingKind.LIST, SettingKinds.of("animeTags", null, "intlist"))
        assertEquals(SettingKind.SWITCH, SettingKinds.of("authMethodToken", null, null))
        assertEquals(SettingKind.TEXT, SettingKinds.of("webAppUrl", null, null))
        assertEquals(SettingKind.UNSET, SettingKinds.of("somethingNew", null, null))
        assertEquals(SettingKind.TEXT, SettingKinds.of("somethingNew", "x", null))
    }

    @Test fun aSettingLeftOutIsOnlySentWithAValue() {
        val s = FormState(JSONObject("""{"options":{"url":"x"}}"""))
        s.put("options.username", "")
        assertFalse((s.obj.getJSONObject("options")).has("username"))
        s.put("options.username", "alex")
        assertEquals("alex", s.get("options.username"))
        s.put("options.username", "")
        assertFalse((s.obj.getJSONObject("options")).has("username"))
        // Once saved with a value, an emptied text is sent, or the server would keep the old one.
        s.put("options.username", "alex"); s.saved(); s.put("options.username", "")
        assertEquals("", s.obj.getJSONObject("options").get("username"))
        s.put("port", 80); s.put("port", null); s.put("tags", JSONArray())
        assertFalse(s.obj.has("port") || s.obj.has("tags"))
        assertTrue(s.hasNothing("port"))
        assertFalse(s.hasNothing("options.url"))
    }

    @Test fun aNullStaysAKeyOfTheServer() {
        val s = FormState(JSONObject("""{"activeAnimeProfileId":null}"""))
        s.put("activeAnimeProfileId", null)
        assertTrue(s.obj.has("activeAnimeProfileId"))
    }

    @Test fun aLanguageProfileNotChosenIsLeftOut() {
        val o = SettingKinds.serviceBody(JSONObject("""{"id":3,"activeLanguageProfileId":null,"activeAnimeProfileId":null}"""))
        assertEquals("""["activeAnimeProfileId"]""", JSONArray(o.keys().asSequence().toList()).toString())
        assertEquals(2, SettingKinds.serviceBody(JSONObject("""{"activeLanguageProfileId":2}""")).getInt("activeLanguageProfileId"))
    }

    @Test fun aSwitchAnOlderServerEntryLacksIsOnlySentWhenTouched() {
        for (k in SettingKinds.LATER_SWITCHES) assertEquals(k, SettingKind.SWITCH, SettingKinds.of(k, null, null))
        val s = FormState(JSONObject("""{"id":0,"name":"Radarr","port":7878}"""))
        s.put("name", "Films")
        assertEquals(setOf("name", "port"), SettingKinds.serviceBody(s.obj).keys().asSequence().toSet())
        s.set("preventSearch", true)
        assertEquals(setOf("name", "port", "preventSearch"), SettingKinds.serviceBody(s.obj).keys().asSequence().toSet())
    }

    @Test fun agentsOfferWhatTheServerKnows() {
        for ((v, thread, variables) in listOf(Triple("3.4.0", true, true), Triple("3.3.1", false, true), Triple("v3.0.0", false, true), Triple("2.7.3", false, false), Triple("develop-abc", true, true), Triple("", false, false))) {
            assertEquals(v, thread, "options.webhookThreadId" in SettingKinds.agentAlso("discord", v))
            assertEquals(v, variables, "options.supportVariables" in SettingKinds.agentAlso("webhook", v))
        }
        assertTrue("options.token" in SettingKinds.agentAlso("ntfy", ""))
        assertTrue(SettingKinds.agentAlso("slack", "3.5.0").isEmpty())
    }
}
