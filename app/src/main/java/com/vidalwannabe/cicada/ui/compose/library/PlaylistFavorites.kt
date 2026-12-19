package com.vidalwannabe.cicada.ui.compose.library

import android.content.SharedPreferences
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.core.content.edit
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.components.menus.CicadaMenu
import com.vidalwannabe.cicada.designsystem.components.menus.MenuAction
import com.vidalwannabe.cicada.designsystem.components.menus.MenuExpandHeader
import com.vidalwannabe.cicada.designsystem.components.menus.MenuGroupDivider
import com.vidalwannabe.cicada.designsystem.components.menus.MenuPreview
import com.vidalwannabe.cicada.designsystem.components.menus.MenuSortChoice
import com.vidalwannabe.cicada.logic.appPreferences
import com.vidalwannabe.cicada.logic.getStringSetStrict
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.AddToPlaylistAction
import com.vidalwannabe.cicada.ui.compose.cover
import com.vidalwannabe.cicada.ui.compose.observeValue
import com.vidalwannabe.cicada.ui.compose.preferenceValue
import com.vidalwannabe.cicada.ui.isLocal

private const val FAVORITE_PLAYLISTS = "favorite_playlists"
private const val HIDE_SMART_FAVORITES = "hide_smart_favorites"

internal val Store.Playlist?.isSmartFavorites: Boolean
    get() = this == null || id == FAVORITES_PLAYLIST_ID

private fun SharedPreferences.readFavoritePlaylists(): Set<String> =
    getStringSetStrict(FAVORITE_PLAYLISTS, null).orEmpty().toSet()

internal val LocalPlaylistFavorites = compositionLocalOf { emptySet<String>() }

@Composable
internal fun LibraryActions.favoritePlaylistKeys(): Set<String> {
    val preferences = remember(activity) { activity.appPreferences() }
    return preferenceValue(preferences, FAVORITE_PLAYLISTS) { preferences.readFavoritePlaylists() }.value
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
    val keys = LocalPlaylistFavorites.current
    return remember(playlists, keys) {
        playlists.orEmpty().filter { !it.isSmartFavorites && it.id.toString() in keys }
    }
}

@Composable
internal fun isPlaylistFavorite(playlist: Store.Playlist?): Boolean {
    val keys = LocalPlaylistFavorites.current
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
internal fun LibraryActions.PlaylistMenu(
    playlist: Store.Playlist,
    expanded: Boolean,
    inDetailPage: Boolean = false,
    tracksOverride: List<MediaItem> = playlist.songList,
    sortOrder: PlaylistSortOrder? = null,
    sortAscending: Boolean = true,
    onSortChange: ((PlaylistSortOrder, Boolean) -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var sortExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(expanded) {
        if (!expanded) sortExpanded = false
    }
    CicadaMenu(expanded = expanded, onDismissRequest = onDismiss) {
        val hasTracks = tracksOverride.isNotEmpty()
        val canEdit = playlist.isLocal && onEdit != null
        val canSort = inDetailPage && sortOrder != null && onSortChange != null
        val canDelete = playlist.isLocal && onDelete != null
        // On open external/automatic playlists the + header button already copies tracks to a local playlist.
        val showAddToPlaylist = playlist.isLocal || !inDetailPage

        if (!inDetailPage) {
            val art = playlistArtwork(playlist) ?: playlist.songList.firstOrNull()?.cover()
                .takeUnless { playlist.isSmartFavorites }
            MenuPreview(
                art,
                playlist.label(),
                pluralStringResource(R.plurals.songs, playlist.songList.size, playlist.songList.size)
            )
        }

        if (canEdit || canSort) {
            if (canEdit) {
                MenuAction(
                    text = { Text(stringResource(R.string.playlist_edit)) },
                    icon = R.drawable.ic_edit,
                    onClick = { onDismiss(); onEdit?.invoke() },
                    showDivider = canSort
                )
            }
            if (canSort && sortOrder != null && onSortChange != null) {
                MenuExpandHeader(
                    label = stringResource(R.string.sort_by),
                    expanded = sortExpanded,
                    icon = R.drawable.ic_apple_sort,
                    onClick = { sortExpanded = !sortExpanded },
                    showDivider = sortExpanded
                )
                if (sortExpanded) {
                    val entries = PlaylistSortOrder.entries
                    entries.forEachIndexed { index, option ->
                        val active = option == sortOrder
                        MenuSortChoice(
                            label = stringResource(option.labelRes),
                            selected = active,
                            ascending = if (active) sortAscending else option.defaultAscending,
                            showDivider = index < entries.lastIndex,
                            onClick = {
                                val nextAscending = if (active) !sortAscending else option.defaultAscending
                                onSortChange(option, nextAscending)
                                sortExpanded = false
                                onDismiss()
                            }
                        )
                    }
                }
            }
            MenuGroupDivider()
        }

        if (canDelete || showAddToPlaylist) {
            if (canDelete) {
                MenuAction(
                    text = { Text(stringResource(R.string.playlist_delete)) },
                    icon = R.drawable.ic_trash,
                    destructive = true,
                    onClick = { onDismiss(); onDelete?.invoke() },
                    showDivider = showAddToPlaylist
                )
            }
            if (showAddToPlaylist) {
                AddToPlaylistAction(tracksOverride, onDismiss, showDivider = false)
            }
            MenuGroupDivider()
        }

        if (!inDetailPage) {
            MenuAction(
                text = { Text(stringResource(R.string.player_play)) },
                icon = R.drawable.ic_apple_play,
                enabled = hasTracks,
                onClick = { onDismiss(); playback.playAll(tracksOverride, shuffle = false) }
            )
            MenuAction(
                text = { Text(stringResource(R.string.shuffle)) },
                icon = R.drawable.ic_shuffle,
                enabled = hasTracks,
                onClick = { onDismiss(); playback.playAll(tracksOverride, shuffle = true) }
            )
        }
        MenuAction(
            text = { Text(stringResource(R.string.play_next)) },
            icon = R.drawable.ic_playlist_play,
            enabled = hasTracks,
            onClick = {
                onDismiss()
                playback.enqueueNext(tracksOverride)
            }
        )
        MenuAction(
            text = { Text(stringResource(R.string.play_last)) },
            icon = R.drawable.ic_playlist_play_last,
            enabled = hasTracks,
            onClick = {
                onDismiss()
                playback.enqueueLast(tracksOverride)
            },
            showDivider = false
        )
        MenuGroupDivider()

        // The star next to the playlist title is indicative only, so keep Favorite in the menu.
        val favorite = isPlaylistFavorite(playlist)
        val label = if (favorite) R.string.menu_undo_favorite else R.string.menu_favorite
        MenuAction(
            text = { Text(stringResource(label)) },
            icon = if (favorite) R.drawable.ic_star_slash else R.drawable.ic_star,
            onClick = {
                onDismiss()
                setPlaylistFavorite(playlist, !favorite)
            },
            showDivider = false
        )
        if (inDetailPage) {
            MenuGroupDivider()
            MenuAction(
                text = { Text(stringResource(R.string.home_menu_settings)) },
                icon = R.drawable.ic_settings,
                onClick = {
                    onDismiss()
                    openSettings()
                },
                showDivider = false
            )
        }
    }
}
