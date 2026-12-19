package com.vidalwannabe.cicada.ui.compose

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicSwitch
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicTextButton
import com.vidalwannabe.cicada.designsystem.components.preferences.PreferenceRow
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.ui.MainActivity
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.core.recommendation.*
import com.vidalwannabe.cicada.logic.appPreferences
import com.vidalwannabe.cicada.logic.utils.PlayCounts
import com.vidalwannabe.cicada.ui.LibraryViewModel
import com.vidalwannabe.cicada.ui.compose.library.FAVORITE_ALBUMS
import com.vidalwannabe.cicada.ui.compose.library.STARRED_ARTISTS
import com.vidalwannabe.cicada.ui.compose.library.favoriteKey
import kotlinx.coroutines.*

private const val IMPORT_PREFS = "symfonium_data"
internal fun importedResume(context: Context, id: String) =
    context.getSharedPreferences(IMPORT_PREFS, Context.MODE_PRIVATE).getInt("resume:$id", 0)

internal class SymfoniumImport : ViewModel() {
    var backup by mutableStateOf<SymfoniumBackup?>(null)
        private set
    var parts by mutableStateOf(ImportPart.entries.toSet() - ImportPart.RESUME)
    var message by mutableIntStateOf(0)
        private set
    var busy by mutableStateOf(false)
        private set
    private var source: Any? = null

    fun preview(app: Context, library: LibraryViewModel, uri: Uri) {
        if (busy) return
        backup = null
        val tracks = library.mediaItemList.value
        val albums = library.albumItemList.value
        val artists = library.artistItemList.value
        if (tracks.isNullOrEmpty() || albums == null || artists == null) {
            message = R.string.sym_load_library
            return
        }
        source = tracks
        runImport(R.string.sym_invalid) {
            backup = withContext(Dispatchers.IO) {
                val providers = readSymfonium(checkNotNull(app.contentResolver.openInputStream(uri)))
                matchSymfonium(providers,
                    tracks.mapNotNull { item -> item.localConfiguration?.uri?.path?.let { it to item.mediaId } },
                    albums.mapNotNull { album -> album.title?.let { it to album.favoriteKey() } },
                    artists.mapNotNull { it.title })
            }
        }
    }

    fun applySelection(app: Context, library: LibraryViewModel) {
        val data = backup ?: return
        if (busy) return
        val selected = parts
        if (source !== library.mediaItemList.value ||
            (ImportPart.SONGS in selected && library.privatePlaylistList.value == null)) {
            message = R.string.sym_load_library
            return
        }
        runImport(R.string.sym_write_error) {
            if (ImportPart.SONGS in selected && data.songs.isNotEmpty()) {
                check(library.mergeFavorites(data.songs.keys, app))
            }
            val prefs = app.appPreferences()
            val editor = prefs.edit()
            if (ImportPart.ALBUMS in selected) editor.putStringSet(FAVORITE_ALBUMS,
                prefs.getStringSet(FAVORITE_ALBUMS, null).orEmpty() + data.albums.keys)
            if (ImportPart.ARTISTS in selected) editor.putStringSet(STARRED_ARTISTS,
                prefs.getStringSet(STARRED_ARTISTS, null).orEmpty() + data.artists.keys)
            editor.apply()
            val events = data.events(selected)
            ListeningHistory.get(app).importEvents(events)
            val counted = events.filter { it.qualified }.groupingBy { it.track }.eachCount()
            val skipped = events.filter { it.skipped }.groupingBy { it.track }.eachCount()
            withContext(Dispatchers.IO) {
                val extra = app.getSharedPreferences(IMPORT_PREFS, Context.MODE_PRIVATE).edit()
                if (ImportPart.SONGS in selected) data.songs.forEach { (id, date) -> extra.putString("song:$id", date) }
                if (ImportPart.ALBUMS in selected) data.albums.forEach { (id, date) -> extra.putString("album:$id", date) }
                if (ImportPart.ARTISTS in selected) data.artists.forEach { (id, date) -> extra.putString("artist:$id", date) }
                for ((id, track) in data.tracks) {
                    if (ImportPart.RESUME in selected && track.resumeSeconds > 0)
                        extra.putInt("resume:$id", track.resumeSeconds)
                    if (ImportPart.SKIPS in selected && track.lastSkipped > 0)
                        extra.putLong("lastSkip:$id", track.lastSkipped)
                }
                check(extra.commit())
            }
            // PlayCounts also updates preferences on the main thread. Merge in one edit.
            val counts = PlayCounts.preferences(app)
            val edit = counts.edit()
            for ((id, track) in data.tracks) {
                if (ImportPart.PLAYS in selected) {
                    val key = "symfonium:plays:$id"
                    val old = counts.getLong(key, 0)
                    val total = maxOf(track.plays, counted[id] ?: 0)
                    if (total > old) {
                        edit.putInt(id, mergedPlays(counts.getInt(id, 0), old, total))
                        edit.putLong(key, total.toLong())
                    }
                    val last = PlayCounts.lastPlayedKey(id)
                    if (track.lastPlayed > counts.getLong(last, 0)) edit.putLong(last, track.lastPlayed)
                }
                if (ImportPart.SKIPS in selected && (track.skips > 0 || id in skipped)) {
                    val key = "symfonium:logged_skips:$id"
                    val old = counts.getLong(key, 0)
                    val logged = maxOf(old, skipped[id]?.toLong() ?: 0)
                    val total = maxOf(old + counts.getLong(UNLOGGED_SKIPS + id, 0), track.skips.toLong(), logged)
                    edit.putLong(key, logged).putLong(UNLOGGED_SKIPS + id, total - logged)
                }
            }
            edit.apply()
            backup = null
            source = null
            message = R.string.sym_done
        }
    }

    private fun runImport(error: Int, block: suspend () -> Unit) {
        busy = true
        message = 0
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (_: ProtectedBackup) {
                message = R.string.sym_protected
            } catch (_: Exception) {
                message = error
            } finally {
                busy = false
            }
        }
    }
}

@Composable
internal fun SymfoniumSettings(activity: MainActivity) {
    val model = remember(activity) { ViewModelProvider(activity)[SymfoniumImport::class.java] }
    val app = activity.applicationContext
    val library = activity.libraryViewModel
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) model.preview(app, library, uri)
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.sym_hint), Modifier.padding(horizontal = 28.dp),
            style = musicTypography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (model.busy) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(24.dp))
            return@Column
        }
        PreferenceRow(stringResource(R.string.sym_pick), summary = ".symfbkpz",
            onClick = { picker.launch(arrayOf("*/*")) })
        if (model.message != 0) Text(stringResource(model.message), Modifier.padding(horizontal = 28.dp),
            style = musicTypography.bodyMedium)
        val data = model.backup ?: return@Column
        val selected = model.parts
        val history = remember(data, selected) { data.events(selected + ImportPart.HISTORY).size }
        val labels = mapOf(
            ImportPart.SONGS to R.string.sym_songs, ImportPart.ALBUMS to R.string.sym_albums,
            ImportPart.ARTISTS to R.string.sym_artists, ImportPart.PLAYS to R.string.sym_plays,
            ImportPart.SKIPS to R.string.sym_skips, ImportPart.HISTORY to R.string.sym_history,
            ImportPart.RESUME to R.string.sym_resume
        )
        for ((part, title) in labels) {
            if (part == ImportPart.HISTORY && ImportPart.PLAYS !in selected && ImportPart.SKIPS !in selected) continue
            val count = if (part == ImportPart.HISTORY) history.toLong() else data.size(part)
            val missing = data.missing[part] ?: 0
            val checked = part in selected && count > 0
            PreferenceRow(stringResource(title),
                modifier = Modifier.toggleable(checked, enabled = count > 0, role = Role.Switch) {
                    model.parts = if (it) selected + part else selected - part
                },
                summary = if (missing == 0) count.toString() else stringResource(R.string.sym_missing, count, missing)
            ) { MusicSwitch(checked) }
        }
        Text(stringResource(R.string.sym_merge), Modifier.padding(horizontal = 28.dp),
            style = musicTypography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (selected.any { if (it == ImportPart.HISTORY) history > 0 else data.size(it) > 0 }) {
            MusicTextButton(R.string.sym_apply, Modifier.fillMaxWidth(), bold = true) {
                model.applySelection(app, library)
            }
        }
    }
}
