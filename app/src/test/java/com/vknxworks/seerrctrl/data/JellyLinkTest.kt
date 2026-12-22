package com.vknxworks.seerrctrl.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class JellyLinkTest {
    @Test fun everythingSeerrKnowsGoesAlong() {
        val d = JSONObject("""{"id":603,"title":"The Matrix","releaseDate":"1999-03-31","imdbId":"tt0133093"}""")
        assertEquals("jellyctrl://item?type=movie&tmdb=603&imdb=tt0133093&title=The%20Matrix&year=1999", JellyLink.movie(d))
    }

    @Test fun idsFromOtherPlacesAndATitleWithSigns() {
        val d = JSONObject("""{"originalTitle":"Amélie & Co: 100% + 1?","externalIds":{"imdbId":"tt0211915"},"mediaInfo":{"tmdbId":194}}""")
        assertEquals("jellyctrl://item?type=movie&tmdb=194&imdb=tt0211915&title=Am%C3%A9lie%20%26%20Co%3A%20100%25%20%2B%201%3F", JellyLink.movie(d))
    }

    @Test fun aTitleAloneIsEnoughAndOddIdsAreLeftOut() {
        assertEquals("jellyctrl://item?type=movie&title=Dune", JellyLink.movie(JSONObject("""{"id":0,"title":" Dune ","imdbId":"nm123","releaseDate":"soon"}""")))
    }

    @Test fun nothingToGoOn() {
        assertNull(JellyLink.movie(JSONObject("""{"title":"  "}""")))
        assertNull(JellyLink.movie(JSONObject("{}")))
    }
}
