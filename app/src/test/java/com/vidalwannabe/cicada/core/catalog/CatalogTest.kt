package com.vidalwannabe.cicada.core.catalog

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class CatalogTest {
    @Test fun queriesUseOnlyEscapedMusicNames() {
        val key = CatalogKey("Björk & Co", "First + Second", "Side / A?")
        assertTrue(key.audioDb.endsWith("searchtrack.php?s=Bj%C3%B6rk%20%26%20Co&t=Side%20%2F%20A%3F"))
        assertTrue(key.deezer.contains("Bj%C3%B6rk%20%26%20Co"))
        assertNull("<unknown>".tag())
        assertNull(" null ".tag())
    }

    @Test fun rejectNamesakesAndUntrustedImages() {
        val key = CatalogKey("El Mar", "Azul")
        val rows = JSONObject("""{"data":[
            {"title":"Azul","artist":{"name":"Tribute"},"cover_xl":"https://cdn-images.dzcdn.net/wrong"},
            {"title":"Azul!","artist":{"name":"el mar"},"cover_big":"https://cdn-images.dzcdn.net/right",
             "cover_xl":"https://cdn-images.dzcdn.net.invalid/fake"}]}""")
        assertEquals("https://cdn-images.dzcdn.net/right", key.deezerArt(rows))
        assertNull(CatalogKey("El Mar", "Azul (Live)").deezerArt(rows))
        assertFalse(trustedImage("http://cdn-images.dzcdn.net/insecure"))
        assertFalse(trustedImage("https://user@cdn-images.dzcdn.net/art"))
        assertFalse(trustedImage("https://cdn-images.dzcdn.net/images/artist/00000000000000000000000000000000/cover.jpg"))
    }

    @Test fun biographyPrefersLocaleAndFallsBackToEnglish() {
        val response = JSONObject("""{"artists":[{"strArtist":"Luz","strBiographyPT":"Em português",
            "strBiographyEN":"English","strGenre":"Soul","intFormedYear":"2006","strCountry":"UK"}]}""")
        val key = CatalogKey("LUZ")
        val artist = key.audioInfo(response, "pt")
        assertEquals("Em português", artist?.description)
        assertEquals("English", key.audioInfo(response, "de")?.description)
        assertEquals(2006, artist?.year)
        assertNull(CatalogKey("Luz cover").audioInfo(response, "pt"))
    }

    @Test fun tracksAcceptOnlyTheRequestedRelease() {
        val response = JSONObject("""{"track":[{"strArtist":"Ana","strAlbum":"Chegada","strTrack":"Amanhã",
            "intDuration":"150000","intTrackNumber":"3","intCD":"1","strMood":"Calm"}]}""")
        val info = CatalogKey("Ana", "Chegada", "Amanhã").audioInfo(response, "pt")
        assertEquals(150000L, info?.duration)
        assertEquals(3, info?.number)
        assertNull(CatalogKey("Ana", "Live", "Amanhã").audioInfo(response, "pt"))
    }
}
