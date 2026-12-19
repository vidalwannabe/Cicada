package com.vidalwannabe.cicada.ui.compose.library

import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store

internal enum class PlaylistSortOrder(val labelRes: Int, val defaultAscending: Boolean) {
    PLAYLIST_ORDER(R.string.sort_playlist_order, true),
    TITLE(R.string.sort_by_name, true),
    ARTIST(R.string.sort_by_artist, true),
    ALBUM(R.string.sort_by_album, true),
    RELEASE_DATE(R.string.sort_release_date, false)
}

internal enum class ArtistAlbumSort(val labelRes: Int, val defaultAscending: Boolean) {
    RELEASE_DATE(R.string.sort_release_date, false),
    TITLE(R.string.sort_by_name, true),
    DATE_ADDED(R.string.sort_date_added, false)
}

internal data class TrackSortKey(
    val title: String,
    val artist: String,
    val album: String,
    val disc: Int,
    val track: Int,
    val releaseDate: String
)

internal data class AlbumSortKey(
    val title: String,
    val releaseDate: String,
    val dateAdded: Long
)

private fun MediaItem.sortKey() = TrackSortKey(
    title = mediaMetadata.title?.toString().orEmpty(),
    artist = mediaMetadata.artist?.toString().orEmpty(),
    album = mediaMetadata.albumTitle?.toString().orEmpty(),
    disc = mediaMetadata.discNumber?.takeIf { it > 0 } ?: 1,
    track = mediaMetadata.trackNumber?.takeIf { it > 0 } ?: Int.MAX_VALUE,
    releaseDate = mediaMetadata.extras?.getString("ReleaseDate")?.takeIf { it.isNotBlank() }
        ?: (mediaMetadata.releaseYear ?: mediaMetadata.recordingYear)?.takeIf { it > 0 }?.toString()
        ?: ""
)

private fun Store.Album.sortKey() = AlbumSortKey(
    title = title.orEmpty(),
    releaseDate = songList.firstNotNullOfOrNull {
        it.mediaMetadata.extras?.getString("ReleaseDate")?.takeIf { date -> date.isNotBlank() }
    } ?: albumYear?.takeIf { it > 0 }?.toString() ?: "",
    dateAdded = songList.maxOfOrNull { it.mediaMetadata.extras?.getLong("AddDate") ?: 0L } ?: 0L
)

internal fun <T> sortByPlaylistOrder(
    items: List<T>,
    order: PlaylistSortOrder,
    ascending: Boolean = order.defaultAscending,
    keyOf: (T) -> TrackSortKey
): List<T> {
    if (items.size <= 1) return items
    if (order == PlaylistSortOrder.PLAYLIST_ORDER) {
        return if (ascending) items else items.asReversed()
    }
    if (order == PlaylistSortOrder.RELEASE_DATE) {
        // Keep undated tracks at the end in both directions.
        val (dated, undated) = items.partition { keyOf(it).releaseDate.isNotEmpty() }
        val sortedDated = if (ascending) {
            dated.sortedWith(compareBy<T> { keyOf(it).releaseDate }.thenBy { keyOf(it).title.lowercase() })
        } else {
            dated.sortedWith(compareByDescending<T> { keyOf(it).releaseDate }.thenBy { keyOf(it).title.lowercase() })
        }
        return sortedDated + undated.sortedBy { keyOf(it).title.lowercase() }
    }
    val comparator = when (order) {
        PlaylistSortOrder.TITLE -> compareBy<T> { keyOf(it).title.lowercase() }
            .thenBy { keyOf(it).artist.lowercase() }
        PlaylistSortOrder.ARTIST -> compareBy<T> { keyOf(it).artist.lowercase() }
            .thenBy { keyOf(it).album.lowercase() }
            .thenBy { keyOf(it).disc }
            .thenBy { keyOf(it).track }
            .thenBy { keyOf(it).title.lowercase() }
        PlaylistSortOrder.ALBUM -> compareBy<T> { keyOf(it).album.lowercase() }
            .thenBy { keyOf(it).disc }
            .thenBy { keyOf(it).track }
            .thenBy { keyOf(it).title.lowercase() }
        PlaylistSortOrder.PLAYLIST_ORDER, PlaylistSortOrder.RELEASE_DATE -> error("Handled above")
    }
    return items.sortedWith(if (ascending) comparator else comparator.reversed())
}

internal fun <T> sortByArtistAlbumOrder(
    items: List<T>,
    order: ArtistAlbumSort,
    ascending: Boolean = order.defaultAscending,
    keyOf: (T) -> AlbumSortKey
): List<T> {
    if (items.size <= 1) return items
    return when (order) {
        ArtistAlbumSort.RELEASE_DATE -> {
            val (dated, undated) = items.partition { keyOf(it).releaseDate.isNotEmpty() }
            val sortedDated = if (ascending) {
                dated.sortedWith(compareBy<T> { keyOf(it).releaseDate }.thenBy { keyOf(it).dateAdded })
            } else {
                dated.sortedWith(compareByDescending<T> { keyOf(it).releaseDate }.thenByDescending { keyOf(it).dateAdded })
            }
            sortedDated + undated.sortedBy { keyOf(it).title.lowercase() }
        }
        ArtistAlbumSort.TITLE -> {
            val comparator = compareBy<T> { keyOf(it).title.lowercase() }
            items.sortedWith(if (ascending) comparator else comparator.reversed())
        }
        ArtistAlbumSort.DATE_ADDED -> {
            val comparator = compareBy<T> { keyOf(it).dateAdded }.thenBy { keyOf(it).title.lowercase() }
            items.sortedWith(if (ascending) comparator else comparator.reversed())
        }
    }
}

internal fun sortPlaylistTracks(
    tracks: List<MediaItem>,
    order: PlaylistSortOrder,
    ascending: Boolean = order.defaultAscending
): List<MediaItem> = sortByPlaylistOrder(tracks, order, ascending) { it.sortKey() }

internal fun sortArtistAlbums(
    albums: List<Store.Album>,
    order: ArtistAlbumSort,
    ascending: Boolean = order.defaultAscending
): List<Store.Album> = sortByArtistAlbumOrder(albums, order, ascending) { it.sortKey() }
