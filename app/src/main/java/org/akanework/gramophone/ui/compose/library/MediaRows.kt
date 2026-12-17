@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package org.akanework.gramophone.ui.compose.library

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import org.akanework.gramophone.ui.compose.LocalTrackMenu
import androidx.compose.ui.res.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import org.akanework.gramophone.R
import org.akanework.gramophone.ui.compose.CicadaMenu
import org.akanework.gramophone.ui.compose.MenuAction
import org.akanework.gramophone.logic.utils.MediaStoreUtils as Store
import org.akanework.gramophone.ui.compose.Artwork
import org.akanework.gramophone.ui.compose.trackMenuAnchor

internal enum class Layout { COMPACT_LIST, LIST, GRID, ARTIST_LIST }

internal val PageMargin = 20.dp

@Composable
internal fun Section(title: String, top: Dp = 12.dp) {
    Text(title, Modifier.padding(start = PageMargin, top = top, end = PageMargin, bottom = 4.dp),
        fontWeight = FontWeight.Bold, fontSize = 20.sp)
}

@Composable
internal fun DividerLine(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier, 0.5.dp, colorResource(R.color.contrast_colorBackgroundContainer))
}

@Composable
internal fun Store.Item.label(): String = title ?: stringResource(when (this) {
    is Store.Artist -> R.string.unknown_artist
    is Store.Genre -> R.string.unknown_genre
    is Store.Date -> R.string.unknown_year
    is Store.Album -> R.string.unknown_album
    is Store.RecentlyAdded -> R.string.recently_added
    is Store.ManuScript -> R.string.manuscript
    else -> R.string.unknown_playlist
})

@Composable
internal fun LibraryActions.GroupRow(
    item: Store.Item,
    layout: Layout,
    albumArtist: Boolean = false,
    onClick: () -> Unit = { open(item.route(albumArtist)) }
) {
    if (item is Store.Album && layout == Layout.GRID) {
        AlbumGridCard(item, onClick = onClick)
        return
    }
    val title = item.label()
    val count = item.songList.size
    val subtitle = if (item is Store.Album) item.artist ?: stringResource(R.string.unknown_artist)
        else pluralStringResource(R.plurals.songs, count, count)
    val smartFavorites = item is Store.Playlist && item.isSmartFavorites
    val firstTrackArtwork = item.songList.firstOrNull()?.mediaMetadata?.artworkUri
    val art = when (item) {
        is Store.Album -> item.albumArtwork()
        is Store.Playlist -> playlistArtwork(item) ?: firstTrackArtwork.takeUnless { smartFavorites }
        else -> firstTrackArtwork
    }
    var expanded by remember(item) { mutableStateOf(false) }
    Box {
        MediaRow(title, subtitle, art, layout, onClick, { expanded = true },
            fallback = when (item) {
                is Store.Artist -> R.drawable.ic_default_cover_artist
                is Store.Genre -> R.drawable.ic_default_cover_genre
                is Store.Date -> R.drawable.ic_default_cover_date
                is Store.Playlist -> if (smartFavorites) R.drawable.ic_default_cover_favourite
                    else R.drawable.ic_default_cover_playlist
                else -> R.drawable.ic_default_cover
            },
            artist = item is Store.Artist,
            moreMenu = {
                when (item) {
                    is Store.Album -> AlbumMenu(item, expanded) { expanded = false }
                    is Store.Playlist -> PlaylistMenu(item, expanded) { expanded = false }
                    else -> Unit
                }
            })
        if (item !is Store.Album && item !is Store.Playlist) {
            CicadaMenu(expanded, { expanded = false }) {
                MenuAction(text = { Text(stringResource(R.string.play_next)) }, icon = R.drawable.ic_playlist_play, enabled = item.songList.isNotEmpty(), onClick = {
                    expanded = false
                    playback.enqueueNext(item.songList)
                })
            }
        }
    }
}

private fun Store.Album.albumArtwork() = cover ?: songList.firstOrNull()?.mediaMetadata?.artworkUri

@Composable
internal fun LibraryActions.AlbumGridCard(
    album: Store.Album,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = { open(album.route()) }
) {
    var expanded by remember(album) { mutableStateOf(false) }
    Box(modifier) {
        GridCard(
            album.label(),
            album.artist ?: stringResource(R.string.unknown_artist),
            album.albumArtwork(),
            Modifier.combinedClickable(onLongClick = { expanded = true }, onClick = onClick)
        )
        AlbumMenu(album, expanded) { expanded = false }
    }
}

@Composable
internal fun LibraryActions.TrackRow(
    tracks: List<MediaItem>,
    index: Int,
    layout: Layout = Layout.COMPACT_LIST,
    number: String? = null,
    beforePlay: () -> Unit = {}
) {
    val track = tracks[index]
    val meta = track.mediaMetadata
    val selection = LocalSongSelection.current
    val menu = LocalTrackMenu.current
    val start = { selection.start(tracks, track) }
    MediaRow(meta.title?.toString().orEmpty(), meta.artist?.toString() ?: stringResource(R.string.unknown_artist),
        meta.artworkUri, layout,
        onClick = {
            if (selection.active) selection.toggle(track) else {
                beforePlay()
                playback.playFrom(tracks, index)
            }
        },
        onMore = { menu.show(track, false, start) },
        onSelect = start,
        track = track,
        number = number,
        showDivider = (layout != Layout.COMPACT_LIST || index != tracks.lastIndex))
}

@Composable
private fun MediaRow(
    title: String,
    subtitle: String,
    artwork: Any?,
    layout: Layout,
    onClick: () -> Unit,
    onMore: () -> Unit,
    onSelect: (() -> Unit)? = null,
    track: MediaItem? = null,
    number: String? = null,
    fallback: Int = R.drawable.ic_default_cover,
    showDivider: Boolean = true,
    artist: Boolean = false,
    moreMenu: @Composable () -> Unit = {}
) {
    val selection = LocalSongSelection.current
    val editing = track != null && selection.active
    val checked = track != null && selection.marked(track)
    val press = if (editing) null else onSelect
    val action = if (editing) Modifier.semantics { selected = checked }.clickable(onClick = onClick)
        else Modifier.combinedClickable(onLongClick = press, onClick = onClick,
            onLongClickLabel = if (press == null) null else stringResource(R.string.select_songs))
    if (layout == Layout.GRID) {
        val anchor = if (track == null) Modifier else Modifier.trackMenuAnchor(track)
        Box {
            GridCard(title, subtitle, artwork, if (track == null)
                anchor.combinedClickable(onLongClick = onMore, onClick = onClick) else anchor.then(action),
                fallback, artist = artist)
            if (editing) SelectionMark(checked, Modifier.align(Alignment.TopEnd).padding(top = 16.dp, end = 8.dp))
            moreMenu()
        }
        return
    }
    val artistLayout = layout == Layout.ARTIST_LIST
    val large = layout == Layout.LIST
    val size = if (large) 64.dp else 48.dp
    val shape = if (artist || artistLayout) CircleShape else RoundedCornerShape(4.dp)
    Column(Modifier.fillMaxWidth().then(action)) {
        Row(Modifier.fillMaxWidth().heightIn(min = when {
            artistLayout -> 60.dp
            large -> 80.dp
            else -> 66.dp
        }).padding(start = PageMargin, end = PageMargin - 12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (track != null) androidx.compose.animation.AnimatedVisibility(editing) {
                SelectionMark(checked, Modifier.padding(end = 12.dp))
            }
            if (number != null) {
                Text(number, Modifier.width(36.dp), color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp, textAlign = TextAlign.Center)
            } else {
                Artwork(artwork, Modifier.size(size).clip(shape)
                    .border(0.5.dp, colorResource(R.color.contrast_colorOutline), shape), fallback = fallback)
                Spacer(Modifier.width(14.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!artistLayout) Text(subtitle, fontSize = 14.sp, lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (!editing) Box {
                IconButton(onClick = onMore, modifier = if (track == null) Modifier else Modifier.trackMenuAnchor(track)) {
                    Icon(painterResource(R.drawable.ic_ellipsis),
                        if (track != null) stringResource(R.string.track_options)
                        else stringResource(R.string.player_more),
                        Modifier.size(24.dp))
                }
                moreMenu()
            }
        }
        if (showDivider) {
            val titleInset = if (number == null) size + 14.dp else 36.dp
            DividerLine(Modifier.padding(start = PageMargin + titleInset + if (editing) 35.dp else 0.dp, end = PageMargin))
        }
    }
}

@Composable
internal fun GridCard(
    title: String,
    subtitle: String,
    artwork: Any?,
    modifier: Modifier = Modifier,
    fallback: Int = R.drawable.ic_default_cover,
    favorite: Boolean = false,
    artist: Boolean = false
) {
    val shape = if (artist) CircleShape else RoundedCornerShape(6.dp)
    Column(modifier.padding(top = 8.dp, bottom = 12.dp)) {
        Artwork(artwork, Modifier.fillMaxWidth().aspectRatio(1f).clip(shape)
            .border(0.5.dp, colorResource(R.color.contrast_colorOutline), shape), fallback = fallback)
        Row(Modifier.padding(top = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f, fill = false), fontSize = 15.sp, lineHeight = 19.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (favorite) Icon(painterResource(R.drawable.ic_star_filled), null,
                Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Text(subtitle, fontSize = 15.sp, lineHeight = 19.sp, maxLines = 1,
            color = MaterialTheme.colorScheme.onSurfaceVariant, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun Disclosure() {
    Icon(painterResource(R.drawable.ic_disclosure), null, Modifier.size(16.dp),
        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = .32f))
}
