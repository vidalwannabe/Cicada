package org.akanework.gramophone.ui.compose.library

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.akanework.gramophone.R
import org.akanework.gramophone.ui.compose.CicadaMenu
import org.akanework.gramophone.ui.compose.MenuAction
import org.akanework.gramophone.logic.utils.MediaStoreUtils as Store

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
internal fun LibraryActions.AlbumMenu(album: Store.Album, expanded: Boolean, onDismiss: () -> Unit) {
    CicadaMenu(expanded = expanded, onDismissRequest = onDismiss) {
        val hasTracks = album.songList.isNotEmpty()
        MenuAction(
            text = { Text(stringResource(R.string.player_play)) }, icon = R.drawable.ic_apple_play,
            enabled = hasTracks,
            onClick = {
                onDismiss()
                playback.playAll(orderAlbumTracks(album.songList), shuffle = false)
            }
        )
        MenuAction(
            text = { Text(stringResource(R.string.play_next)) }, icon = R.drawable.ic_playlist_play,
            enabled = hasTracks,
            onClick = {
                onDismiss()
                playback.enqueueNext(orderAlbumTracks(album.songList))
            }
        )
        MenuAction(
            text = { Text(stringResource(R.string.shuffle)) }, icon = R.drawable.ic_shuffle,
            enabled = hasTracks,
            onClick = {
                onDismiss()
                playback.playAll(orderAlbumTracks(album.songList), shuffle = true)
            }
        )
        album.creditedArtists().forEach { name ->
            MenuAction(
                text = { Text(stringResource(R.string.go_to_name, name)) }, icon = R.drawable.ic_groups,
                onClick = {
                    onDismiss()
                    openArtist(name)
                }
            )
        }
    }
}
