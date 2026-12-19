package com.vidalwannabe.cicada.ui.compose.library

import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils
import com.vidalwannabe.cicada.ui.isLocal
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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
    fun localPlaylistDoesNotShadowBuiltInOrImportedLists() {
        val local = MediaStoreUtils.Playlist(-4, "Mix", mutableListOf())
        val others = listOf(-1L, -2L, FAVORITES_PLAYLIST_ID, 4L).map {
            MediaStoreUtils.Playlist(it, "Mix", mutableListOf())
        }
        assertTrue(local.isLocal)
        others.forEach { assertFalse(it.isLocal) }
        assertSame(local, (others + local).resolve(local.route()))
    }

    @Test
    fun replayGenreResolvesByNameWithoutMediaStoreId() {
        val genre = MediaStoreUtils.Genre(27, "Rock", mutableListOf())
        assertSame(genre, listOf(genre).resolve(Route(Page.GENRE, title = "rock")))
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
