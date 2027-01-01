package com.vknxworks.seerrctrl.ui

import org.json.JSONArray
import org.json.JSONObject

/** What a setting is shown as. [UNSET]: nothing there, and not known what Seerr takes, so it's shown and not edited. */
internal enum class SettingKind { SWITCH, GROUP, LIST, NUMBER, TEXT, UNSET }

internal object SettingKinds {
    /** Switches of a Radarr or Sonarr server that an older Seerr didn't have yet. */
    val LATER_SWITCHES = listOf("syncEnabled", "preventSearch", "tagRequests")

    /** Seerr's settings that are always a number: shown as one even when the server holds nothing, or a text, there. (A number that may be left empty is named "int" by its screen.) */
    private val NUMBERS = setOf("port", "smtpPort", "priority", "blocklistedTagsLimit", "apiRequestTimeout", "forceMinTtl", "forceMaxTtl")

    /** Seerr's settings that are on or off and may hold nothing. */
    private val SWITCHES = setOf("useSsl", "supportVariables", "authMethodUsernamePassword", "authMethodToken") + LATER_SWITCHES

    /** Seerr's settings that are a text. */
    private val TEXTS = setOf(
        "applicationTitle", "applicationUrl", "discoverRegion", "streamingRegion", "originalLanguage", "blocklistRegion", "blocklistLanguage", "blocklistedTags", "youtubeUrl", "locale",
        "name", "ip", "hostname", "urlBase", "apiKey", "externalUrl", "webAppUrl", "externalHostname", "jellyfinForgotPasswordUrl", "user", "password", "bypassFilter", "baseUrl",
        "activeDirectory", "activeAnimeDirectory", "emailFrom", "senderName", "smtpHost", "authUser", "authPass", "pgpPrivateKey", "pgpPassword", "botUsername", "botAvatarUrl",
        "webhookUrl", "webhookRoleId", "webhookThreadId", "authHeader", "botAPI", "chatId", "messageThreadId", "accessToken", "channelTag", "userToken", "token", "topic", "tags", "username",
        "sound",
    )

    fun of(key: String, value: Any?, forced: String?): SettingKind = when {
        value is Boolean || value == null && forced == "bool" -> SettingKind.SWITCH
        value is JSONObject -> SettingKind.GROUP
        value is JSONArray || value == null && forced == "intlist" -> SettingKind.LIST
        value is Number || forced == "int" || forced == "number" -> SettingKind.NUMBER
        value != null -> if (key in NUMBERS) SettingKind.NUMBER else SettingKind.TEXT
        forced == "string" -> SettingKind.TEXT
        key in SWITCHES -> SettingKind.SWITCH
        key in NUMBERS -> SettingKind.NUMBER
        key in TEXTS -> SettingKind.TEXT
        else -> SettingKind.UNSET
    }

    /** The settings of a notification agent that Seerr leaves out of its answer while they aren't set. [version]: the server's, if it's known. */
    fun agentAlso(agent: String, version: String): List<String> {
        val num = version.removePrefix("v").split('.', '-').map { it.toIntOrNull() }.takeWhile { it != null }.filterNotNull()
        // (A development version has no number. Older servers would keep what they don't know without using it.)
        fun since(a: Int, b: Int) = version.isNotEmpty() && (num.size < 2 || num[0] > a || num[0] == a && num[1] >= b)
        return when (agent) {
            "email" -> listOf("authUser", "authPass", "pgpPrivateKey", "pgpPassword")
            "discord" -> listOf("botUsername", "botAvatarUrl") + if (since(3, 4)) listOf("webhookThreadId") else emptyList()
            "telegram" -> listOf("botUsername")
            "pushbullet" -> listOf("channelTag")
            "webhook" -> listOf("authHeader") + if (since(3, 0)) listOf("supportVariables") else emptyList()
            "ntfy" -> listOf("authMethodUsernamePassword", "username", "password", "authMethodToken", "token")
            else -> emptyList()
        }.map { "options.$it" }
    }

    /** A Radarr or Sonarr server as Seerr takes it: the number is in the address, and a language profile that isn't chosen is left out (Seerr refuses a null there). */
    fun serviceBody(o: JSONObject): JSONObject = JSONObject(o.toString()).apply {
        remove("id")
        if (isNull("activeLanguageProfileId")) remove("activeLanguageProfileId")
    }
}
