package com.vidalwannabe.cicada.ui.compose

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.round
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils
import com.vidalwannabe.cicada.logic.utils.DatabaseUtils
import com.vidalwannabe.cicada.ui.LibraryViewModel
import com.vidalwannabe.cicada.ui.MainActivity

internal data class TrackDestination(val action: Int, val track: MediaItem, val name: String? = null)

internal data class TrackGroupLink(val name: String, val indexed: Boolean)

@Composable
internal fun LibraryViewModel.indexedTrack(mediaId: String): MediaItem? {
    val tracks = mediaItemList.observeValue()
    return remember(tracks, mediaId) { tracks?.firstOrNull { it.mediaId == mediaId } }
}

@Composable
internal fun LibraryViewModel.trackArtistCredits(track: MediaItem): List<TrackGroupLink> {
    val artistGroups = artistItemList.observeValue()
    val metadata = track.mediaMetadata
    return remember(artistGroups, track) {
        val tags = metadata.extras?.getStringArray("Artists").orEmpty().filter(String::isNotBlank)
        trackGroupLinks(track.mediaId, artistGroups, tags, metadata.artist?.toString())
    }
}

private fun trackGroupLinks(
    trackId: String,
    groups: List<MediaStoreUtils.Item>?,
    tags: List<String>,
    fallback: String?
): List<TrackGroupLink> {
    val indexedNames = groups.orEmpty().mapNotNull { group ->
        group.title?.takeIf { name ->
            name.isNotBlank() && group.songList.any { it.mediaId == trackId }
        }
    }
    val namesInTagOrder = tags.map { name ->
        indexedNames.firstOrNull { it.equals(name, ignoreCase = true) } ?: name
    }
    return (namesInTagOrder + indexedNames)
        .ifEmpty { listOfNotNull(fallback?.takeIf(String::isNotBlank)) }
        .distinctBy { it.lowercase() }
        .map { TrackGroupLink(it, indexed = it in indexedNames) }
}

internal class TrackMenuState {
    data class Request(val item: MediaItem, val fromPlayer: Boolean, val offset: Offset?, val onSelect: (() -> Unit)?)

    private var anchor: Pair<String, Offset>? = null
    var request by mutableStateOf<Request?>(null)
        private set

    fun mark(mediaId: String, offset: Offset) {
        anchor = mediaId to offset
    }

    fun show(item: MediaItem, fromPlayer: Boolean, onSelect: (() -> Unit)? = null) {
        request = Request(item, fromPlayer, anchor?.takeIf { it.first == item.mediaId }?.second, onSelect)
        anchor = null
    }

    fun dismiss() {
        request = null
    }
}

internal val LocalTrackMenu = staticCompositionLocalOf<TrackMenuState> { error("No track menu host") }

// A track can appear in multiple rows and in the player at the same time.
// Capture the pressed anchor without intercepting clicks or list scrolling.
internal fun Modifier.trackMenuAnchor(item: MediaItem): Modifier = composed {
    val menu = LocalTrackMenu.current
    val anchor = remember { mutableStateOf<LayoutCoordinates?>(null) }
    onGloballyPositioned { anchor.value = it }
        .pointerInput(menu, item.mediaId) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                anchor.value?.takeIf { it.isAttached }?.let {
                    menu.mark(item.mediaId, it.positionInRoot() + Offset(0f, it.size.height.toFloat()))
                }
            }
        }
}

@Composable
internal fun TrackMenu(
    activity: MainActivity,
    menu: TrackMenuState,
    navigate: (TrackDestination, fromPlayer: Boolean) -> Unit
) {
    // Keep the anchor and contents mounted through DropdownMenu’s exit animation.
    val open = menu.request
    var closing by remember { mutableStateOf<TrackMenuState.Request?>(null) }
    val request = open ?: closing ?: return
    LaunchedEffect(open) {
        if (open == null) kotlinx.coroutines.delay(180)
        closing = open
    }
    val library = activity.libraryViewModel
    val item = request.item
    val mediaId = item.mediaId
    val current = library.indexedTrack(mediaId)
    val metadata = (current ?: item).mediaMetadata

    fun select(action: Int, name: String? = null) {
        menu.dismiss()
        navigate(TrackDestination(action, current ?: item, name), request.fromPlayer)
    }

    val albums = library.albumItemList.observeValue()
    val album = remember(albums, mediaId) {
        albums?.firstOrNull { group -> group.songList.any { it.mediaId == mediaId } }
    }
    val albumName = album?.title?.takeIf { it.isNotBlank() }
        ?: metadata.albumTitle?.toString()?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.unknown_album)
    val artists = library.trackArtistCredits(current ?: item)
    val groups = library.genreItemList.observeValue()
    val genres = remember(groups, current, item) {
        trackGroupLinks(mediaId, groups,
            metadata.extras?.getStringArray("Genres").orEmpty().filter(String::isNotBlank),
            metadata.genre?.toString())
    }
    val anchor = request.offset?.let { Modifier.absoluteOffset { it.round() } }
        ?: Modifier.wrapContentSize()
    Box(anchor) {
        CicadaMenu(expanded = open != null, onDismissRequest = menu::dismiss) {
            MenuPreview((current ?: item).cover(), metadata.title?.toString().orEmpty(),
                metadata.artist?.toString() ?: albumName)
            val playlists = library.privatePlaylistList.observeValue()
            val id = mediaId.toLongOrNull()
            if (id != null && current != null) {
                val saved = remember(playlists, id) { DatabaseUtils.isFavourite(id, library) }
                MenuAction({ Text(stringResource(if (saved) R.string.home_remove_favorite_track
                    else R.string.home_add_favorite_track)) }, {
                    menu.dismiss()
                    library.setFavorite(id, !saved, activity.applicationContext)
                }, icon = if (saved) R.drawable.ic_star_filled else R.drawable.ic_star)
            }
            request.onSelect?.let { begin ->
                MenuAction(text = { Text(stringResource(R.string.select_songs)) }, icon = R.drawable.ic_check_mark,
                    onClick = { menu.dismiss(); begin() })
            }
            if (!request.fromPlayer) {
                MenuAction(
                    text = { Text(stringResource(R.string.play_next)) }, icon = R.drawable.ic_playlist_play,
                    onClick = {
                        menu.dismiss()
                        activity.playback.enqueueNext(listOf(item))
                    }
                )
            }
            MenuAction(
                text = { Text(stringResource(R.string.menu_album)) }, icon = R.drawable.ic_album,
                enabled = album != null,
                onClick = { select(R.id.album, album?.title) }
            )
            artists.forEach { artist ->
                MenuAction(
                    text = { Text(stringResource(R.string.go_to_name, artist.name)) }, icon = R.drawable.ic_library_link_icon_artists,
                    enabled = artist.indexed,
                    onClick = { select(R.id.artist, artist.name) }
                )
            }
            genres.forEach { genre ->
                MenuAction(
                    text = { Text(stringResource(R.string.go_to_genre, genre.name)) }, icon = R.drawable.ic_genres,
                    enabled = genre.indexed,
                    onClick = { select(R.id.genres, genre.name) }
                )
            }
            MenuAction(
                text = { Text(stringResource(R.string.menu_song_info)) }, icon = R.drawable.ic_info,
                enabled = current != null,
                onClick = { select(R.id.details) }
            )
        }
    }
}
