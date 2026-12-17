package org.akanework.gramophone.ui.compose.library

import org.akanework.gramophone.logic.utils.MediaStoreUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class LibraryNavigationTest {
    @Test
    fun albumArtistRouteSurvivesIndexOrderAndIdChanges() {
        val artist = MediaStoreUtils.Artist(10, "Example", mutableListOf(), mutableListOf())
        val route = artist.route(albumArtist = true)
        val indexed = artist.copy(id = 99, title = "EXAMPLE")
        val other = artist.copy(title = "Other")
        assertEquals(Page.ALBUM_ARTIST, route.page)
        assertSame(indexed, listOf(other, indexed).resolve(route))
        assertNull(listOf(other).resolve(route))
    }

    @Test
    fun playlistRouteUsesIdWhenTitleChanges() {
        val original = MediaStoreUtils.Playlist(8, "Original", mutableListOf())
        val renamed = MediaStoreUtils.Playlist(8, "Renamed", mutableListOf())
        val sameTitle = MediaStoreUtils.Playlist(10, "Original", mutableListOf())
        assertSame(renamed, listOf(sameTitle, renamed).resolve(original.route()))
    }

    @Test
    fun searchHistoryMovesQueriesWithoutCaseSensitiveDuplicates() {
        val recent = listOf("First", "EXAMPLE") + List(18) { "Query $it" }
        assertEquals(listOf("example", "First") + List(18) { "Query $it" },
            rememberSearch(recent, "example"))
        assertEquals(20, rememberSearch(recent, "New").size)
        assertSame(recent, rememberSearch(recent, " "))
    }
}
