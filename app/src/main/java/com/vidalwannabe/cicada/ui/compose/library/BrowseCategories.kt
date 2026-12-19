package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.ui.compose.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.vidalwannabe.cicada.designsystem.layouts.PageMargin
import com.vidalwannabe.cicada.designsystem.layouts.LibrarySpacing
import com.vidalwannabe.cicada.designsystem.layouts.libraryGridColumns
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.artwork.Artwork

private val colors = listOf(0xFF099F97, 0xFF738DEB, 0xFFDC8936, 0xFFE96B8C, 0xFFA65EB1,
    0xFFFA304B, 0xFF98AB4C, 0xFFEF9939, 0xFFED747C, 0xFF558395).map { Color(it) }

private data class Category(val label: String, val route: Route, val art: Cover?, val icon: Int)

internal data class GenreArtCandidate<T>(
    val artistKey: String?,
    val coverKey: String,
    val art: T,
    val portrait: T? = null
)

internal fun <T> selectUniqueGenreArt(
    genres: List<List<GenreArtCandidate<T>>>,
    initialUsed: Set<String> = emptySet()
): List<T?> {
    val used = initialUsed.toMutableSet()
    return genres.map { candidates ->
        if (candidates.isEmpty()) return@map null
        val artistCounts = HashMap<String, Int>()
        candidates.forEach { candidate ->
            candidate.artistKey?.let { key -> artistCounts[key] = (artistCounts[key] ?: 0) + 1 }
        }
        val ranked = candidates.withIndex().sortedWith(
            compareByDescending<IndexedValue<GenreArtCandidate<T>>> {
                it.value.artistKey?.let(artistCounts::get) ?: 0
            }.thenBy { it.index }
        ).map { it.value }
        val freshArtist = ranked.firstOrNull {
            it.artistKey != null && "a:${it.artistKey}" !in used &&
                (it.portrait != null || "c:${it.coverKey}" !in used)
        }
        val chosen = freshArtist
            ?: ranked.firstOrNull { "album:${it.coverKey}" !in used }
            ?: ranked.firstOrNull { "c:${it.coverKey}" !in used }
            ?: candidates.first()
        chosen.artistKey?.let { used += "a:$it" }
        used += "album:${chosen.coverKey}"
        freshArtist?.portrait ?: run {
            used += "c:${chosen.coverKey}"
            chosen.art
        }
    }
}

private val themes = mapOf(
    Page.GENRES to R.drawable.browse_genres,
    Page.MOODS to R.drawable.browse_moods,
    Page.DECADES to R.drawable.browse_decades
)

@Composable
internal fun LibraryActions.BrowseCategories() {
    val genres = library.genreItemList.observeValue().orEmpty()
    val artists = library.artistItemList.observeValue().orEmpty()
    val albums = library.albumItemList.observeValue().orEmpty()
    val playlists = library.playlistList.observeValue().orEmpty()
    val tracks = library.mediaItemList.observeValue().orEmpty()
    val online = LocalCatalogEnabled.current
    val portraits = if (online) library.index.artists else emptyMap()
    val groups by produceState<List<Category>>(emptyList(), genres, portraits) {
        value = withContext(Dispatchers.Default) {
            val ordered = genres.filter { !it.title.isNullOrBlank() }.sortedByDescending { it.songList.size }
            val candidates = ordered.map { genre ->
                genre.songList.map { track ->
                    val artist = track.mediaMetadata.artist?.toString()?.trim()?.lowercase()
                        ?.takeIf { it.isNotEmpty() && it != "<unknown>" }
                    val coverKey = track.mediaMetadata.albumTitle?.toString()?.trim()?.lowercase()
                        ?.takeIf { it.isNotEmpty() } ?: track.mediaId
                    val portrait = artist?.let { portraits[it]?.portrait() }
                    GenreArtCandidate(artist, coverKey, track.cover(), portrait)
                }
            }
            val selected = selectUniqueGenreArt(candidates)
            ordered.mapIndexed { index, genre ->
                Category(genre.title.orEmpty(), genre.route(), selected[index], R.drawable.ic_genres)
            }
        }
    }
    val playlistsLink = Category(stringResource(R.string.category_playlists), Route(Page.PLAYLISTS),
        playlists.firstOrNull()?.songList?.firstOrNull()?.cover(), R.drawable.ic_library_link_icon_playlists)
    val links = listOf(
        Category(stringResource(R.string.category_artists), Route(Page.ARTISTS), artists.lastOrNull()?.takeIf { online }?.portrait(),
            R.drawable.ic_library_link_icon_artists),
        Category(stringResource(R.string.category_albums), Route(Page.ALBUMS), albums.lastOrNull()?.coverModel(), R.drawable.ic_album),
        Category(stringResource(R.string.category_songs), Route(Page.SONGS), tracks.firstOrNull()?.cover(),
            R.drawable.ic_library_link_icon_songs)
    )
    LazyVerticalGrid(GridCells.Fixed(libraryGridColumns()), horizontalArrangement = Arrangement.spacedBy(LibrarySpacing.gridGap),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(start = PageMargin, end = PageMargin, bottom = LocalPlayerInset.current + 16.dp)) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(stringResource(R.string.browse_categories), Modifier.padding(top = 20.dp), style = musicTypography.headlineSmall)
        }
        for ((page, image) in themes) {
            item(key = page.name) {
                val label = when (page) {
                    Page.MOODS -> R.string.category_moods
                    Page.DECADES -> R.string.category_decades
                    else -> R.string.category_genres
                }
                CategoryTile(stringResource(label), { open(Route(page)) }) {
                    Image(painterResource(image), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
                }
            }
        }
        item { PhotoTile(playlistsLink, colors.first()) }
        itemsIndexed(groups) { index, group -> PhotoTile(group, colors[(index + 1) % colors.size]) }
        itemsIndexed(links) { index, link -> PhotoTile(link, colors[(groups.size + index + 1) % colors.size]) }
    }
}

@Composable
private fun LibraryActions.PhotoTile(category: Category, tint: Color) {
    val mono = remember(tint) {
        val color = ColorMatrix().apply { setToSaturation(0f) }
        floatArrayOf(tint.red, tint.green, tint.blue).forEachIndexed { row, channel ->
            for (col in 0..2) color[row, col] *= channel * 1.35f
            color[row, 4] = channel * 24f
        }
        ColorFilter.colorMatrix(color)
    }
    CategoryTile(category.label, { open(category.route) }) {
        // Leave the illustration visible when a portrait is missing or unavailable offline.
        Box(Modifier.matchParentSize().background(tint)) {
            Icon(painterResource(category.icon), null, Modifier.align(Alignment.CenterEnd).padding(10.dp)
                .fillMaxHeight(.84f).aspectRatio(1f), Color.White.copy(.48f))
            Artwork(category.art, Modifier.matchParentSize(), colorFilter = mono, fallback = null)
        }
    }
}

@Composable
private fun CategoryTile(label: String, action: () -> Unit, art: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxWidth().aspectRatio(1.45f).musicTap(onClick = action).clip(RoundedCornerShape(12.dp))) {
        art()
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(
            .35f to Color.Transparent, 1f to Color.Black.copy(.48f))))
        Text(label, Modifier.align(Alignment.BottomStart).padding(12.dp),
            color = Color.White, style = musicTypography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}
