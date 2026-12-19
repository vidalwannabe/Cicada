package com.vidalwannabe.cicada.ui.compose

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.MainActivity
import com.vidalwannabe.cicada.ui.compose.library.label
import com.vidalwannabe.cicada.ui.compose.library.orderAlbumTracks
import com.vidalwannabe.cicada.ui.isLocal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.inputs.MusicField
import com.vidalwannabe.cicada.designsystem.components.inputs.SegmentedPicker
import com.vidalwannabe.cicada.designsystem.components.menus.MenuAction
import com.vidalwannabe.cicada.designsystem.components.rows.DividerLine
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicTextButton
import com.vidalwannabe.cicada.designsystem.components.sheets.SheetVariant
import com.vidalwannabe.cicada.designsystem.components.sheets.CicadaSheet
import com.vidalwannabe.cicada.designsystem.components.artwork.Artwork

internal class PlaylistEditor {
    class Request(val source: List<MediaItem>?, val target: Store.Playlist?, val editing: Boolean = false)
    var request by mutableStateOf<Request?>(null)
    fun create() { request = Request(null, null) }
    fun choose(tracks: List<MediaItem>) { request = Request(tracks, null) }
    fun addTo(playlist: Store.Playlist) { request = Request(null, playlist) }
    fun edit(playlist: Store.Playlist) { request = Request(null, playlist, editing = true) }
}

internal val LocalPlaylistEditor = staticCompositionLocalOf<PlaylistEditor> { error("Missing editor") }

@Composable
internal fun AddToPlaylistAction(tracks: List<MediaItem>, dismiss: () -> Unit, showDivider: Boolean = true) {
    val editor = LocalPlaylistEditor.current
    MenuAction({ Text(stringResource(R.string.playlist_add_to)) }, {
        dismiss()
        editor.choose(tracks)
    }, enabled = tracks.isNotEmpty(), icon = R.drawable.ic_music_plus, showDivider = showDivider)
}

@Composable
internal fun PlaylistSheet(activity: MainActivity, editor: PlaylistEditor) {
    val request = editor.request ?: return
    val library = activity.libraryViewModel
    val lists = library.playlistList.observeValue().orEmpty()
    val tracks = library.mediaItemList.observeValue().orEmpty()
    val target = request.target
    val isEditing = request.editing && target != null
    val scope = rememberCoroutineScope()
    var choosing by remember(request) { mutableStateOf(request.source != null) }
    var name by rememberSaveable(request) { mutableStateOf(target?.title.orEmpty()) }
    var busy by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }
    fun dismiss() {
        if (!busy) closing = true
    }
    var failed by remember { mutableStateOf(false) }
    val initialIds = remember(target, isEditing) {
        if (isEditing) target?.songList.orEmpty().map { it.mediaId } else emptyList()
    }
    var selected by remember(request) {
        mutableStateOf(if (isEditing) initialIds.toSet() else emptySet())
    }
    val existing = remember(target, isEditing) {
        if (isEditing) emptySet() else target?.songList.orEmpty().mapTo(hashSetOf()) { it.mediaId }
    }
    val duplicate = if (isEditing && target != null) {
        lists.any { it.id != target.id && it.title.equals(name.trim(), true) }
    } else {
        target == null && lists.any { it.title.equals(name.trim(), true) }
    }
    val hasEditChanges = isEditing && target != null &&
        (name.trim() != target.title.orEmpty() || selected != initialIds.toSet())
    fun save(list: Store.Playlist?) {
        if (busy || closing) return
        busy = true
        val ids = when {
            isEditing -> {
                val kept = initialIds.filter { it in selected }
                val added = selected.filter { it !in initialIds }
                kept + added
            }
            request.source != null -> request.source.map { it.mediaId }
            else -> selected.toList()
        }
        scope.launch {
            try {
                val result = if (isEditing && target != null) {
                    library.playlists.update(activity.applicationContext, target.id, name.trim(), ids)
                } else {
                    library.playlists.save(activity.applicationContext, list?.id,
                        list?.title ?: name.trim(), ids)
                }
                Toast.makeText(activity, activity.getString(R.string.playlist_saved, result.title), Toast.LENGTH_SHORT).show()
                busy = false
                dismiss()
            } catch (_: android.database.SQLException) {
                failed = true
            } catch (_: IllegalArgumentException) {
                failed = true
            } finally {
                busy = false
            }
        }
    }
    CicadaSheet(
        variant = if (request.source == null) SheetVariant.Expanded else SheetVariant.Compact,
        onDismissRequest = { editor.request = null },
        busy = busy, closeRequested = closing
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            MusicTextButton(android.R.string.cancel, onClick = ::dismiss)
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(stringResource(when {
                    choosing -> R.string.playlist_add_to
                    isEditing -> R.string.playlist_edit
                    target != null -> R.string.playlist_add_music
                    else -> R.string.playlist_new
                }), style = musicTypography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (!choosing) TextButton({ save(target) }, enabled = !busy && name.isNotBlank() &&
                !duplicate && when {
                    isEditing -> hasEditChanges
                    target != null -> selected.isNotEmpty()
                    else -> true
                }) {
                Text(stringResource(R.string.library_done))
            }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (failed) Text(stringResource(R.string.playlist_save_error), color = MaterialTheme.colorScheme.error)
        if (choosing) {
            LazyColumn {
                item {
                    Row(Modifier.fillMaxWidth().musicTap { choosing = false }.heightIn(min = 60.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.ic_music_plus), null, Modifier.size(42.dp).padding(8.dp),
                            tint = MaterialTheme.colorScheme.primary)
                        Text(stringResource(R.string.playlist_new), Modifier.padding(start = 12.dp),
                            color = MaterialTheme.colorScheme.primary, style = musicTypography.bodyLarge)
                    }
                }
                items(lists.filter { it.isLocal }, key = { it.id }) { list ->
                    PickerRow(list.title.orEmpty(), null, list.songList.firstOrNull(), null) { save(list) }
                }
                navigationClearance()
            }
        } else {
            if (target == null || isEditing) {
                MusicField(name, { name = it }, stringResource(R.string.playlist_name), Modifier.padding(vertical = 8.dp))
                if (duplicate) Text(stringResource(R.string.playlist_name_taken), color = MaterialTheme.colorScheme.error)
            }
            if (request.source == null) {
                MusicPicker(activity, tracks, target, existing, selected) { selected = it }
            } else Spacer(Modifier.navigationBarsPadding().height(24.dp))
        }
    }
}

@Composable
private fun PickerRow(title: String, subtitle: String?, track: MediaItem?, checked: Boolean?,
                      enabled: Boolean = true, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().musicTap(enabled, onClick = onClick).heightIn(min = 58.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Artwork(track?.cover(), Modifier.size(42.dp).clip(RoundedCornerShape(6.dp)),
            fallback = if (checked == null) R.drawable.ic_default_cover_playlist else R.drawable.ic_default_cover)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(title, style = musicTypography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) Text(subtitle, style = musicTypography.bodySmall, maxLines = 1,
                color = MaterialTheme.colorScheme.onSurfaceVariant, overflow = TextOverflow.Ellipsis)
        }
        if (checked != null) Icon(painterResource(if (checked) R.drawable.ic_check_mark else R.drawable.ic_music_plus),
            stringResource(if (checked) R.string.playlist_already else R.string.playlist_add_music),
            Modifier.size(21.dp), tint = MaterialTheme.colorScheme.primary)
    }
    DividerLine(Modifier.padding(start = 54.dp))
}

@Composable
private fun MusicPicker(activity: MainActivity, tracks: List<MediaItem>, target: Store.Playlist?,
                        existing: Set<String>, selected: Set<String>, update: (Set<String>) -> Unit) {
    val library = activity.libraryViewModel
    var category by rememberSaveable { mutableIntStateOf(R.string.category_songs) }
    var query by rememberSaveable { mutableStateOf("") }
    val focus = LocalFocusManager.current
    MusicField(query, { query = it }, stringResource(R.string.search),
        Modifier.padding(top = 8.dp), search = true, onSubmit = { focus.clearFocus() })
    PickerFilters(category) { category = it }
    if (selected.isNotEmpty()) Text(stringResource(R.string.selected_count, selected.size),
        color = MaterialTheme.colorScheme.primary, style = musicTypography.bodySmall)
    if (category == R.string.category_songs) {
        val results by produceState(tracks, tracks, query) {
            val term = query.trim()
            value = if (term.isEmpty()) tracks else withContext(Dispatchers.Default) {
                tracks.filter { track ->
                    val meta = track.mediaMetadata
                    meta.title?.contains(term, true) == true || meta.artist?.contains(term, true) == true ||
                        meta.albumTitle?.contains(term, true) == true
                }
            }
        }
        LazyColumn {
            if (results.isEmpty()) item { Text(stringResource(R.string.search_no_match)) }
            items(results, key = { it.mediaId }) { track ->
                val id = track.mediaId
                val meta = track.mediaMetadata
                PickerRow(meta.title?.toString().orEmpty(), meta.artist?.toString(), track, id in existing || id in selected,
                    enabled = id !in existing) {
                    update(if (id in selected) selected - id else selected + id)
                }
            }
            navigationClearance()
        }
    } else {
        val groups: List<Store.Item> = when (category) {
            R.string.category_artists -> library.artistItemList.observeValue().orEmpty()
            R.string.category_albums -> library.albumItemList.observeValue().orEmpty()
            else -> library.playlistList.observeValue().orEmpty()
        }
        val results by produceState(emptyList<Store.Item>(), groups, query, category) {
            val term = query.trim()
            value = withContext(Dispatchers.Default) {
                groups.filter { group ->
                    (group !is Store.Playlist || group.id != target?.id) && group.songList.isNotEmpty() &&
                        (term.isEmpty() || group.title?.contains(term, true) == true ||
                            (group is Store.Album && group.artist?.contains(term, true) == true))
                }.sortedBy { it.title?.lowercase() }
            }
        }
        key(category) {
            LazyColumn {
                if (results.isEmpty()) item { Text(stringResource(R.string.search_no_match)) }
                items(results) { group ->
                    val ids = remember(group, existing) {
                        val songs = if (group is Store.Album) orderAlbumTracks(group.songList) else group.songList
                        songs.map { it.mediaId }.filterNot { it in existing }.toSet()
                    }
                    val all = selected.containsAll(ids)
                    val count = pluralStringResource(R.plurals.songs, group.songList.size, group.songList.size)
                    PickerRow(group.label(), listOfNotNull((group as? Store.Album)?.artist, count).joinToString(" · "),
                        group.songList.firstOrNull(), all, enabled = ids.isNotEmpty()) {
                        update(if (all) selected - ids else selected + ids)
                    }
                }
                navigationClearance()
            }
        }
    }
}

// Only the end of the scroll range clears the gesture handle.
private fun LazyListScope.navigationClearance() {
    item { Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)) }
}

@Composable
private fun PickerFilters(category: Int, select: (Int) -> Unit) {
    val options = listOf(R.string.category_songs, R.string.category_artists,
        R.string.category_albums, R.string.category_playlists)
    SegmentedPicker(options.map { stringResource(it) }, options.indexOf(category)) { select(options[it]) }
}
