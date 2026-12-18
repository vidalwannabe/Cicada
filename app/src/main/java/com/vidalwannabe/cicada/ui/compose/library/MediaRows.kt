@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import com.vidalwannabe.cicada.ui.compose.*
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
import androidx.compose.ui.res.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store

internal enum class Layout { COMPACT_LIST, LIST, GRID, ARTIST_LIST }

internal val PageMargin = 20.dp
internal val GridCoverShape = RoundedCornerShape(6.dp)
internal val LocalFavorites = compositionLocalOf { emptySet<String>() }
internal val LocalCurrentTrack = compositionLocalOf<String?> { null }
internal val LocalAlbumFavorites = compositionLocalOf { emptySet<String>() }

@Composable
internal fun Section(title: String, top: Dp = 12.dp) {
    Text(title, Modifier.padding(start = PageMargin, top = top, end = PageMargin, bottom = 4.dp),
        style = musicTypography.headlineSmall)
}

@Composable
internal fun DividerLine(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier, 0.5.dp, colorResource(R.color.music_separator))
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
    shelf: Boolean = false,
    showDivider: Boolean = true,
    onClick: () -> Unit = { open(item.route(albumArtist)) }
) {
    if (item is Store.Album && layout == Layout.GRID) {
        AlbumGridCard(item, shelf = shelf, onClick = onClick)
        return
    }
    val title = item.label()
    val count = item.songList.size
    val subtitle = if (item is Store.Album) item.artist ?: stringResource(R.string.unknown_artist)
        else pluralStringResource(R.plurals.songs, count, count)
    val smartFavorites = item is Store.Playlist && item.isSmartFavorites
    val firstTrackArtwork = item.songList.firstOrNull()?.cover()
    val art = when (item) {
        is Store.Album -> item.coverModel()
        is Store.Artist -> item.portrait()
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
            artist = item is Store.Artist, shelf = shelf, showDivider = showDivider,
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
                }, showDivider = false)
            }
        }
    }
}

@Composable
internal fun LibraryActions.AlbumGridCard(
    album: Store.Album,
    modifier: Modifier = Modifier,
    shelf: Boolean = false,
    onClick: () -> Unit = { open(album.route()) }
) {
    var expanded by remember(album) { mutableStateOf(false) }
    Box(modifier) {
        GridCard(
            album.label(),
            album.artist ?: stringResource(R.string.unknown_artist),
            album.coverModel(),
            Modifier.musicTap(onLongClick = { expanded = true }, onClick = onClick),
            favorite = album.favoriteKey() in LocalAlbumFavorites.current, shelf = shelf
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
    hideArtist: Boolean = false,
    caption: String? = null,
    quickFavorite: Boolean = false,
    showDivider: Boolean = layout != Layout.COMPACT_LIST || index != tracks.lastIndex,
    beforePlay: () -> Unit = {}
) {
    val track = tracks[index]
    val meta = track.mediaMetadata
    val selection = LocalSongSelection.current
    val menu = LocalTrackMenu.current
    val start = { selection.start(tracks, track) }
    MediaRow(meta.title?.toString() ?: stringResource(R.string.unknown_title),
        if (hideArtist) "" else caption ?: meta.artist?.toString() ?: stringResource(R.string.unknown_artist),
        track.cover(), layout,
        onClick = {
            if (selection.active) selection.toggle(track) else {
                beforePlay()
                playback.playFrom(tracks, index)
            }
        },
        onMore = { menu.show(track, false, start) },
        onSelect = start,
        onFavorite = if (!quickFavorite) null else track.mediaId.toLongOrNull()?.let { id ->
            { saved -> library.setFavorite(id, saved, activity.applicationContext) }
        },
        track = track,
        number = number,
        showDivider = showDivider)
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
    onFavorite: ((Boolean) -> Unit)? = null,
    track: MediaItem? = null,
    number: String? = null,
    fallback: Int = R.drawable.ic_default_cover,
    showDivider: Boolean = true,
    artist: Boolean = false,
    shelf: Boolean = false,
    moreMenu: @Composable () -> Unit = {}
) {
    val selection = LocalSongSelection.current
    val editing = track != null && selection.active
    val checked = track != null && selection.marked(track)
    val press = if (editing) null else onSelect ?: onMore
    val action = Modifier.then(if (editing) Modifier.semantics { selected = checked } else Modifier)
        .musicTap(scale = if (layout == Layout.GRID) .965f else .99f, onLongClick = press, onClick = onClick)
    val favorite = track != null && track.mediaId in LocalFavorites.current
    val current = track != null && track.mediaId == LocalCurrentTrack.current
    if (layout == Layout.GRID) {
        val anchor = if (track == null) Modifier else Modifier.trackMenuAnchor(track)
        Box {
            GridCard(title, subtitle, artwork, anchor.then(action), fallback, favorite, artist, shelf)
            if (editing) SelectionMark(checked, Modifier.align(Alignment.TopEnd).padding(top = 16.dp, end = 8.dp))
            moreMenu()
        }
        return
    }
    val artistLayout = layout == Layout.ARTIST_LIST
    val large = layout == Layout.LIST
    val size = when {
        large -> 62.dp
        artistLayout -> 48.dp
        else -> 44.dp
    }
    val shape = if (artist || artistLayout) CircleShape else RoundedCornerShape(5.dp)
    val tint = MaterialTheme.colorScheme.primary
    Column(Modifier.fillMaxWidth().then(action)) {
        Row(Modifier.fillMaxWidth().heightIn(min = when {
            number != null && subtitle.isBlank() -> 45.dp
            artistLayout -> 60.dp
            large -> 74.dp
            else -> 56.dp
        }).padding(end = PageMargin - 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(PageMargin), Alignment.Center) {
                if (favorite && !editing && onFavorite == null) Icon(painterResource(R.drawable.ic_star_filled), null, Modifier.size(12.dp), tint)
            }
            if (track != null) androidx.compose.animation.AnimatedVisibility(editing) {
                SelectionMark(checked, Modifier.padding(end = 12.dp))
            }
            if (number != null) {
                Box(Modifier.width(28.dp).padding(end = 6.dp), Alignment.Center) {
                    if (current) PlaybackIndicator(Modifier.size(20.dp), tint)
                    else Text(number, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = musicTypography.bodyMedium, textAlign = TextAlign.Center)
                }
            } else {
                Box(Modifier.size(size).clip(shape).border(.5.dp, colorResource(R.color.contrast_colorOutline), shape),
                    Alignment.Center) {
                    Artwork(artwork, Modifier.fillMaxSize(), fallback = fallback)
                    if (current) {
                        Box(Modifier.matchParentSize().background(androidx.compose.ui.graphics.Color.Black.copy(.42f)))
                        PlaybackIndicator(Modifier.size(24.dp),
                            androidx.compose.ui.graphics.Color.White)
                    }
                }
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                Text(title, style = musicTypography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!artistLayout && subtitle.isNotBlank()) Text(subtitle, style = musicTypography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (!editing && onFavorite != null) MusicIconButton(
                if (favorite) R.drawable.ic_star_filled else R.drawable.ic_star,
                if (favorite) R.string.home_remove_favorite_track else R.string.home_add_favorite_track,
                tint = if (favorite) tint else MaterialTheme.colorScheme.onSurfaceVariant,
                background = androidx.compose.ui.graphics.Color.Transparent) { onFavorite(!favorite) }
            if (!editing && !artistLayout) Box {
                MusicIconButton(R.drawable.ic_ellipsis, if (track != null) R.string.track_options else R.string.player_more,
                    if (track == null) Modifier else Modifier.trackMenuAnchor(track), glyph = 19.dp,
                    tint = MaterialTheme.colorScheme.onSurface, background = androidx.compose.ui.graphics.Color.Transparent,
                    onClick = onMore)
                moreMenu()
            } else if (artistLayout) moreMenu()
        }
        if (showDivider) {
            val inset = if (number == null) size + 12.dp else 28.dp
            DividerLine(Modifier.padding(start = PageMargin + inset + if (editing) 35.dp else 0.dp))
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
    artist: Boolean = false,
    shelf: Boolean = false
) {
    val shape = if (artist) CircleShape else GridCoverShape
    Column(if (shelf) modifier else modifier.padding(top = 6.dp, bottom = 10.dp)) {
        Artwork(artwork, Modifier.fillMaxWidth().aspectRatio(1f).clip(shape)
            .border(0.5.dp, colorResource(R.color.contrast_colorOutline), shape), fallback = fallback)
        CardCaption(title, subtitle, favorite)
    }
}

@Composable
internal fun CardCaption(title: String, subtitle: String, favorite: Boolean = false) {
    Row(Modifier.padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, Modifier.weight(1f, fill = false), fontSize = 14.sp, lineHeight = 17.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (favorite) Icon(painterResource(R.drawable.ic_star_filled), null,
            Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
    }
    Text(subtitle, fontSize = 14.sp, lineHeight = 17.sp, maxLines = 1,
        color = MaterialTheme.colorScheme.onSurfaceVariant, overflow = TextOverflow.Ellipsis)
}

@Composable
internal fun Disclosure() {
    Icon(painterResource(R.drawable.ic_disclosure), null, Modifier.size(16.dp),
        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = .32f))
}
