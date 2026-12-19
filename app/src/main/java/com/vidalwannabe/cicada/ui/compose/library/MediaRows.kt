@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.vidalwannabe.cicada.ui.compose.library

import com.vidalwannabe.cicada.ui.compose.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.*
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.designsystem.layouts.Layout
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.menus.CicadaMenu
import com.vidalwannabe.cicada.designsystem.components.menus.MenuAction
import com.vidalwannabe.cicada.designsystem.components.menus.MenuPreview
import com.vidalwannabe.cicada.designsystem.components.rows.MediaRow
import com.vidalwannabe.cicada.designsystem.components.cards.GridCard

internal val LocalFavorites = compositionLocalOf { emptySet<String>() }
internal val LocalCurrentTrack = compositionLocalOf<String?> { null }
internal val LocalAlbumFavorites = compositionLocalOf { emptySet<String>() }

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
            playlist = item is Store.Playlist,
            favorite = item is Store.Playlist && layout != Layout.GRID && isPlaylistFavorite(item),
            moreMenu = {
                when (item) {
                    is Store.Album -> AlbumMenu(item, expanded) { expanded = false }
                    is Store.Playlist -> PlaylistMenu(item, expanded) { expanded = false }
                    is Store.Artist -> ArtistMenu(item, expanded) { expanded = false }
                    else -> Unit
                }
            })
        if (item !is Store.Album && item !is Store.Playlist && item !is Store.Artist) {
            val hasTracks = item.songList.isNotEmpty()
            CicadaMenu(expanded, { expanded = false }) {
                MenuPreview(art, title, subtitle)
                MenuAction(text = { Text(stringResource(R.string.player_play)) }, icon = R.drawable.ic_apple_play,
                    enabled = hasTracks, onClick = {
                        expanded = false
                        playback.playAll(item.songList, shuffle = false)
                    })
                MenuAction(text = { Text(stringResource(R.string.shuffle)) }, icon = R.drawable.ic_shuffle,
                    enabled = hasTracks, onClick = {
                        expanded = false
                        playback.playAll(item.songList, shuffle = true)
                    })
                MenuAction(text = { Text(stringResource(R.string.play_next)) }, icon = R.drawable.ic_playlist_play,
                    enabled = hasTracks, onClick = {
                        expanded = false
                        playback.enqueueNext(item.songList)
                    })
                MenuAction(text = { Text(stringResource(R.string.play_last)) }, icon = R.drawable.ic_playlist_play_last,
                    enabled = hasTracks, onClick = {
                        expanded = false
                        playback.enqueueLast(item.songList)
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
    showDivider: Boolean = index != tracks.lastIndex,
    onRemoveFromPlaylist: (() -> Unit)? = null,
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
        onMore = { menu.show(track, false, start, onRemoveFromPlaylist) },
        onSelect = start,
        track = true,
        editing = selection.active,
        checked = selection.marked(track),
        favorite = track.mediaId in LocalFavorites.current,
        current = track.mediaId == LocalCurrentTrack.current,
        anchor = Modifier.trackMenuAnchor(track),
        number = number,
        showDivider = showDivider)
}
