package org.akanework.gramophone.ui.compose.library

import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.utils.MediaStoreUtils as Store
import org.akanework.gramophone.ui.compose.trackMenuAnchor

internal fun LazyListScope.homeSection(
    @StringRes title: Int,
    visible: Boolean = true,
    @StringRes subtitle: Int? = null,
    content: @Composable () -> Unit
) {
    if (visible) {
        item(key = title) {
            Column {
                Column(Modifier.padding(start = PageMargin, top = 26.dp, end = PageMargin, bottom = 8.dp)) {
                    Text(stringResource(title), fontSize = 23.sp, letterSpacing = (-.55).sp, fontWeight = FontWeight.Bold)
                    if (subtitle != null) {
                        Text(
                            stringResource(subtitle),
                            Modifier.padding(top = 2.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                }
                content()
            }
        }
    }
}

@Composable
internal fun HomePortraitShelf(content: LazyListScope.(Dp) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        SnappingShelf(cardWidth = (maxWidth * .62f).coerceAtMost(272.dp), spacing = 10.dp, inset = PageMargin, content = content)
    }
}

@Composable
internal fun LibraryActions.HomeAlbumShelf(
    albums: List<Store.Album>,
    rows: Int = 1,
    visibleColumns: Int = 2
) {
    val columns = remember(albums, rows) { albums.chunked(rows) }
    CardShelf(spacing = 10.dp, inset = PageMargin, visibleColumns = visibleColumns) { cardWidth ->
        items(columns) { column ->
            Column(Modifier.width(cardWidth)) {
                column.forEach { album -> AlbumGridCard(album, Modifier.fillMaxWidth()) }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LibraryActions.HomeTrackCards(tracks: List<MediaItem>) {
    CardShelf(spacing = 10.dp, inset = PageMargin) { cardWidth ->
        itemsIndexed(tracks) { index, track ->
            val metadata = track.mediaMetadata
            GridCard(
                metadata.title?.toString() ?: stringResource(R.string.unknown_title),
                metadata.artist?.toString() ?: stringResource(R.string.unknown_artist),
                metadata.artworkUri,
                Modifier.width(cardWidth).trackMenuAnchor(track).combinedClickable(
                    onLongClick = { onTrackAction(track) },
                    onClick = { playback.playFrom(tracks, index) }
                )
            )
        }
    }
}
