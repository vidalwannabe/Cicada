package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.Artwork
import com.vidalwannabe.cicada.ui.compose.MusicIconButton
import com.vidalwannabe.cicada.ui.compose.musicTap
import com.vidalwannabe.cicada.ui.compose.portrait
import com.vidalwannabe.cicada.ui.compose.coverModel

@Composable
internal fun LibraryActions.HomeArtistCard(artist: Store.Artist, width: Dp) {
    val name = artist.label()
    val artwork = artist.portrait()
    val onClick = { open(artist.route()) }
    Column(Modifier.width(width).musicTap(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Artwork(artwork, Modifier.fillMaxWidth().aspectRatio(1f).clip(CircleShape),
            fallback = R.drawable.ic_default_cover_artist)
        Text(name, Modifier.fillMaxWidth().padding(top = 5.dp), fontSize = 14.sp, lineHeight = 17.sp,
            textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun LibraryActions.HomeUnfinishedCard(album: Store.Album, width: Dp) {
    var expanded by remember(album) { mutableStateOf(false) }
    val artist = remember(album) { album.creditedArtists().joinToString(", ") }
    val shape = RoundedCornerShape(10.dp)
    Box(Modifier.width(width)) {
        Column(Modifier.musicTap(
            onLongClick = { expanded = true }, onClick = { open(album.route()) }
        )) {
            Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(shape)) {
                Artwork(album.coverModel(),
                    Modifier.matchParentSize())
                MusicIconButton(R.drawable.ic_apple_play, R.string.home_resume_album,
                    Modifier.align(Alignment.BottomStart).padding(7.dp), diameter = 36.dp,
                    glyph = 18.dp, tint = Color.Black, background = Color.White.copy(.88f)) { resumeAlbum(album) }
            }
            CardCaption(album.label(), artist.ifEmpty { stringResource(R.string.unknown_artist) })
        }
        AlbumMenu(album, expanded) { expanded = false }
    }
}
