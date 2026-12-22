package com.vknxworks.seerrctrl.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SharedLinkTest {
    @Test fun tmdbPages() {
        assertEquals(SharedLink.Tmdb("movie/603"), SharedLink.parse("https://www.themoviedb.org/movie/603-the-matrix"))
        assertEquals(SharedLink.Tmdb("tv/1399"), SharedLink.parse("Game of Thrones\nhttps://themoviedb.org/tv/1399?language=nl"))
        assertEquals(SharedLink.Tmdb("person/31"), SharedLink.parse("m.themoviedb.org/person/31"))
        assertEquals(SharedLink.Tmdb("collection/2344"), SharedLink.parse("(HTTPS://WWW.THEMOVIEDB.ORG/Collection/2344)"))
    }

    @Test fun imdbPages() {
        assertEquals(SharedLink.Imdb("tt0133093"), SharedLink.parse("The Matrix https://www.imdb.com/title/tt0133093/?ref_=x"))
        assertEquals(SharedLink.Imdb("nm0000206"), SharedLink.parse("https://m.imdb.com/name/nm0000206"))
        assertEquals(SharedLink.Imdb("tt0133093"), SharedLink.parse("imdb.com/de/title/TT0133093"))
    }

    @Test fun theFirstLinkWins() {
        assertEquals(SharedLink.Imdb("tt0133093"), SharedLink.parse("https://imdb.com/title/tt0133093 or https://themoviedb.org/movie/603"))
        assertEquals(SharedLink.Tmdb("movie/603"), SharedLink.parse("https://themoviedb.org/movie/603 or https://imdb.com/title/tt0133093"))
    }

    @Test fun whatIsNotALink() {
        assertNull(SharedLink.parse(null))
        assertNull(SharedLink.parse("  "))
        assertNull(SharedLink.parse("https://example.org/movie/603"))
        assertNull(SharedLink.parse("https://notthemoviedb.org/movie/603"))
        assertNull(SharedLink.parse("https://www.themoviedb.org/movie/0"))
        assertNull(SharedLink.parse("https://www.themoviedb.org/list/603"))
        assertNull(SharedLink.parse("https://www.imdb.com/title/tt12"))
        // A link beyond the first 4000 characters isn't looked for.
        assertNull(SharedLink.parse("x".repeat(4000) + " https://themoviedb.org/movie/603"))
    }

    @Test fun imdbSearchResultBecomesAPage() {
        fun r(json: String) = JSONObject(json)
        assertEquals("movie/603", SharedLink.routeFromSearch(listOf(r("""{"id":603,"mediaType":"movie"}"""))))
        assertEquals("tv/1399", SharedLink.routeFromSearch(listOf(r("""{"id":0,"mediaType":"movie"}"""), r("""{"mediaType":"collection","id":5}"""), r("""{"id":1399,"mediaType":"tv"}"""))))
        assertEquals("person/31", SharedLink.routeFromSearch(listOf(r("""{"id":31,"mediaType":"person"}"""))))
        assertNull(SharedLink.routeFromSearch(emptyList()))
        assertNull(SharedLink.routeFromSearch(listOf(r("""{"mediaType":"movie"}"""))))
    }
}
