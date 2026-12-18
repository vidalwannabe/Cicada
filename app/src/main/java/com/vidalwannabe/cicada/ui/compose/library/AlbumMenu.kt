package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.ui.compose.*
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store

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
        val saved = album.favoriteKey() in LocalAlbumFavorites.current
        MenuPreview(album.coverModel(), album.label(), album.artist)
        MenuAction({ Text(stringResource(if (saved) R.string.album_remove_favorite else R.string.album_add_favorite)) },
            { onDismiss(); setAlbumFavorite(album, !saved) },
            icon = if (saved) R.drawable.ic_star_filled else R.drawable.ic_star)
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
        val artists = album.creditedArtists()
        MenuAction({ Text(stringResource(R.string.radio_create)) }, {
            onDismiss()
            activity.playStation(album.songList, related = true)
        }, hasTracks, R.drawable.ic_radio, showDivider = artists.isNotEmpty())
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
    }
}
