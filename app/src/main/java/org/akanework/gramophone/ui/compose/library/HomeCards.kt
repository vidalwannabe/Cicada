@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package org.akanework.gramophone.ui.compose.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.utils.MediaStoreUtils as Store
import org.akanework.gramophone.ui.compose.Artwork
import org.akanework.gramophone.ui.compose.trackMenuAnchor

@Composable
internal fun LibraryActions.HomeArtistCard(artist: Store.Artist, width: Dp) {
    val name = artist.label()
    val artwork = artist.songList.firstOrNull()?.mediaMetadata?.artworkUri
    val onClick = { open(artist.route()) }
    Column(Modifier.width(width).clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Artwork(artwork, Modifier.fillMaxWidth().aspectRatio(1f).clip(CircleShape),
            fallback = R.drawable.ic_default_cover_artist)
        Text(name, Modifier.fillMaxWidth().padding(top = 8.dp), fontSize = 15.sp,
            textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun LibraryActions.HomeUnfinishedCard(album: Store.Album, width: Dp) {
    var expanded by remember(album) { mutableStateOf(false) }
    val artist = remember(album) { album.creditedArtists().joinToString(", ") }
    val shape = RoundedCornerShape(10.dp)
    Box(Modifier.width(width)) {
        Column(Modifier.clip(shape).combinedClickable(
            onLongClick = { expanded = true }, onClick = { open(album.route()) }
        )) {
            Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(shape)) {
                Artwork(album.cover ?: album.songList.firstOrNull()?.mediaMetadata?.artworkUri,
                    Modifier.matchParentSize())
                IconButton(
                    onClick = { resumeAlbum(album) },
                    modifier = Modifier.align(Alignment.BottomStart).padding(8.dp).size(48.dp)
                        .background(Color.White.copy(alpha = 0.85f), CircleShape)
                ) {
                    Icon(painterResource(R.drawable.ic_apple_play), stringResource(R.string.home_resume_album),
                        Modifier.size(24.dp), tint = Color.Black)
                }
            }
            Text(album.label(), Modifier.padding(top = 8.dp), fontSize = 16.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
            Text(artist.ifEmpty { stringResource(R.string.unknown_artist) },
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
        }
        AlbumMenu(album, expanded) { expanded = false }
    }
}

@Composable
internal fun LibraryActions.HomeSongShelf(tracks: List<MediaItem>, favoriteIds: Set<String>) {
    if (tracks.isEmpty()) return
    val rows = tracks.size.coerceAtMost(4)
    val rowHeight = dimensionResource(R.dimen.list_height)
    val state = rememberLazyGridState()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val (width, gap, padding) = with(LocalDensity.current) {
            val viewport = constraints.maxWidth
            val inset = minOf(PageMargin.roundToPx(), viewport / 4)
            val columnGap = if (tracks.size > rows) inset else 0
            val end = inset + columnGap
            // Match the final scroll limit to the interval between column starts.
            Triple(
                (viewport - inset - end).toDp(),
                columnGap.toDp(),
                PaddingValues(start = inset.toDp(), end = end.toDp())
            )
        }
        LazyHorizontalGrid(
            rows = GridCells.Fixed(rows),
            modifier = Modifier.fillMaxWidth().height(rowHeight * rows),
            state = state,
            contentPadding = padding,
            horizontalArrangement = Arrangement.spacedBy(gap),
            flingBehavior = rememberSnapFlingBehavior(state, SnapPosition.Start)
        ) {
            items(tracks.size, key = { tracks[it].mediaId }) { index ->
                val track = tracks[index]
                HomeSongRow(
                    tracks = tracks, track = track,
                    saved = track.mediaId in favoriteIds,
                    modifier = Modifier.width(width),
                    onPlay = { playback.playFrom(tracks, index) }
                )
            }
        }
    }
}

@Composable
private fun LibraryActions.HomeSongRow(
    tracks: List<MediaItem>,
    track: MediaItem,
    saved: Boolean,
    modifier: Modifier,
    onPlay: () -> Unit
) {
    val metadata = track.mediaMetadata
    val artist = metadata.artist?.toString()?.takeIf(String::isNotBlank)
        ?: stringResource(R.string.unknown_artist)
    val year = metadata.releaseYear?.takeIf { it > 0 } ?: metadata.recordingYear?.takeIf { it > 0 }
    val subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant
    val id = track.mediaId.toLongOrNull()
    var favorite by remember(track.mediaId, saved) { mutableStateOf(saved) }
    val selection = LocalSongSelection.current
    val start = { selection.start(tracks, track) }
    val menu = org.akanework.gramophone.ui.compose.LocalTrackMenu.current
    Row(
        modifier.combinedClickable(onLongClick = start, onClick = {
            if (selection.active) selection.toggle(track) else onPlay()
        }),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selection.active) SelectionMark(selection.marked(track), Modifier.padding(end = 10.dp))
        Artwork(metadata.artworkUri, Modifier.size(48.dp).clip(RoundedCornerShape(5.dp)))
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(metadata.title?.toString() ?: stringResource(R.string.unknown_title), fontSize = 16.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(artist, Modifier.weight(1f, fill = false), color = subtitleColor, fontSize = 13.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (year != null) {
                    Text(" • $year", color = subtitleColor, fontSize = 13.sp, maxLines = 1)
                }
            }
        }
        if (selection.active) return@Row
        IconToggleButton(checked = favorite, enabled = id != null, onCheckedChange = { checked ->
            if (id != null) {
                favorite = checked
                library.setFavorite(id, checked, activity.applicationContext)
            }
        }) {
            Icon(
                painterResource(if (favorite) R.drawable.ic_star_filled else R.drawable.ic_star),
                stringResource(if (favorite) R.string.home_remove_favorite_track else R.string.home_add_favorite_track),
                Modifier.size(22.dp),
                tint = if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = { menu.show(track, false, start) }, modifier = Modifier.trackMenuAnchor(track)) {
            Icon(painterResource(R.drawable.ic_ellipsis), stringResource(R.string.track_options),
                Modifier.size(24.dp))
        }
    }
}
