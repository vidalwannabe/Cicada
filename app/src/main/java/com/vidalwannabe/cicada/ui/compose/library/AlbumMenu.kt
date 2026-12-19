package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.ui.compose.*
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.designsystem.components.menus.CicadaMenu
import com.vidalwannabe.cicada.designsystem.components.menus.MenuPreview
import com.vidalwannabe.cicada.designsystem.components.menus.MenuAction
import com.vidalwannabe.cicada.designsystem.components.menus.MenuGroupDivider

internal fun Store.Album.creditedArtists(): List<String> {
    fun String.isArtistName() = isNotBlank() && !equals("<unknown>", ignoreCase = true)

    val taggedArtists = songList.flatMap {
        it.mediaMetadata.extras?.getStringArray("AlbumArtists").orEmpty().toList()
    }.filter { it.isArtistName() }.distinctBy { it.lowercase() }
    if (taggedArtists.isNotEmpty()) return taggedArtists

    val albumArtist = artist?.takeIf { it.isArtistName() }
        ?: songList.firstNotNullOfOrNull {
            it.mediaMetadata.albumArtist?.toString()?.takeIf { name -> name.isArtistName() }
        }
    return listOfNotNull(albumArtist)
}

@Composable
internal fun LibraryActions.AlbumMenu(
    album: Store.Album,
    expanded: Boolean,
    inDetailPage: Boolean = false,
    onDismiss: () -> Unit
) {
    CicadaMenu(expanded = expanded, onDismissRequest = onDismiss) {
        val orderedTracks = remember(album) { orderAlbumTracks(album.songList) }
        val hasTracks = orderedTracks.isNotEmpty()
        val artists = remember(album) { album.creditedArtists() }
        if (!inDetailPage) {
            MenuPreview(album.coverModel(), album.label(), album.artist)
            MenuAction(
                text = { Text(stringResource(R.string.player_play)) }, icon = R.drawable.ic_apple_play,
                enabled = hasTracks,
                onClick = {
                    onDismiss()
                    playback.playAll(orderedTracks, shuffle = false)
                }
            )
            MenuAction(
                text = { Text(stringResource(R.string.shuffle)) }, icon = R.drawable.ic_shuffle,
                enabled = hasTracks,
                onClick = {
                    onDismiss()
                    playback.playAll(orderedTracks, shuffle = true)
                },
                showDivider = false
            )
            MenuGroupDivider()
        }
        AddToPlaylistAction(orderedTracks, onDismiss, showDivider = false)
        MenuGroupDivider()
        MenuAction(
            text = { Text(stringResource(R.string.play_next)) }, icon = R.drawable.ic_playlist_play,
            enabled = hasTracks,
            onClick = {
                onDismiss()
                playback.enqueueNext(orderedTracks)
            }
        )
        MenuAction(
            text = { Text(stringResource(R.string.play_last)) }, icon = R.drawable.ic_playlist_play_last,
            enabled = hasTracks,
            onClick = {
                onDismiss()
                playback.enqueueLast(orderedTracks)
            },
            showDivider = false
        )
        MenuGroupDivider()
        MenuAction(
            { Text(stringResource(R.string.radio_create)) },
            {
                onDismiss()
                activity.playStation(orderedTracks, related = true)
            },
            hasTracks,
            R.drawable.ic_radio,
            showDivider = artists.isNotEmpty()
        )
        artists.forEachIndexed { index, name ->
            MenuAction(
                text = { Text(stringResource(R.string.go_to_name, name)) }, icon = R.drawable.ic_groups,
                onClick = {
                    onDismiss()
                    openArtist(name)
                },
                showDivider = index < artists.lastIndex
            )
        }
        if (!inDetailPage) {
            val saved = album.favoriteKey() in LocalAlbumFavorites.current
            MenuGroupDivider()
            MenuAction(
                { Text(stringResource(if (saved) R.string.menu_undo_favorite else R.string.menu_favorite)) },
                { onDismiss(); setAlbumFavorite(album, !saved) },
                icon = if (saved) R.drawable.ic_star_slash else R.drawable.ic_star,
                showDivider = false
            )
        }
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
