package com.vidalwannabe.cicada.ui.compose.library

import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.*
import androidx.compose.runtime.*
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.cover
import com.vidalwannabe.cicada.ui.compose.trackMenuAnchor
import com.vidalwannabe.cicada.designsystem.layouts.ArtistCardShelf
import com.vidalwannabe.cicada.designsystem.layouts.CardShelf
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.rows.ShelfHeading
import com.vidalwannabe.cicada.designsystem.components.cards.GridCard

internal fun LazyListScope.homeSection(
    @StringRes title: Int,
    visible: Boolean = true,
    titleArgument: String? = null,
    onAction: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    if (!visible) return
    item(key = title) {
        val label = if (titleArgument == null) stringResource(title) else stringResource(title, titleArgument)
        ShelfHeading(label, onAction)
        content()
    }
}

@Composable
internal fun LibraryActions.HomeAlbumShelf(albums: List<Store.Album>) {
    CardShelf { width ->
        items(albums) { album -> AlbumGridCard(album, Modifier.width(width), shelf = true) }
    }
}

@Composable
internal fun LibraryActions.ArtistShelf(artists: List<Store.Artist>) {
    val favorites = starredArtists()
    ArtistCardShelf { width ->
        items(artists) { artist -> HomeArtistCard(artist, width, artist.title?.lowercase() in favorites) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LibraryActions.HomeTrackCards(tracks: List<MediaItem>) {
    CardShelf { cardWidth ->
        itemsIndexed(tracks) { index, track ->
            val metadata = track.mediaMetadata
            Box(Modifier.width(cardWidth).trackMenuAnchor(track).musicTap(
                onLongClick = { onTrackAction(track) }, onClick = { playback.playFrom(tracks, index) })) {
                GridCard(metadata.title?.toString() ?: stringResource(R.string.unknown_title),
                    metadata.artist?.toString() ?: stringResource(R.string.unknown_artist), track.cover(),
                    favorite = track.mediaId in LocalFavorites.current, shelf = true)
            }
        }
    }
}
