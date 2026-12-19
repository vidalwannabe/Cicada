package com.vidalwannabe.cicada.ui.compose.library

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.appPreferences
import com.vidalwannabe.cicada.logic.getStringStrict
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.cover
import java.io.File
import java.io.IOException
import com.vidalwannabe.cicada.designsystem.components.menus.CicadaMenu
import com.vidalwannabe.cicada.designsystem.components.menus.MenuAction
import com.vidalwannabe.cicada.designsystem.components.artwork.Artwork

private const val COVER_DIRECTORY = "playlist-artwork"
private const val MAX_COVER_DIMENSION = 1280
private val artworkWrites = Mutex()

private fun artworkKey(playlist: Store.Playlist?) =
    if (playlist.isSmartFavorites) "playlist_artwork_smart_favorites" else "playlist_artwork_${playlist?.id}"

@Composable
internal fun LibraryActions.playlistArtwork(playlist: Store.Playlist?): Any? {
    val preferences = remember(activity) { activity.appPreferences() }
    val preferenceKey = artworkKey(playlist)
    var fileName by remember(preferences, preferenceKey) { mutableStateOf(preferences.getStringStrict(preferenceKey, null)) }
    DisposableEffect(preferences, preferenceKey) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, changed ->
            if (changed == preferenceKey || changed == null) fileName = preferences.getStringStrict(preferenceKey, null)
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        fileName = preferences.getStringStrict(preferenceKey, null)
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val coverFile = fileName?.takeIf { File(it).name == it } ?: return null
    return key(coverFile) {
        val file by produceState<File?>(null, activity) {
            value = withContext(Dispatchers.IO) {
                File(File(activity.filesDir, COVER_DIRECTORY), coverFile).takeIf { it.isFile }
            }
        }
        file
    }
}

@Composable
internal fun LibraryActions.PlaylistCover(playlist: Store.Playlist?, modifier: Modifier) {
    val art = playlistArtwork(playlist)
        ?: playlist?.takeUnless { it.isSmartFavorites }?.songList?.firstOrNull()?.cover()
    val key = artworkKey(playlist)
    val changePicture = stringResource(R.string.playlist_change_picture)
    var expanded by remember(key) { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            activity.lifecycleScope.launch {
                val saved = withContext(Dispatchers.IO) {
                    artworkWrites.withLock { savePlaylistArtwork(activity.applicationContext, key, uri) }
                }
                if (!saved) Toast.makeText(activity, R.string.playlist_picture_error, Toast.LENGTH_SHORT).show()
            }
        }
    }
    Box {
        val editableCover = modifier.pointerInput(key) {
            detectTapGestures(onLongPress = { expanded = true })
        }.semantics {
            onLongClick(changePicture) {
                expanded = true
                true
            }
        }
        val fallback = if (playlist.isSmartFavorites) R.drawable.ic_default_cover_favourite
            else R.drawable.ic_default_cover_playlist
        Artwork(art, editableCover, fallback = fallback)
        CicadaMenu(expanded, { expanded = false }) {
            MenuAction(text = { Text(changePicture) }, icon = R.drawable.ic_edit, onClick = {
                expanded = false
                try {
                    picker.launch(arrayOf("image/*"))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(activity, R.string.playlist_picture_picker_unavailable, Toast.LENGTH_SHORT).show()
                }
            }, showDivider = false)
        }
    }
}

private fun savePlaylistArtwork(context: Context, key: String, uri: Uri): Boolean {
    val directory = File(context.filesDir, COVER_DIRECTORY)
    val preferences = context.appPreferences()
    var newCover: File? = null
    var committed = false
    try {
        if (!directory.isDirectory && !directory.mkdirs()) return false
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val width = info.size.width
            val height = info.size.height
            val longestSide = maxOf(width, height)
            if (longestSide > MAX_COVER_DIMENSION) {
                val scale = MAX_COVER_DIMENSION.toDouble() / longestSide
                decoder.setTargetSize((width * scale).toInt().coerceAtLeast(1), (height * scale).toInt().coerceAtLeast(1))
            }
        }
        val cover = try {
            val file = File.createTempFile("cover-", ".png", directory)
            newCover = file
            if (!file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }) return false
            file
        } finally {
            bitmap.recycle()
        }
        val previous = preferences.getString(key, null)
        if (!preferences.edit().putString(key, cover.name).commit()) {
            preferences.edit { putString(key, previous) }
            return false
        }
        committed = true
        previous?.takeIf { File(it).name == it }?.let { File(directory, it).delete() }
        return true
    } catch (_: IOException) {
        return false
    } catch (_: SecurityException) {
        return false
    } catch (_: IllegalArgumentException) {
        return false
    } finally {
        if (!committed) newCover?.delete()
    }
}
