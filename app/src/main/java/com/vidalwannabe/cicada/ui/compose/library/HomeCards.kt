@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.Artwork
import com.vidalwannabe.cicada.ui.compose.MusicIconButton
import com.vidalwannabe.cicada.ui.compose.trackMenuAnchor
import com.vidalwannabe.cicada.ui.compose.musicTap
import com.vidalwannabe.cicada.ui.compose.cover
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
        Text(name, Modifier.fillMaxWidth().padding(top = 9.dp), fontSize = 15.sp,
            textAlign = TextAlign.Center, maxLines = 2, minLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun LibraryActions.HomeUnfinishedCard(album: Store.Album, width: Dp) {
    var expanded by remember(album) { mutableStateOf(false) }
    val artist = remember(album) { album.creditedArtists().joinToString(", ") }
    val shape = RoundedCornerShape(10.dp)
    Box(Modifier.width(width)) {
        Column(Modifier.clip(shape).musicTap(
            onLongClick = { expanded = true }, onClick = { open(album.route()) }
        )) {
            Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(shape)) {
                Artwork(album.coverModel(),
                    Modifier.matchParentSize())
                MusicIconButton(R.drawable.ic_apple_play, R.string.home_resume_album,
                    Modifier.align(Alignment.BottomStart).padding(7.dp), diameter = 36.dp,
                    glyph = 18.dp, tint = Color.Black, background = Color.White.copy(.88f)) { resumeAlbum(album) }
            }
            Text(album.label(), Modifier.padding(top = 8.dp), fontSize = 16.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
            Text(artist.ifEmpty { stringResource(R.string.unknown_artist) },
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
        }
        AlbumMenu(album, expanded) { expanded = false }
    }
}
