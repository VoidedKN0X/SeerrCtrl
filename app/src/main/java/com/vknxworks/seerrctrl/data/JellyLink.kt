package com.vknxworks.seerrctrl.data

import org.json.JSONObject
import java.net.URLEncoder

/**
 * The link that opens a movie's page in JellyCtrl, the Ctrl app for Jellyfin:
 * `jellyctrl://item?type=movie&tmdb=603&imdb=tt0133093&title=The%20Matrix&year=1999`. Every id Seerr knows goes
 * along with the title and year, so JellyCtrl finds the movie whichever of them Jellyfin has.
 */
object JellyLink {
    const val PACKAGE = "com.vknxworks.jellyctrl"

    private fun enc(s: String): String = URLEncoder.encode(s, "UTF-8").replace("+", "%20")

    /** Null when Seerr's details [d] carry neither an id nor a title. JellyCtrl takes movies; series stay with the browser. */
    fun movie(d: JSONObject): String? {
        val tmdb = d.intOrNull("id")?.takeIf { it > 0 } ?: d.obj("mediaInfo").intOrNull("tmdbId")?.takeIf { it > 0 }
        val imdb = (d.str("imdbId") ?: d.obj("externalIds").str("imdbId") ?: d.obj("mediaInfo").str("imdbId"))?.takeIf { Regex("^tt\\d{1,10}$").matches(it) }
        val title = (d.str("title") ?: d.str("originalTitle"))?.trim()?.take(300)?.ifBlank { null }
        if (tmdb == null && imdb == null && title == null) return null
        return buildString {
            append("jellyctrl://item?type=movie")
            tmdb?.let { append("&tmdb=").append(it) }
            imdb?.let { append("&imdb=").append(it) }
            title?.let { append("&title=").append(enc(it)) }
            year(d.str("releaseDate"))?.let { append("&year=").append(it) }
        }
    }
}
