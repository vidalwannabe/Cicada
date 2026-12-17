package org.akanework.gramophone.logic.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class TagSeparatorsTest {
    @Test fun noPreferenceKeepsNamesIntact() {
        val names = listOf("Earth, Wind & Fire", "AC/DC")
        assertEquals(names, TagSeparators(emptyList()).split(names))
    }

    @Test fun genresAndArtistsHaveIndependentSeparators() {
        val genres = TagSeparators(listOf(",", ";"))
        val artists = TagSeparators(listOf(" & "))
        assertEquals(listOf("Pop", "Rock", "R&B"), genres.split(listOf(" Pop, Rock; R&B ")))
        assertEquals(listOf("A, B", "C"), artists.split(listOf("A, B & C")))
    }

    @Test fun repeatedFieldsUseFirstSpellingAndIgnoreEmptyNames() {
        val tags = listOf("Pop,, Soul", "pop,SOUL, ", "<unknown>", "Jazz")
        assertEquals(listOf("Pop", "Soul", "Jazz"), TagSeparators(listOf(",")).split(tags))
    }

    @Test fun preservesWhitespaceInACustomSeparator() {
        val tags = TagSeparators(listOf(", "))
        assertEquals(listOf("A,B", "C"), tags.split(listOf("A,B, C")))
    }

    @Test fun matchesLiteralPunctuationAndLongestDelimiterFirst() {
        val separators = TagSeparators(listOf("", " ", "|", "||", " feat. ", "+"))
        assertEquals(listOf("A", "B", "C", "D"), separators.split(listOf("A||B+C feat. D")))
        assertEquals(emptyList<String>(), separators.split(listOf("|", "")))
    }
}
