package com.vidalwannabe.cicada.ui.compose.library

import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.vidalwannabe.cicada.logic.appPreferences
import com.vidalwannabe.cicada.logic.getStringSetStrict
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.observeValue
import org.json.JSONArray

internal const val FAVORITE_ALBUMS = "favorite_albums"

internal fun Store.Album.favoriteKey(): String {
    id?.let { return "album:$it" }
    // An album can lack a MediaStore ID. Keep its key independent of the visible track list.
    return "metadata:" + JSONArray().put(title).put(artist).put(albumYear).toString()
}

private fun SharedPreferences.readFavoriteAlbums(): Set<String> =
    getStringSetStrict(FAVORITE_ALBUMS, null).orEmpty().toSet()

@Composable
internal fun LibraryData.albumFavoriteKeys(): Set<String> {
    val preferences = remember(activity) { activity.appPreferences() }
    var keys by remember(preferences) { mutableStateOf(preferences.readFavoriteAlbums()) }
    DisposableEffect(preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == FAVORITE_ALBUMS || key == null) keys = preferences.readFavoriteAlbums()
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        keys = preferences.readFavoriteAlbums()
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return keys
}

@Composable
internal fun LibraryData.favoriteAlbums(): List<Store.Album> {
    val albums = library.albumItemList.observeValue()
    val keys = albumFavoriteKeys()
    return remember(albums, keys) { albums.orEmpty().filter { it.favoriteKey() in keys } }
}

@Composable
internal fun LibraryActions.isAlbumFavorite(album: Store.Album): Boolean =
    album.favoriteKey() in albumFavoriteKeys()

internal fun LibraryActions.setAlbumFavorite(album: Store.Album, favorite: Boolean) {
    val preferences = activity.appPreferences()
    val key = album.favoriteKey()
    val keys = preferences.readFavoriteAlbums()
    val updated = if (favorite) keys + key else keys - key
    if (updated != keys) preferences.edit { putStringSet(FAVORITE_ALBUMS, updated) }
}
