package com.vidalwannabe.cicada.ui.compose

import com.vidalwannabe.cicada.ui.compose.library.playStation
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
import com.vidalwannabe.cicada.designsystem.components.menus.MenuExitMillis
import com.vidalwannabe.cicada.designsystem.components.menus.CicadaMenu
import com.vidalwannabe.cicada.designsystem.components.menus.MenuPreview
import com.vidalwannabe.cicada.designsystem.components.menus.MenuAction
import com.vidalwannabe.cicada.designsystem.components.menus.MenuGroupDivider

internal data class TrackDestination(val action: Int, val track: MediaItem, val name: String? = null)

internal data class TrackGroupLink(val name: String, val indexed: Boolean)

@Composable
internal fun LibraryViewModel.indexedTrack(mediaId: String): MediaItem? {
    mediaItemList.observeValue()
    return index.tracks[mediaId]
}

@Composable
internal fun LibraryViewModel.trackArtistCredits(track: MediaItem): List<TrackGroupLink> {
    artistItemList.observeValue()
    return remember(index, track) {
        trackGroupLinks(index.artists, track.mediaMetadata.extras?.getStringArray("Artists"),
            track.mediaMetadata.artist?.toString())
    }
}

private fun trackGroupLinks(
    groups: Map<String?, MediaStoreUtils.Item>, tags: Array<String>?, fallback: String?
): List<TrackGroupLink> = tags.orEmpty().filter(String::isNotBlank)
    .ifEmpty { listOfNotNull(fallback?.takeIf(String::isNotBlank)) }
    .distinctBy { it.lowercase() }
    .map { name ->
        val indexed = groups[name.lowercase()]?.title
        TrackGroupLink(indexed ?: name, indexed != null)
    }

internal class TrackMenuState {
    data class Request(
        val item: MediaItem,
        val fromPlayer: Boolean,
        val offset: Offset?,
        val onSelect: (() -> Unit)?,
        val onRemoveFromPlaylist: (() -> Unit)? = null
    )

    private var anchor: Pair<String, Offset>? = null
    var request by mutableStateOf<Request?>(null)
        private set

    fun mark(mediaId: String, offset: Offset) {
        anchor = mediaId to offset
    }

    fun show(
        item: MediaItem,
        fromPlayer: Boolean,
        onSelect: (() -> Unit)? = null,
        onRemoveFromPlaylist: (() -> Unit)? = null
    ) {
        request = Request(item, fromPlayer, anchor?.takeIf { it.first == item.mediaId }?.second, onSelect, onRemoveFromPlaylist)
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
        if (open == null) kotlinx.coroutines.delay(MenuExitMillis)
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

    val album = current?.let(library.index::album)
    val albumName = album?.title?.takeIf { it.isNotBlank() }
        ?: metadata.albumTitle?.toString()?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.unknown_album)
    val artists = library.trackArtistCredits(current ?: item)
    val genres = remember(library.index, current, item) {
        trackGroupLinks(library.index.genres, metadata.extras?.getStringArray("Genres"), metadata.genre?.toString())
    }
    val anchor = request.offset?.let { Modifier.absoluteOffset { it.round() } }
        ?: Modifier.wrapContentSize()
    Box(anchor) {
        CicadaMenu(expanded = open != null, onDismissRequest = menu::dismiss) {
            MenuPreview((current ?: item).cover(), metadata.title?.toString().orEmpty(),
                metadata.artist?.toString() ?: albumName)

            // Song info (View Credits) sits at the top right under the preview, matching Apple Music #775 / #140 / #2011.
            MenuAction(
                text = { Text(stringResource(R.string.menu_song_info)) }, icon = R.drawable.ic_info,
                enabled = current != null,
                onClick = { select(R.id.details) },
                showDivider = false
            )

            if (current != null) {
                val seconds = remember(mediaId, open) { importedResume(activity, mediaId) }
                if (seconds > 0 && seconds * 1000L < (metadata.extras?.getLong("Duration") ?: Long.MAX_VALUE)) {
                    MenuGroupDivider()
                    MenuAction(
                        text = { Text(stringResource(R.string.sym_resume_at, seconds / 60, seconds % 60)) },
                        icon = R.drawable.ic_apple_play,
                        onClick = {
                            menu.dismiss()
                            val player = activity.playbackSession.value
                            if (player != null && player.currentMediaItem?.mediaId == mediaId) {
                                player.seekTo(seconds * 1000L)
                                player.play()
                            } else activity.playback.playFrom(listOf(current), 0, seconds * 1000L)
                        },
                        showDivider = false
                    )
                }
            }

            val showRemove = request.onRemoveFromPlaylist != null
            val showAdd = current != null
            val showSelect = !request.fromPlayer && request.onSelect != null
            if (showRemove || showAdd || showSelect) {
                MenuGroupDivider()
                if (showRemove) {
                    MenuAction(
                        text = { Text(stringResource(R.string.playlist_remove_track)) },
                        icon = R.drawable.ic_trash,
                        destructive = true,
                        onClick = {
                            menu.dismiss()
                            request.onRemoveFromPlaylist?.invoke()
                        },
                        showDivider = showAdd || showSelect
                    )
                }
                if (showAdd && current != null) {
                    AddToPlaylistAction(listOf(current), menu::dismiss, showDivider = showSelect)
                }
                if (showSelect) {
                    request.onSelect?.let { begin ->
                        MenuAction(
                            text = { Text(stringResource(R.string.select_songs)) },
                            icon = R.drawable.ic_check_mark,
                            onClick = { menu.dismiss(); begin() },
                            showDivider = false
                        )
                    }
                }
            }

            if (!request.fromPlayer) {
                MenuGroupDivider()
                MenuAction(
                    text = { Text(stringResource(R.string.play_next)) }, icon = R.drawable.ic_playlist_play,
                    onClick = {
                        menu.dismiss()
                        activity.playback.enqueueNext(listOf(item))
                    }
                )
                MenuAction(
                    text = { Text(stringResource(R.string.play_last)) }, icon = R.drawable.ic_playlist_play_last,
                    onClick = {
                        menu.dismiss()
                        activity.playback.enqueueLast(listOf(item))
                    },
                    showDivider = false
                )
            }

            MenuGroupDivider()
            MenuAction(
                text = { Text(stringResource(R.string.menu_album)) }, icon = R.drawable.ic_album,
                enabled = album != null,
                onClick = { select(R.id.album, album?.title) },
                showDivider = artists.isNotEmpty() || genres.isNotEmpty() || current != null
            )
            artists.forEachIndexed { index, artist ->
                MenuAction(
                    text = { Text(stringResource(R.string.go_to_name, artist.name)) },
                    icon = R.drawable.ic_library_link_icon_artists,
                    enabled = artist.indexed,
                    onClick = { select(R.id.artist, artist.name) },
                    showDivider = index < artists.lastIndex || genres.isNotEmpty() || current != null
                )
            }
            genres.forEachIndexed { index, genre ->
                MenuAction(
                    text = { Text(stringResource(R.string.go_to_genre, genre.name)) },
                    icon = R.drawable.ic_genres,
                    enabled = genre.indexed,
                    onClick = { select(R.id.genres, genre.name) },
                    showDivider = index < genres.lastIndex || current != null
                )
            }
            if (current != null) {
                MenuAction(
                    { Text(stringResource(R.string.radio_create)) },
                    {
                        menu.dismiss()
                        activity.playStation(listOf(current), related = true)
                    },
                    icon = R.drawable.ic_radio,
                    showDivider = false
                )
            }

            // Now Playing already shows a clickable star (F14).
            if (!request.fromPlayer) {
                val playlists = library.privatePlaylistList.observeValue()
                val id = mediaId.toLongOrNull()
                if (id != null && current != null) {
                    val saved = remember(playlists, id) { DatabaseUtils.isFavourite(id, library) }
                    MenuGroupDivider()
                    MenuAction(
                        {
                            Text(stringResource(if (saved) R.string.menu_undo_favorite
                                else R.string.menu_favorite))
                        },
                        {
                            menu.dismiss()
                            library.setFavorite(id, !saved, activity.applicationContext)
                        },
                        icon = if (saved) R.drawable.ic_star_slash else R.drawable.ic_star,
                        showDivider = false
                    )
                }
            }
        }
    }
}
