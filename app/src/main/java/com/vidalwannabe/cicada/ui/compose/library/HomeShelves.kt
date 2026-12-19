package com.vidalwannabe.cicada.ui.compose.library

import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.musicTypography
import com.vidalwannabe.cicada.ui.compose.cover
import com.vidalwannabe.cicada.ui.compose.musicTap
import com.vidalwannabe.cicada.ui.compose.trackMenuAnchor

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
internal fun ShelfHeading(title: String, onAction: (() -> Unit)? = null) {
    Row(Modifier.padding(horizontal = PageMargin).padding(top = 23.dp, bottom = 9.dp)
        .then(if (onAction == null) Modifier else Modifier.musicTap(onClick = onAction)),
        verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f, fill = false), style = musicTypography.headlineSmall)
        if (onAction != null) androidx.compose.material3.Icon(painterResource(R.drawable.ic_disclosure),
            null, Modifier.padding(start = 3.dp).size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun HomePortraitShelf(fraction: Float = .62f, content: LazyListScope.(Dp) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        SnappingShelf(cardWidth = (maxWidth * fraction).coerceAtMost(272.dp), spacing = 12.dp, inset = PageMargin, content = content)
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
    CardShelf { width ->
        items(artists) { artist -> HomeArtistCard(artist, width) }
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
