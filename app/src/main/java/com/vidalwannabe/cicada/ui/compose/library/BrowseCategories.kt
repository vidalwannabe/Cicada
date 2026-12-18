package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.ui.compose.*

private val colors = listOf(0xFFFF5582, 0xFFF5B300, 0xFF859A50, 0xFF758BE8, 0xFFDC3040, 0xFF9A63D5,
    0xFF099F97, 0xFFCF6333, 0xFFEA7881, 0xFF557987).map { Color(it) }

private data class Category(val label: String, val route: Route, val art: Cover?, val icon: Int)

@Composable
internal fun LibraryActions.BrowseCategories() {
    val genres = library.genreItemList.observeValue().orEmpty()
    val artists = library.artistItemList.observeValue().orEmpty()
    val albums = library.albumItemList.observeValue().orEmpty()
    val playlists = library.playlistList.observeValue().orEmpty()
    val tracks = library.mediaItemList.observeValue().orEmpty()
    val groups = remember(genres, artists) {
        val portraits = artists.associateBy { it.title?.lowercase() }
        genres.filter { !it.title.isNullOrBlank() }.sortedByDescending { it.songList.size }.map { genre ->
            val track = genre.songList.firstOrNull()
            Category(genre.title.orEmpty(), genre.route(),
                portraits[track?.mediaMetadata?.artist?.toString()?.lowercase()]?.portrait() ?: track?.cover(), R.drawable.ic_genres)
        }
    }
    val links = listOf(
        Category(stringResource(R.string.category_playlists), Route(Page.PLAYLISTS),
            playlists.firstOrNull()?.songList?.firstOrNull()?.cover(), R.drawable.ic_library_link_icon_playlists),
        Category(stringResource(R.string.category_artists), Route(Page.ARTISTS), artists.lastOrNull()?.portrait(),
            R.drawable.ic_library_link_icon_artists),
        Category(stringResource(R.string.category_albums), Route(Page.ALBUMS), albums.lastOrNull()?.coverModel(), R.drawable.ic_album),
        Category(stringResource(R.string.category_songs), Route(Page.SONGS), tracks.firstOrNull()?.cover(),
            R.drawable.ic_library_link_icon_songs)
    )
    LazyVerticalGrid(GridCells.Fixed(libraryGridColumns()), horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(start = PageMargin, end = PageMargin, bottom = LocalPlayerInset.current + 16.dp)) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(stringResource(R.string.browse_categories), Modifier.padding(top = 14.dp), style = musicTypography.headlineSmall)
        }
        itemsIndexed(groups + links) { index, category ->
            val tint = colors[index % colors.size]
            val mono = remember(tint) {
                val color = ColorMatrix().apply { setToSaturation(0f) }
                val channels = listOf(tint.red, tint.green, tint.blue)
                for (row in 0..2) {
                    for (col in 0..2) color[row, col] *= channels[row] * 1.35f
                    color[row, 4] = channels[row] * 24f
                }
                ColorFilter.colorMatrix(color)
            }
            Box(Modifier.fillMaxWidth().aspectRatio(1.44f).musicTap { open(category.route) }
                .clip(RoundedCornerShape(10.dp)).background(tint)) {
                if (category.art != null) Artwork(category.art, Modifier.matchParentSize(), colorFilter = mono)
                else Icon(painterResource(category.icon), null, Modifier.align(Alignment.CenterEnd).padding(10.dp)
                    .fillMaxHeight(.84f).aspectRatio(1f), Color.White.copy(.52f))
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                    0f to Color.Transparent, .36f to Color.Transparent, 1f to Color.Black.copy(.66f))))
                Text(category.label, Modifier.align(Alignment.BottomStart).padding(12.dp),
                    color = Color.White, style = musicTypography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
