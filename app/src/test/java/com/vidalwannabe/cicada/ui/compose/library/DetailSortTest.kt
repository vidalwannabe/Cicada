package com.vidalwannabe.cicada.ui.compose.library

import org.junit.Assert.assertEquals
import org.junit.Test

class DetailSortTest {
    private data class FakeTrack(val id: String, val key: TrackSortKey)
    private data class FakeAlbum(val id: Long, val key: AlbumSortKey)

    private fun track(
        id: String,
        title: String,
        artist: String,
        album: String,
        releaseDate: String = "",
        disc: Int = 1,
        number: Int = Int.MAX_VALUE
    ) = FakeTrack(id, TrackSortKey(title, artist, album, disc, number, releaseDate))

    private fun album(
        id: Long,
        title: String,
        releaseDate: String = "",
        addDate: Long = 0L
    ) = FakeAlbum(id, AlbumSortKey(title, releaseDate, addDate))

    @Test
    fun playlistOrderRestoresAndReverses() {
        val original = listOf(
            track("1", "Zebra", "Bob", "B", "2020-01-01"),
            track("2", "Alpha", "Ana", "A", "2022-05-01"),
            track("3", "Middle", "Carl", "C", "2019-03-01")
        )

        assertEquals(
            listOf("1", "2", "3"),
            sortByPlaylistOrder(original, PlaylistSortOrder.PLAYLIST_ORDER, true) { it.key }.map { it.id }
        )
        assertEquals(
            listOf("3", "2", "1"),
            sortByPlaylistOrder(original, PlaylistSortOrder.PLAYLIST_ORDER, false) { it.key }.map { it.id }
        )
    }

    @Test
    fun playlistSortByTitleArtistAlbum() {
        val list = listOf(
            track("1", "Zebra", "Bob", "B", disc = 1, number = 2),
            track("2", "Alpha", "Ana", "C", disc = 1, number = 1),
            track("3", "Beta", "Ana", "A", disc = 1, number = 1)
        )

        assertEquals(
            listOf("2", "3", "1"),
            sortByPlaylistOrder(list, PlaylistSortOrder.TITLE, true) { it.key }.map { it.id }
        )
        assertEquals(
            listOf("1", "3", "2"),
            sortByPlaylistOrder(list, PlaylistSortOrder.TITLE, false) { it.key }.map { it.id }
        )
        assertEquals(
            listOf("3", "2", "1"),
            sortByPlaylistOrder(list, PlaylistSortOrder.ARTIST, true) { it.key }.map { it.id }
        )
        assertEquals(
            listOf("3", "1", "2"),
            sortByPlaylistOrder(list, PlaylistSortOrder.ALBUM, true) { it.key }.map { it.id }
        )
    }

    @Test
    fun playlistSortByReleaseDateKeepsUndatedLast() {
        val list = listOf(
            track("2", "NoDate", "A", "X", releaseDate = ""),
            track("1", "Old", "A", "X", releaseDate = "2018-01-01"),
            track("3", "New", "A", "X", releaseDate = "2024-06-15")
        )

        assertEquals(
            listOf("3", "1", "2"),
            sortByPlaylistOrder(list, PlaylistSortOrder.RELEASE_DATE, false) { it.key }.map { it.id }
        )
        assertEquals(
            listOf("1", "3", "2"),
            sortByPlaylistOrder(list, PlaylistSortOrder.RELEASE_DATE, true) { it.key }.map { it.id }
        )
    }

    @Test
    fun artistAlbumsSortByReleaseDateTitleAndDateAdded() {
        val albums = listOf(
            album(1, "Gamma", "2021-03-01", addDate = 300),
            album(2, "Alpha", "2024-01-10", addDate = 100),
            album(3, "Beta", "", addDate = 200)
        )

        assertEquals(
            listOf(2L, 1L, 3L),
            sortByArtistAlbumOrder(albums, ArtistAlbumSort.RELEASE_DATE, false) { it.key }.map { it.id }
        )
        assertEquals(
            listOf(1L, 2L, 3L),
            sortByArtistAlbumOrder(albums, ArtistAlbumSort.RELEASE_DATE, true) { it.key }.map { it.id }
        )
        assertEquals(
            listOf(2L, 3L, 1L),
            sortByArtistAlbumOrder(albums, ArtistAlbumSort.TITLE, true) { it.key }.map { it.id }
        )
        assertEquals(
            listOf(1L, 3L, 2L),
            sortByArtistAlbumOrder(albums, ArtistAlbumSort.DATE_ADDED, false) { it.key }.map { it.id }
        )
        assertEquals(
            listOf(2L, 3L, 1L),
            sortByArtistAlbumOrder(albums, ArtistAlbumSort.DATE_ADDED, true) { it.key }.map { it.id }
        )
    }
}
