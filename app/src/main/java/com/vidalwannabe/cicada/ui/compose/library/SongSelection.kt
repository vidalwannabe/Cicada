package com.vidalwannabe.cicada.ui.compose.library

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vidalwannabe.cicada.ui.compose.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.components.rows.SelectionStyle
import com.vidalwannabe.cicada.designsystem.components.rows.DividerLine

internal val LocalSongSelection = staticCompositionLocalOf<SongSelection> { error("Missing selection host") }

internal class SongSelection {
    private var source by mutableStateOf<List<MediaItem>?>(null)
    private var ids by mutableStateOf(emptySet<String>())
    private var all = emptySet<String>()
    val active get() = source != null
    val count get() = ids.size
    val complete get() = ids.size == all.size
    fun marked(track: MediaItem) = track.mediaId in ids

    fun start(tracks: List<MediaItem>, track: MediaItem) {
        source = tracks
        all = tracks.mapTo(linkedSetOf()) { it.mediaId }
        ids = setOf(track.mediaId)
    }

    fun toggle(track: MediaItem) {
        ids = if (marked(track)) ids - track.mediaId else ids + track.mediaId
    }

    fun selectAll() { ids = if (complete) emptySet() else all }
    fun items() = source.orEmpty().filter(::marked).distinctBy { it.mediaId }

    fun close() {
        source = null
        all = emptySet()
        ids = emptySet()
    }
}

@Composable
internal fun LibraryActions.SelectionHost(enabled: Boolean, content: @Composable () -> Unit) {
    val selection = remember { SongSelection() }
    val focus = LocalFocusManager.current
    LaunchedEffect(selection.active) { if (selection.active) focus.clearFocus() }
    val inset = LocalPlayerInset.current
    val state by playback.state.collectAsStateWithLifecycle()
    val favorites = library.privatePlaylistList.observeValue()
    val ids = remember(favorites) {
        favorites?.find { it.playlist.name == "favourite" }?.mediaItems.orEmpty()
            .mapTo(mutableSetOf()) { it.mediaItemId.toString() }
    }
    Box(Modifier.fillMaxSize()) {
        CompositionLocalProvider(
            LocalSongSelection provides selection,
            LocalFavorites provides ids,
            LocalAlbumFavorites provides albumFavoriteKeys(),
            LocalPlaylistFavorites provides favoritePlaylistKeys(),
            LocalCurrentTrack provides state?.item?.mediaId,
            LocalPlayerInset provides (inset + if (selection.active) SelectionStyle.toolbarHeight else 0.dp)
        ) { content() }
        BackHandler(enabled && selection.active) { selection.close() }
        AnimatedVisibility(
            selection.active,
            Modifier.align(Alignment.BottomCenter),
            enter = SelectionStyle.enter,
            exit = SelectionStyle.exit
        ) {
            Surface(color = CicadaColors.bottomBar) {
                Column(Modifier.padding(bottom = inset)) {
                    DividerLine()
                    SelectionActions(selection)
                }
            }
        }
    }
}

@Composable
internal fun SelectionHeader(selection: SongSelection) {
    Row(Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 64.dp)
        .padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        TextButton(selection::selectAll) {
            Text(stringResource(if (selection.complete) R.string.clear_song_selection else R.string.select_all_songs),
                fontSize = 16.sp)
        }
        Text(if (selection.count == 1) stringResource(R.string.one_song_selected)
            else stringResource(R.string.selected_count, selection.count),
            Modifier.weight(1f), fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        TextButton(selection::close) {
            Text(stringResource(R.string.cancel_song_selection), fontSize = 16.sp)
        }
    }
}

@Composable
private fun LibraryActions.SelectionActions(selection: SongSelection) {
    val enabled = selection.count > 0
    val app = activity.applicationContext
    fun act(action: (List<MediaItem>) -> Unit) {
        val songs = selection.items()
        if (songs.isNotEmpty()) action(songs)
        selection.close()
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp).heightIn(min = SelectionStyle.toolbarHeight - .5.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
        TextButton(onClick = {
            act { songs ->
                val ids = songs.mapNotNullTo(linkedSetOf()) { it.mediaId.toLongOrNull() }
                if (ids.size == songs.size) {
                    library.addFavorites(ids, app) { ok ->
                        Toast.makeText(app, if (ok) R.string.favorites_saved else R.string.favorites_failed,
                            Toast.LENGTH_SHORT).show()
                    }
                } else Toast.makeText(app, R.string.favorites_failed, Toast.LENGTH_SHORT).show()
            }
        }, modifier = Modifier.weight(1f, fill = false), enabled = enabled) {
            Icon(painterResource(R.drawable.ic_star), null, Modifier.size(21.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.favorite_selection), maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 16.sp)
        }
        val colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary)
        val editor = LocalPlaylistEditor.current
        IconButton({ act { editor.choose(it) } }, enabled = enabled, colors = colors) {
            Icon(painterResource(R.drawable.ic_music_plus), stringResource(R.string.playlist_add_to), Modifier.size(22.dp))
        }
        IconButton({ act { playback.playAll(it, false) } }, enabled = enabled, colors = colors) {
            Icon(painterResource(R.drawable.ic_apple_play), stringResource(R.string.player_play), Modifier.size(19.dp))
        }
        IconButton({ act { playback.playAll(it, true) } }, enabled = enabled, colors = colors) {
            Icon(painterResource(R.drawable.ic_shuffle), stringResource(R.string.shuffle), Modifier.size(23.dp))
        }
        IconButton({ act {
            playback.enqueueNext(it)
            Toast.makeText(app, R.string.selection_queued, Toast.LENGTH_SHORT).show()
        } }, enabled = enabled, colors = colors) {
            Icon(painterResource(R.drawable.ic_playlist_play), stringResource(R.string.play_next), Modifier.size(25.dp))
        }
    }
}
