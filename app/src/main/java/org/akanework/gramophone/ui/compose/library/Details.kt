package org.akanework.gramophone.ui.compose.library

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.border
import androidx.compose.ui.res.*
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.getFile
import org.akanework.gramophone.logic.utils.CalculationUtils.convertDurationToTimeStamp
import org.akanework.gramophone.logic.utils.FlacReader
import org.akanework.gramophone.logic.utils.FlacInfo
import org.akanework.gramophone.logic.utils.MediaStoreUtils as Store
import org.akanework.gramophone.logic.utils.PlayCounts
import org.akanework.gramophone.ui.compose.Artwork
import org.akanework.gramophone.ui.compose.observeValue
import kotlin.random.Random

internal fun <T : Store.Item> List<T>?.resolve(route: Route): T? {
    val entries = orEmpty()
    if (route.page == Page.ARTIST || route.page == Page.ALBUM_ARTIST || route.page == Page.GENRE) {
        // Indexed multi-value tags may get a different ID on the next scan.
        return entries.firstOrNull { it.title.equals(route.title, ignoreCase = true) }
    }
    return entries.firstOrNull { it.id?.toString() == route.id && it.title == route.title }
        ?: entries.firstOrNull { route.id != null && it.id?.toString() == route.id }
}

@Composable
internal fun LibraryActions.DetailPage(route: Route, back: () -> Unit) {
    when (route.page) {
        Page.ALBUM -> {
            val album = library.albumItemList.observeValue().resolve(route)
            MediaDetailPage(album?.label().orEmpty(), back) { list ->
                if (album != null) AlbumPage(album, list)
            }
        }
        Page.ARTIST, Page.ALBUM_ARTIST -> {
            val source = if (route.page == Page.ARTIST) library.artistItemList else library.albumArtistItemList
            val artist = source.observeValue().resolve(route)
            LibraryPage(artist?.label() ?: route.title ?: stringResource(R.string.unknown_artist), back) {
                if (artist != null) ArtistPage(artist)
            }
        }
        Page.GENRE -> {
            val genre = library.genreItemList.observeValue().resolve(route)
            LibraryPage(genre?.label() ?: route.title ?: stringResource(R.string.unknown_genre), back) {
                if (genre != null) GenrePage(genre.songList)
            }
        }
        Page.DATE -> {
            val date = library.dateItemList.observeValue().resolve(route)
            LibraryPage(date?.label() ?: route.title ?: stringResource(R.string.unknown_year), back) {
                if (date != null) SongBrowser(date.songList)
            }
        }
        Page.PLAYLIST -> {
            val playlist = library.playlistList.observeValue().resolve(route)
            MediaDetailPage(playlist?.label().orEmpty(), back) { list ->
                if (playlist != null) PlaylistPage(playlist, playlist.label(), playlist.songList, list)
            }
        }
        Page.FAVORITES -> {
            val tracks = favoriteTracks()
            val title = stringResource(R.string.home_favorites_playlist)
            MediaDetailPage(title, back) { list ->
                PlaylistPage(null, title, tracks, list)
            }
        }
        Page.DETAILS -> {
            val tracks = library.mediaItemList.observeValue()
            val track = remember(tracks, route.id) { tracks?.firstOrNull { it.mediaId == route.id } }
            LibraryPage(stringResource(R.string.details), back, compact = true) {
                if (track != null) TrackDetails(track)
            }
        }
        Page.PLAYLISTS, Page.ARTISTS, Page.ALBUMS, Page.SONGS, Page.GENRES,
        Page.YEARS, Page.FILESYSTEM, Page.FOLDERS -> CategoryPage(route.page, back)
    }
}

private val MediaItem.disc get() = mediaMetadata.discNumber?.takeIf { it > 0 } ?: 1
private val MediaItem.number get() = mediaMetadata.trackNumber?.takeIf { it > 0 }

internal fun orderAlbumTracks(tracks: List<MediaItem>): List<MediaItem> =
    tracks.sortedWith(compareBy<MediaItem> { it.disc }.thenBy { it.number ?: Int.MAX_VALUE })

@Composable
private fun MediaDetailPage(title: String, back: () -> Unit, content: @Composable (LazyListState) -> Unit) {
    val state = rememberLazyListState()
    val threshold = with(androidx.compose.ui.platform.LocalDensity.current) { 88.dp.roundToPx() }
    val showTitle by remember(state, threshold) {
        derivedStateOf {
            val first = state.layoutInfo.visibleItemsInfo.firstOrNull()
            first != null && (first.index > 0 || first.size + first.offset <= threshold)
        }
    }
    LibraryPage(if (showTitle) title else "", back, compact = true) { content(state) }
}

@Composable
private fun LibraryActions.AlbumPage(album: Store.Album, list: LazyListState) {
    val tracks = remember(album) { orderAlbumTracks(album.songList) }
    val showDiscHeaders = remember(tracks) { tracks.map { it.disc }.distinct().size > 1 }
    LazyColumn(Modifier.fillMaxSize(), state = list, contentPadding = PaddingValues(bottom = LocalPlayerInset.current + 16.dp)) {
        item(key = "album-header", contentType = "album-header") { AlbumHeader(album, tracks) }
        tracks.forEachIndexed { index, track ->
            if (showDiscHeaders && track.disc != tracks.getOrNull(index - 1)?.disc) {
                item(key = "disc:${track.disc}", contentType = "disc") {
                    Section("${stringResource(R.string.disc)} ${track.disc}")
                }
            }
            item(key = "track:${track.mediaId}", contentType = "track") {
                TrackRow(tracks, index, number = track.number?.toString() ?: "–")
            }
        }
    }
}

@Composable
internal fun LibraryActions.AlbumHeader(album: Store.Album, tracks: List<MediaItem>) {
    val names = remember(album) { album.creditedArtists() }
    val artistColor = MaterialTheme.colorScheme.primary
    val unknown = stringResource(R.string.unknown_artist)
    val creditedArtists = remember(names, unknown, artistColor, this) {
        buildAnnotatedString {
            if (names.isEmpty()) append(unknown)
            names.forEachIndexed { index, name ->
                if (index != 0) append(", ")
                val linkStyle = SpanStyle(color = artistColor)
                withLink(LinkAnnotation.Clickable(name, TextLinkStyles(linkStyle)) { openArtist(name) }) {
                    append(name)
                }
            }
        }
    }
    val favorite = isAlbumFavorite(album)
    MediaHeader(
        title = album.label(),
        cover = { modifier -> Artwork(album.cover ?: tracks.firstOrNull()?.mediaMetadata?.artworkUri, modifier) },
        subtitle = {
            Text(creditedArtists, Modifier.padding(vertical = 6.dp), color = artistColor,
                textAlign = TextAlign.Center, fontSize = 16.sp)
        },
        actions = {
            MediaHeaderActions(
                tracks, favorite, R.string.album_add_favorite, R.string.album_remove_favorite
            ) { setAlbumFavorite(album, it) }
        }
    )
}

@Composable
private fun LibraryActions.PlaylistPage(
    playlist: Store.Playlist?, title: String, tracks: List<MediaItem>, list: LazyListState
) {
    val favorite = isPlaylistFavorite(playlist)
    LazyColumn(Modifier.fillMaxSize(), state = list, contentPadding = PaddingValues(bottom = LocalPlayerInset.current + 16.dp)) {
        item(key = "playlist-header", contentType = "playlist-header") {
            MediaHeader(
                title = title,
                cover = { modifier -> PlaylistCover(playlist, modifier) },
                actions = {
                    MediaHeaderActions(
                        tracks, favorite, R.string.playlist_add_favorite, R.string.playlist_remove_favorite
                    ) { setPlaylistFavorite(playlist, it) }
                }
            )
        }
        if (tracks.isEmpty()) item {
            Text(stringResource(R.string.library_no_songs), Modifier.fillMaxWidth().padding(24.dp),
                textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(tracks.size, contentType = { "track" }) { index ->
            TrackRow(tracks, index)
        }
    }
}

@Composable
private fun MediaHeader(
    title: String,
    cover: @Composable (Modifier) -> Unit,
    subtitle: @Composable () -> Unit = {},
    actions: @Composable () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(start = PageMargin, end = PageMargin, bottom = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            val artSize = ((maxWidth + PageMargin * 2) * .69f).coerceAtMost(maxWidth).coerceAtMost(320.dp)
            val shape = RoundedCornerShape(12.dp)
            cover(Modifier.size(artSize).shadow(6.dp, shape)
                .border(.5.dp, colorResource(R.color.contrast_colorOutline), shape))
        }
        Text(title, Modifier.padding(top = 20.dp), textAlign = TextAlign.Center,
            fontSize = 23.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
        subtitle()
        androidx.compose.animation.AnimatedVisibility(!LocalSongSelection.current.active) {
            actions()
        }
    }
}

@Composable
private fun LibraryActions.MediaHeaderActions(
    tracks: List<MediaItem>,
    favorite: Boolean,
    addFavoriteLabel: Int,
    removeFavoriteLabel: Int,
    onFavoriteChange: (Boolean) -> Unit
) {
    val sideBackground = MaterialTheme.colorScheme.surfaceContainer
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier.padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { playback.playAll(tracks, shuffle = true) },
            modifier = Modifier.size(48.dp),
            enabled = tracks.isNotEmpty(),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = sideBackground, contentColor = accent
            )
        ) {
            Icon(painterResource(R.drawable.ic_shuffle), stringResource(R.string.shuffle), Modifier.size(20.dp))
        }
        Button(
            onClick = { playback.playAll(tracks, shuffle = false) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = tracks.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(containerColor = sideBackground, contentColor = accent),
            contentPadding = PaddingValues(horizontal = 12.dp)
        ) {
            Icon(painterResource(R.drawable.ic_apple_play), null, Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.player_play), fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
        IconToggleButton(
            checked = favorite,
            onCheckedChange = onFavoriteChange,
            modifier = Modifier.size(48.dp),
            colors = IconButtonDefaults.iconToggleButtonColors(
                containerColor = sideBackground, contentColor = accent,
                checkedContainerColor = sideBackground, checkedContentColor = accent
            )
        ) {
            Icon(
                painterResource(if (favorite) R.drawable.ic_star_filled else R.drawable.ic_star),
                stringResource(if (favorite) removeFavoriteLabel else addFavoriteLabel),
                Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun LibraryActions.ArtistPage(artist: Store.Artist) {
    val counts = PlayCounts.preferences(activity).all
    val songs = remember(artist, counts) { artist.songList.sortedByDescending { counts[it.mediaId] as? Int ?: 0 } }
    val titles = linkedMapOf(
        "album" to R.string.category_albums, "single" to R.string.category_singles,
        "compilation" to R.string.category_compilations, "ep" to R.string.category_eps,
        "live" to R.string.category_live, "soundtrack" to R.string.category_soundtracks
    )
    val releases = remember(artist) {
        artist.albumList.distinct().groupBy { album ->
            album.songList.firstNotNullOfOrNull { it.mediaMetadata.extras?.getString("ReleaseType") } ?: "album"
        }.mapValues { (_, albums) ->
            albums.sortedWith(compareByDescending<Store.Album> { album ->
                album.songList.firstNotNullOfOrNull { it.mediaMetadata.extras?.getString("ReleaseDate") }
                    ?: album.albumYear?.toString()
            }.thenByDescending { album ->
                album.songList.maxOfOrNull { it.mediaMetadata.extras?.getLong("AddDate") ?: 0L }
            })
        }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = LocalPlayerInset.current + 16.dp)) {
        if (songs.isNotEmpty()) {
            item { Section(stringResource(R.string.most_played)) }
            item { TrackShelf(songs) }
        }
        (titles.keys + releases.keys.sorted()).forEach { type ->
            releases[type]?.let { albums ->
                item(key = type) {
                    Section(titles[type]?.let { stringResource(it) } ?: type.replaceFirstChar { it.titlecase() })
                    GroupShelf(albums)
                }
            }
        }
    }
}

private fun <T : Store.Item> List<T>?.appearingIn(added: Map<String, Long>): List<Pair<T, Long>> =
    orEmpty().mapNotNull { item ->
        item.songList.asSequence().mapNotNull { added[it.mediaId] }.maxOrNull()?.let { item to it }
    }

@Composable
private fun LibraryActions.GenrePage(tracks: List<MediaItem>) {
    val albumItems = library.albumItemList.observeValue()
    val artistItems = library.artistItemList.observeValue()
    val seed = rememberSaveable { Random.nextLong() }
    val songs = remember(tracks, seed) { tracks.shuffled(Random(seed)) }
    val added = remember(tracks) { tracks.associate { it.mediaId to (it.mediaMetadata.extras?.getLong("AddDate") ?: 0) } }
    val albums = remember(albumItems, added) {
        albumItems.appearingIn(added)
            .sortedWith(compareByDescending<Pair<Store.Album, Long>> { it.first.albumYear }.thenByDescending { it.second })
            .map { it.first }
    }
    val artists = remember(artistItems, added) { artistItems.appearingIn(added).sortedByDescending { it.second }.map { it.first } }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = LocalPlayerInset.current + 16.dp)) {
        item { Section(stringResource(R.string.category_songs)) }
        item { TrackShelf(songs) }
        item { Section(stringResource(R.string.category_albums)) }
        item { GroupShelf(albums) }
        item { Section(stringResource(R.string.category_artists)) }
        item { GroupShelf(artists) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryActions.TrackShelf(tracks: List<MediaItem>) {
    if (tracks.isEmpty()) return
    val rows = tracks.size.coerceAtMost(5)
    val height = dimensionResource(R.dimen.list_height)
    val state = rememberLazyGridState()
    BoxWithConstraints {
        val peek = if (tracks.size > rows) PageMargin * 2 else 0.dp
        val columnWidth = maxWidth - peek
        LazyHorizontalGrid(
            GridCells.Fixed(rows), modifier = Modifier.fillMaxWidth().height(height * rows),
            state = state,
            contentPadding = PaddingValues(end = peek),
            flingBehavior = rememberSnapFlingBehavior(state, SnapPosition.Start)
        ) {
            items(tracks.size) { index ->
                Box(Modifier.width(columnWidth)) { TrackRow(tracks, index) }
            }
        }
    }
}

@Composable
private fun LibraryActions.GroupShelf(groups: List<Store.Item>) {
    CardShelf(spacing = 8.dp, inset = PageMargin) { cardWidth ->
        items(groups) { item ->
            if (item is Store.Album) {
                AlbumGridCard(item, Modifier.width(cardWidth))
            } else {
                val count = item.songList.size
                GridCard(
                    item.label(),
                    pluralStringResource(R.plurals.songs, count, count),
                    item.songList.firstOrNull()?.mediaMetadata?.artworkUri,
                    Modifier.width(cardWidth).clickable { open(item.route()) },
                    fallback = R.drawable.ic_default_cover_artist,
                    artist = item is Store.Artist
                )
            }
        }
    }
}

@Composable
private fun TrackDetails(track: MediaItem) {
    val meta = track.mediaMetadata
    val file = remember(track) { track.getFile() }
    val mime = track.localConfiguration?.mimeType
    val flac by produceState<FlacInfo?>(null, track, file) {
        if (file != null && (file.extension.equals("flac", true) || mime == "audio/flac")) {
            value = withContext(Dispatchers.IO) { FlacReader.read(file) }
        }
    }
    SelectionContainer {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = PageMargin).padding(bottom = LocalPlayerInset.current + 16.dp)) {
            DividerLine()
            Artwork(meta.artworkUri, Modifier.align(Alignment.CenterHorizontally).padding(top = 20.dp)
                .size(180.dp).shadow(8.dp, RoundedCornerShape(10.dp)), stringResource(R.string.album_cover))
            DividerLine(Modifier.padding(vertical = 18.dp))
            DetailField(R.string.dialog_title, meta.title ?: stringResource(R.string.unknown_title))
            DetailField(R.string.dialog_artist, meta.artist ?: stringResource(R.string.unknown_artist))
            DetailField(R.string.dialog_album, meta.albumTitle ?: stringResource(R.string.unknown_album))
            DetailField(R.string.dialog_album_artist, meta.albumArtist ?: stringResource(R.string.unknown_artist))
            DetailField(R.string.dialog_disc_number, meta.discNumber?.toString().orEmpty())
            DetailField(R.string.dialog_track_number, meta.trackNumber?.toString().orEmpty())
            DetailField(R.string.dialog_genre, meta.genre ?: stringResource(R.string.unknown_genre))
            DetailField(R.string.dialog_year, meta.releaseYear?.toString() ?: stringResource(R.string.unknown_year))
            DetailField(R.string.dialog_duration, convertDurationToTimeStamp(meta.extras?.getLong("Duration") ?: 0L))
            DetailField(R.string.dialog_mime, mime ?: "—")
            DetailField(R.string.dialog_path, file?.path ?: track.requestMetadata.mediaUri?.toString() ?: "—")
            flac?.let { info ->
                val format = stringResource(R.string.flac_format, info.sampleRate, info.bitsPerSample, info.channels, info.pictures)
                Text(buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("FLAC") }
                    append("\n")
                    append(format)
                    info.tags.fields.forEach { (name, value) ->
                        append("\n\n")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(name) }
                        append("\n")
                        append(value)
                    }
                }, Modifier.padding(vertical = 20.dp), fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun DetailField(label: Int, value: CharSequence) {
    if (value.isBlank()) return
    Text(stringResource(label), Modifier.padding(top = 10.dp), fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value.toString(), Modifier.padding(bottom = 10.dp), fontSize = 17.sp, fontWeight = FontWeight.Medium)
    DividerLine()
}
