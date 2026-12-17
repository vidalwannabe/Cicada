package org.akanework.gramophone.ui.compose.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class HomeSuggestionsTest {
    @Test
    fun shuffleContainsEachFavoriteExactlyOnce() {
        val favorites = listOf("8", "5", "24", "8")
        val suggestions = shuffledFavorites(favorites, seed = 42) { it }

        assertEquals(favorites.toSet(), suggestions.toSet())
        assertEquals(favorites.toSet().size, suggestions.size)
        assertEquals(emptyList<String>(), shuffledFavorites(emptyList<String>(), seed = 42) { it })
    }

    @Test
    fun addingFavoritesPreservesTheOrderOfExistingFavoritesForTheSameSeed() {
        val favorites = (1..24).map(Int::toString)
        val suggestions = shuffledFavorites(favorites, seed = 42) { it }
        val updated = shuffledFavorites(favorites + "25", seed = 42) { it }

        assertEquals(suggestions, updated.filter { it in favorites })
        assertNotEquals(suggestions, shuffledFavorites(favorites, seed = 43) { it })
    }
}
