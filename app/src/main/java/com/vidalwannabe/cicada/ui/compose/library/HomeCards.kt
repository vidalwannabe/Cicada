package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.portrait
import com.vidalwannabe.cicada.ui.compose.coverModel
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.cards.GridCoverShape
import com.vidalwannabe.cicada.designsystem.components.cards.ArtistCaption
import com.vidalwannabe.cicada.designsystem.components.cards.CardCaption
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicIconButton
import com.vidalwannabe.cicada.designsystem.components.artwork.Artwork

@Composable
internal fun LibraryActions.HomeArtistCard(artist: Store.Artist, width: Dp, favorite: Boolean) {
    val name = artist.label()
    val artwork = artist.portrait()
    val onClick = { open(artist.route()) }
    var expanded by remember(artist) { mutableStateOf(false) }
    Box(Modifier.width(width)) {
        Column(Modifier.fillMaxWidth().musicTap(onLongClick = { expanded = true }, onClick = onClick),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Artwork(artwork, Modifier.fillMaxWidth().aspectRatio(1f).clip(CircleShape),
                fallback = R.drawable.ic_default_cover_artist)
            ArtistCaption(name, favorite)
        }
        ArtistMenu(artist, expanded) { expanded = false }
    }
}

@Composable
internal fun LibraryActions.HomeUnfinishedCard(album: Store.Album, width: Dp) {
    var expanded by remember(album) { mutableStateOf(false) }
    val artist = remember(album) { album.creditedArtists().joinToString(", ") }
    Box(Modifier.width(width)) {
        Column(Modifier.musicTap(
            onLongClick = { expanded = true }, onClick = { open(album.route()) }
        )) {
            Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(GridCoverShape)) {
                Artwork(album.coverModel(),
                    Modifier.matchParentSize())
                MusicIconButton(R.drawable.ic_apple_play, R.string.home_resume_album,
                    Modifier.align(Alignment.BottomStart).padding(7.dp), diameter = 32.dp,
                    glyph = 18.dp, tint = Color.Black, background = Color.White.copy(.88f)) { resumeAlbum(album) }
            }
            CardCaption(album.label(), artist.ifEmpty { stringResource(R.string.unknown_artist) })
        }
        AlbumMenu(album, expanded) { expanded = false }
    }
}
