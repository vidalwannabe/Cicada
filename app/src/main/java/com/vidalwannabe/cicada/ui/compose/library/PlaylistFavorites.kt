package com.vidalwannabe.cicada.ui.compose.library

import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.ui.compose.CicadaMenu
import com.vidalwannabe.cicada.ui.compose.MenuAction
import com.vidalwannabe.cicada.logic.appPreferences
import com.vidalwannabe.cicada.logic.getStringSetStrict
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.observeValue

private const val FAVORITE_PLAYLISTS = "favorite_playlists"
private const val HIDE_SMART_FAVORITES = "hide_smart_favorites"

internal val Store.Playlist?.isSmartFavorites: Boolean
    get() = this == null || id == FAVORITES_PLAYLIST_ID

private fun SharedPreferences.readFavoritePlaylists(): Set<String> =
    getStringSetStrict(FAVORITE_PLAYLISTS, null).orEmpty().toSet()

@Composable
private fun LibraryActions.favoritePlaylistKeys(): Set<String> {
    val preferences = remember(activity) { activity.appPreferences() }
    var keys by remember(preferences) { mutableStateOf(preferences.readFavoritePlaylists()) }
    DisposableEffect(preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == FAVORITE_PLAYLISTS || key == null) keys = preferences.readFavoritePlaylists()
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        keys = preferences.readFavoritePlaylists()
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return keys
}

@Composable
internal fun LibraryActions.smartFavorites(): Store.Playlist {
    val tracks = favoriteTracks()
    val title = stringResource(R.string.home_favorites_playlist)
    return remember(title, tracks) { Store.Playlist(FAVORITES_PLAYLIST_ID, title, tracks.toMutableList()) }
}

@Composable
internal fun LibraryActions.favoritePlaylists(): List<Store.Playlist> {
    val playlists = library.playlistList.observeValue()
    val keys = favoritePlaylistKeys()
    return remember(playlists, keys) {
        playlists.orEmpty().filter { !it.isSmartFavorites && it.id.toString() in keys }
    }
}

@Composable
internal fun LibraryActions.isPlaylistFavorite(playlist: Store.Playlist?): Boolean {
    val keys = favoritePlaylistKeys()
    return if (playlist.isSmartFavorites) HIDE_SMART_FAVORITES !in keys else playlist?.id.toString() in keys
}

internal fun LibraryActions.setPlaylistFavorite(playlist: Store.Playlist?, favorite: Boolean) {
    val preferences = activity.appPreferences()
    val keys = preferences.readFavoritePlaylists()
    // The smart Favorites playlist starts pinned and only stores an opt-out.
    val key = if (playlist.isSmartFavorites) HIDE_SMART_FAVORITES else playlist?.id.toString()
    val shouldStore = if (playlist.isSmartFavorites) !favorite else favorite
    val updated = if (shouldStore) keys + key else keys - key
    if (updated != keys) preferences.edit { putStringSet(FAVORITE_PLAYLISTS, updated) }
}

@Composable
internal fun LibraryActions.PlaylistMenu(playlist: Store.Playlist, expanded: Boolean, onDismiss: () -> Unit) {
    CicadaMenu(expanded = expanded, onDismissRequest = onDismiss) {
        MenuAction(text = { Text(stringResource(R.string.play_next)) }, icon = R.drawable.ic_playlist_play, enabled = playlist.songList.isNotEmpty(), onClick = {
            onDismiss()
            playback.enqueueNext(playlist.songList)
        })
        val favorite = isPlaylistFavorite(playlist)
        val label = if (favorite) R.string.playlist_remove_favorite else R.string.playlist_add_favorite
        MenuAction(text = { Text(stringResource(label)) }, icon = if (favorite) R.drawable.ic_star_filled else R.drawable.ic_star, onClick = {
            onDismiss()
            setPlaylistFavorite(playlist, !favorite)
        }, showDivider = false)
    }
}
