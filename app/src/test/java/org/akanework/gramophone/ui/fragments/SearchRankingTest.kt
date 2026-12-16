package org.akanework.gramophone.ui.fragments

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchRankingTest {
    @Test fun exactArtistComesBeforeRelatedAlbumsAndSongs() {
        val query = "kanye west"
        val artists = listOf("Kanye West & Friends", "Kanye West").rankMatches { it.matchQuery(query) }
        val album = "The Life of Pablo".matchQuery(query) { true }
        val song = "Kanye West Tribute".matchQuery(query)
        assertEquals("Kanye West", artists.items.first())
        assertTrue(artists.best < album && artists.best < song)
    }

    @Test fun albumTitleBeatsPartialArtistNameAndRelatedTrack() {
        val query = "the life of pablo"
        val artist = "The Life of Pablo Band".matchQuery(query)
        val album = "The Life of Pablo".matchQuery(query)
        val song = "Wolves".matchQuery(query) { true }
        assertTrue(album < artist && album < song)
    }

    @Test fun exactSongBeatsPrefixesAndSubstringsAndExcludesUnrelatedTitles() {
        val songs = listOf("Only Wolves", "Wolves Live", "Waves", "Wolves")
        val matches = songs.rankMatches { it.matchQuery("wolves") }
        assertEquals(listOf("Wolves", "Wolves Live", "Only Wolves"), matches.items)
        assertEquals(Match.NONE, songs.rankMatches { it.matchQuery("absent") }.best)
    }
}
