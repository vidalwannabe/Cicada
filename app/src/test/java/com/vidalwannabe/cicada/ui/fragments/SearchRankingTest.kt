package com.vidalwannabe.cicada.ui.fragments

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

    @Test fun incrementalRankingStillUsesLibraryOrderWhenRanksAndQueriesChange() {
        val tracks = listOf("Rain", "Nirvana", "Nine", "Nothing", "In Bloom", "NIRVANA")
        val candidates = SearchCandidates(tracks)
        for (query in listOf("N", "Ni", "nir", "NIRVANA", "nir", "bloom", "absent", "nothing")) {
            fun score(title: String) = title.matchQuery(query) {
                title in listOf("Rain", "Nine", "In Bloom") && "Nirvana".contains(query, true)
            }
            assertEquals(tracks.rankMatches(::score), candidates.rank(query, ::score))
        }
    }

    @Test fun extendingASparseQueryOnlyVisitsItsPreviousMatches() {
        val titles = List(10_000) { "Track $it" }
        val candidates = SearchCandidates(titles)
        candidates.rank("999") { it.matchQuery("999") }
        var visited = 0
        val matches = candidates.rank("9999") { visited++; it.matchQuery("9999") }
        assertEquals(listOf("Track 9999"), matches.items)
        assertEquals(19, visited)
    }
}
