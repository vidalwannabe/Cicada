package com.vidalwannabe.cicada.ui.compose.library

import org.junit.Assert.assertEquals
import org.junit.Test

class BrowseCategoriesTest {
    @Test
    fun deduplicatesSharedTopArtistAcrossGenres() {
        val soul = listOf(
            GenreArtCandidate("ray charles", "genius", "ray-portrait"),
            GenreArtCandidate("ray charles", "genius2", "ray-portrait"),
            GenreArtCandidate("nina simone", "pastel", "nina-portrait")
        )
        val rnb = listOf(
            GenreArtCandidate("ray charles", "genius", "ray-portrait"),
            GenreArtCandidate("alicia keys", "songs in a minor", "alicia-portrait")
        )
        val funk = listOf(
            GenreArtCandidate("ray charles", "genius", "ray-portrait"),
            GenreArtCandidate("tim maia", "racional", "tim-portrait")
        )
        val selected = selectUniqueGenreArt(listOf(soul, rnb, funk))
        assertEquals(listOf("ray-portrait", "alicia-portrait", "tim-portrait"), selected)
    }

    @Test
    fun fallsBackToDistinctCoverThenFirstCandidate() {
        val first = listOf(GenreArtCandidate("shared", "album-a", "art-a"))
        val second = listOf(
            GenreArtCandidate("shared", "album-a", "art-a"),
            GenreArtCandidate("shared", "album-b", "art-b")
        )
        val third = listOf(GenreArtCandidate("shared", "album-a", "art-a"))
        val empty = emptyList<GenreArtCandidate<String>>()
        assertEquals(listOf("art-a", "art-b", "art-a", null), selectUniqueGenreArt(listOf(first, second, third, empty)))
    }
}
