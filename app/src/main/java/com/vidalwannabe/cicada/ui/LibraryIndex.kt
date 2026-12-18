package com.vidalwannabe.cicada.ui

import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store

/** Built off the UI thread alongside the scan. All values reference the same library snapshot. */
internal class LibraryIndex(store: Store.LibraryStoreClass? = null) {
    val tracks = store?.songList.orEmpty().associateBy { it.mediaId }
    val artists = store?.artistList.orEmpty().associateBy { it.title?.lowercase() }
    val albumArtists = store?.albumArtistList.orEmpty().associateBy { it.title?.lowercase() }
    val genres = store?.genreList.orEmpty().associateBy { it.title?.lowercase() }
    private val albums = store?.albumList.orEmpty().associateBy { it.id }

    fun album(track: MediaItem): Store.Album? {
        val extras = track.mediaMetadata.extras
        return albums[extras?.takeIf { it.containsKey("AlbumId") }?.getLong("AlbumId")]
    }
}
