package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.*
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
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
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.ui.isLocal
import com.vidalwannabe.cicada.logic.getFile
import com.vidalwannabe.cicada.logic.utils.CalculationUtils.convertDurationToTimeStamp
import com.vidalwannabe.cicada.logic.utils.FlacReader
import com.vidalwannabe.cicada.logic.utils.FlacInfo
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.*
import com.vidalwannabe.cicada.logic.utils.Note
import com.vidalwannabe.cicada.core.catalog.tag
import androidx.compose.foundation.background
import androidx.compose.ui.text.style.TextOverflow
import kotlin.random.Random
import com.vidalwannabe.cicada.designsystem.layouts.DetailHeader
import com.vidalwannabe.cicada.designsystem.layouts.PageMargin
import com.vidalwannabe.cicada.designsystem.layouts.SnappingShelf
import com.vidalwannabe.cicada.designsystem.navigation.LocalHeaderInset
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.indicators.MusicEmpty
import com.vidalwannabe.cicada.designsystem.components.rows.Section
import com.vidalwannabe.cicada.designsystem.components.rows.DividerLine
import com.vidalwannabe.cicada.designsystem.components.rows.ListDivider
import com.vidalwannabe.cicada.designsystem.components.badges.commonQuality
import com.vidalwannabe.cicada.designsystem.components.badges.QualityBadge
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicIconButton
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicTextButton
import com.vidalwannabe.cicada.designsystem.components.dialogs.CicadaDialog
import com.vidalwannabe.cicada.designsystem.components.artwork.Artwork
import android.widget.Toast
import kotlinx.coroutines.launch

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
        Page.MOODS, Page.DECADES, Page.RECENT, Page.RECENTLY_ADDED -> error("Handled by the library host")
        Page.SMART, Page.SMART_LIST -> SmartPage(route, back)
        Page.REPLAY -> ReplayPage(back, route.id?.toIntOrNull() ?: 0)
        Page.ALBUM -> {
            val album = library.albumItemList.observeValue().resolve(route)
            if (album == null) MissingItem(back) else {
                val saved = album.favoriteKey() in LocalAlbumFavorites.current
                MediaDetailPage(album.label(), back, actions = {
                    FavoriteButton(saved, R.string.album_add_favorite, R.string.album_remove_favorite) {
                        setAlbumFavorite(album, !saved)
                    }
                    DetailMenu { expanded, dismiss -> AlbumMenu(album, expanded, inDetailPage = true, onDismiss = dismiss) }
                }) { list -> AlbumPage(album, list) }
            }
        }
        Page.ARTIST, Page.ALBUM_ARTIST -> {
            val source = if (route.page == Page.ARTIST) library.artistItemList else library.albumArtistItemList
            val artist = source.observeValue().resolve(route)
            if (artist == null) MissingItem(back) else ArtistPage(artist, back)
        }
        Page.GENRE -> {
            val genre = library.genreItemList.observeValue().resolve(route)
            val tracks = genre?.songList ?: route.title?.let { LocalRecommendations.current.genres[it] }
            LibraryPage(genre?.label() ?: route.title ?: stringResource(R.string.unknown_genre), back) {
                if (tracks != null) GenrePage(tracks)
            }
        }
        Page.DATE -> {
            val date = library.dateItemList.observeValue().resolve(route)
            if (date == null) MissingItem(back) else SongBrowser(BrowserHeader(date.label(), back), date.songList)
        }
        Page.PLAYLIST -> {
            val playlist = library.playlistList.observeValue().resolve(route)
            if (playlist == null) MissingItem(back) else PlaylistPage(playlist, back)
        }
        Page.FAVORITES -> {
            val tracks = favoriteTracks()
            val title = stringResource(R.string.home_favorites_playlist)
            val favorites = remember(title, tracks) { Store.Playlist(FAVORITES_PLAYLIST_ID, title, tracks.toMutableList()) }
            PlaylistPage(favorites, back)
        }
        Page.DETAILS -> {
            val track = library.indexedTrack(route.id.orEmpty())
            if (track == null) MissingItem(back)
            else LibraryPage(stringResource(R.string.details), back, compact = true) { TrackDetails(track) }
        }
        Page.PLAYLISTS, Page.ARTISTS, Page.ALBUMS, Page.SONGS, Page.GENRES,
        Page.ALBUM_ARTISTS, Page.FAVORITE_ARTISTS, Page.FAVORITE_ALBUMS, Page.FAVORITE_PLAYLISTS,
        Page.YEARS, Page.FILESYSTEM, Page.FOLDERS -> CategoryPage(route.page, back)
    }
}

private val MediaItem.disc get() = mediaMetadata.discNumber?.takeIf { it > 0 } ?: 1
private val MediaItem.number get() = mediaMetadata.trackNumber?.takeIf { it > 0 }

internal fun orderAlbumTracks(tracks: List<MediaItem>): List<MediaItem> =
    tracks.sortedWith(compareBy<MediaItem> { it.disc }.thenBy { it.number ?: Int.MAX_VALUE })

@Composable
private fun MediaDetailPage(title: String, back: () -> Unit, actions: @Composable RowScope.() -> Unit,
                            content: @Composable (LazyListState) -> Unit) {
    val state = rememberLazyListState()
    val threshold = with(androidx.compose.ui.platform.LocalDensity.current) { 88.dp.roundToPx() }
    val showTitle by remember(state, threshold) {
        derivedStateOf {
            val first = state.layoutInfo.visibleItemsInfo.firstOrNull()
            first != null && (first.index > 0 || first.size + first.offset <= threshold)
        }
    }
    LibraryPage(if (showTitle) title else "", back, actions = actions, compact = true,
        scrolled = state.canScrollBackward) { content(state) }
}

@Composable
private fun MissingItem(back: () -> Unit) = LibraryPage("", back, compact = true) {
    MusicEmpty(R.drawable.ic_music_placeholder, stringResource(R.string.library_missing),
        Modifier.padding(bottom = LocalPlayerInset.current))
}

@Composable
private fun FavoriteButton(saved: Boolean, add: Int, remove: Int, toggle: () -> Unit) {
    MusicIconButton(if (saved) R.drawable.ic_star_filled else R.drawable.ic_star,
        if (saved) remove else add, onClick = toggle)
}

@Composable
private fun DetailMenu(menu: @Composable (Boolean, () -> Unit) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        MusicIconButton(R.drawable.ic_ellipsis, R.string.player_more) { expanded = true }
        menu(expanded) { expanded = false }
    }
}

@Composable
private fun LibraryActions.AlbumPage(album: Store.Album, list: LazyListState) {
    val tracks = remember(album) { orderAlbumTracks(album.songList) }
    val showDiscs = remember(tracks) { tracks.map { it.disc }.distinct().size > 1 }
    val credits = remember(album) { album.creditedArtists() }
    val related = relatedMusic(tracks)
    val (versions, more) = remember(album, library.index) {
        val group = tracks.firstOrNull()?.mediaMetadata?.extras?.getString("ReleaseGroupMbid")
        library.index.albumArtists[album.artist?.lowercase()]?.albumList.orEmpty()
            .filter { it.id != album.id }.sortedByDescending { it.albumYear }
            .partition { candidate -> candidate.title.equals(album.title, true) ||
                group != null && candidate.songList.firstOrNull()?.mediaMetadata?.extras?.getString("ReleaseGroupMbid") == group }
    }
    val description = embeddedNote(tracks, Note.ALBUM)
    val genre = remember(tracks) { tracks.firstNotNullOfOrNull { it.mediaMetadata.genre.tag() } }
    val label = remember(tracks) { tracks.firstNotNullOfOrNull { it.mediaMetadata.extras?.getString("Label").tag() } }
    val year = album.albumYear?.takeIf { it > 0 }
    val info = if (description == null || genre == null || label == null || year == null)
        catalogInfo(album.coverModel().catalog?.takeIf { it.album != null }) else null
    val note = (description ?: info?.description)?.trim()?.takeIf { it.isNotEmpty() }
    LazyColumn(Modifier.fillMaxSize(), state = list,
        contentPadding = PaddingValues(top = LocalHeaderInset.current, bottom = LocalPlayerInset.current + 22.dp)) {
        item("album-header") {
            MediaHeader(album.label(), tracks, hasDescription = note != null, cover = { Artwork(album.coverModel(), it,
                stringResource(R.string.album_cover)) }) {
                AlbumArtists(credits)
                Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    val caption = listOfNotNull(genre ?: info?.genre, (year ?: info?.year)?.toString())
                    val tint = MaterialTheme.colorScheme.onSurfaceVariant
                    Text(caption.joinToString(" · "), color = tint, style = musicTypography.bodySmall,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    val quality = commonQuality(tracks)
                    if (quality != null) {
                        if (caption.isNotEmpty()) Text(" · ", color = tint, style = musicTypography.bodySmall)
                        QualityBadge(quality, tint)
                    }
                }
            }
        }
        if (note != null) {
            item(key = ABOUT_SECTION) {
                AlbumDescription(note, description == null, Modifier.padding(horizontal = PageMargin, vertical = 14.dp))
                ListDivider()
            }
        }
        tracks.forEachIndexed { index, track ->
            if (showDiscs && track.disc != tracks.getOrNull(index - 1)?.disc) {
                item("disc:${track.disc}") { Section("${stringResource(R.string.disc)} ${track.disc}") }
            }
            item("track:${track.mediaId}", contentType = "track") {
                val artist = track.mediaMetadata.artist.tag()
                TrackRow(tracks, index, number = track.number?.toString() ?: "–",
                    showDivider = index < tracks.lastIndex && (!showDiscs || track.disc == tracks[index + 1].disc),
                    hideArtist = artist == null || credits.any { it.equals(artist, true) } || artist == album.artist)
            }
        }
        item { ReleaseSummary(tracks, label ?: info?.label) }
        homeSection(R.string.album_versions, versions.isNotEmpty()) { HomeAlbumShelf(versions) }
        homeSection(R.string.more_by_artist, more.isNotEmpty() && !album.artist.isNullOrBlank(),
            titleArgument = album.artist) {
            HomeAlbumShelf(more)
        }
        homeSection(R.string.home_suggestions, related.albums.isNotEmpty()) { HomeAlbumShelf(related.albums) }
    }
}

@Composable
private fun LibraryActions.AlbumArtists(names: List<String>) {
    val credits = buildAnnotatedString {
        if (names.isEmpty()) append(stringResource(R.string.unknown_artist))
        names.forEachIndexed { index, name ->
            if (index > 0) append(", ")
            withLink(LinkAnnotation.Clickable(name) { openArtist(name) }) { append(name) }
        }
    }
    Text(credits, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center,
        style = musicTypography.bodyLarge, fontSize = 20.sp, lineHeight = 25.sp)
}

@Composable
private fun LibraryActions.PlaylistPage(playlist: Store.Playlist, back: () -> Unit) {
    val tracks = playlist.songList
    val favorite = isPlaylistFavorite(playlist)
    val editor = LocalPlaylistEditor.current
    val scope = rememberCoroutineScope()
    var sortOrder by rememberSaveable(playlist.id) { mutableStateOf(PlaylistSortOrder.PLAYLIST_ORDER) }
    var sortAscending by rememberSaveable(playlist.id) { mutableStateOf(true) }
    var confirmDelete by remember(playlist.id) { mutableStateOf(false) }
    val displayedTracks = remember(tracks, sortOrder, sortAscending) {
        sortPlaylistTracks(tracks, sortOrder, sortAscending)
    }
    MediaDetailPage(playlist.label(), back, actions = {
        if (playlist.isLocal) {
            MusicIconButton(R.drawable.ic_music_plus, R.string.playlist_add_music) { editor.addTo(playlist) }
        } else if (displayedTracks.isNotEmpty()) {
            MusicIconButton(R.drawable.ic_music_plus, R.string.playlist_add_to) { editor.choose(displayedTracks) }
        }
        DetailMenu { expanded, dismiss ->
            PlaylistMenu(
                playlist = playlist,
                expanded = expanded,
                onDismiss = dismiss,
                inDetailPage = true,
                tracksOverride = displayedTracks,
                sortOrder = sortOrder,
                sortAscending = sortAscending,
                onSortChange = { order, asc ->
                    sortOrder = order
                    sortAscending = asc
                },
                onEdit = if (playlist.isLocal) { { editor.edit(playlist) } } else null,
                onDelete = if (playlist.isLocal) { { confirmDelete = true } } else null
            )
        }
    }) { state ->
        LazyColumn(Modifier.fillMaxSize(), state = state,
            contentPadding = PaddingValues(top = LocalHeaderInset.current, bottom = LocalPlayerInset.current + 18.dp)) {
            item {
                MediaHeader(playlist.label(), displayedTracks, favorite = favorite, cover = { PlaylistCover(playlist, it) }) {
                    Text(pluralStringResource(R.plurals.songs, tracks.size, tracks.size), style = musicTypography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (playlist.isLocal && tracks.isEmpty()) item {
                Row(Modifier.fillMaxWidth().musicTap { editor.addTo(playlist) }
                    .padding(horizontal = PageMargin, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_music_plus), null, Modifier.size(30.dp),
                        tint = MaterialTheme.colorScheme.primary)
                    Text(stringResource(R.string.playlist_add_music), Modifier.padding(start = 12.dp),
                        style = musicTypography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                }
                ListDivider()
            } else if (tracks.isEmpty()) item {
                Text(stringResource(if (playlist.isSmartFavorites) R.string.empty_favorites else R.string.library_no_songs),
                    Modifier.fillMaxWidth().padding(24.dp), textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(displayedTracks.size, contentType = { "track" }) { index ->
                val track = displayedTracks[index]
                val removeAction: (() -> Unit)? = if (playlist.isLocal) {
                    {
                        val playlistName = playlist.title.orEmpty()
                        scope.launch {
                            library.playlists.removeTrack(activity.applicationContext, playlist.id, track.mediaId)
                            Toast.makeText(
                                activity,
                                activity.getString(R.string.playlist_removed_track, playlistName),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                } else null
                TrackRow(displayedTracks, index, onRemoveFromPlaylist = removeAction)
            }
            if (displayedTracks.isNotEmpty()) item { ReleaseSummary(displayedTracks) }
        }
    }
    if (confirmDelete && playlist.isLocal) {
        val label = playlist.label()
        CicadaDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.playlist_delete)) },
            text = { Text(stringResource(R.string.playlist_delete_confirm, label)) },
            confirmButton = {
                MusicTextButton(R.string.delete, bold = true) {
                    confirmDelete = false
                    scope.launch {
                        library.playlists.delete(activity.applicationContext, playlist.id)
                        Toast.makeText(
                            activity,
                            activity.getString(R.string.playlist_deleted, label),
                            Toast.LENGTH_SHORT
                        ).show()
                        back()
                    }
                }
            },
            dismissButton = {
                MusicTextButton(android.R.string.cancel) { confirmDelete = false }
            }
        )
    }
}

@Composable
private fun LibraryActions.MediaHeader(
    title: String, tracks: List<MediaItem>, cover: @Composable (Modifier) -> Unit,
    favorite: Boolean = false, hasDescription: Boolean = false, subtitle: @Composable () -> Unit
) {
    DetailHeader(title, cover, favorite, tracks.isNotEmpty(), !LocalSongSelection.current.active,
        hasDescription = hasDescription, play = { playback.playAll(tracks, it) }, subtitle = subtitle)
}

@Composable
private fun ReleaseSummary(tracks: List<MediaItem>, label: String? = null) {
    val minutes = remember(tracks) { tracks.sumOf { it.mediaMetadata.extras?.getLong("Duration") ?: 0L } / 60_000L }
    val duration = when {
        minutes >= 60 -> stringResource(R.string.duration_hours, minutes / 60, minutes % 60)
        minutes > 0 -> stringResource(R.string.duration_minutes, minutes)
        else -> null
    }
    val count = pluralStringResource(R.plurals.songs, tracks.size, tracks.size)
    Column(Modifier.padding(horizontal = PageMargin, vertical = 18.dp)) {
        Text(listOfNotNull(count, duration).joinToString(", "), style = musicTypography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (label != null) Text(label, style = musicTypography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

internal const val ABOUT_SECTION = "about"

// Continue the last section's surface through the player inset and any
// remaining viewport space on artist pages.
@Composable
internal fun Modifier.aboutFooter(list: LazyListState): Modifier {
    val color = MaterialTheme.colorScheme.surfaceContainer
    return drawBehind {
        val layout = list.layoutInfo
        val last = layout.visibleItemsInfo.lastOrNull() ?: return@drawBehind
        if (last.key == ABOUT_SECTION && last.index == layout.totalItemsCount - 1) {
            val y = (layout.beforeContentPadding + last.offset + last.size).toFloat().coerceAtLeast(0f)
            if (y < size.height) drawRect(color, Offset(0f, y), Size(size.width, size.height - y))
        }
    }
}

@Composable
internal fun AboutSection(title: String, note: String?, online: Boolean, details: @Composable () -> Unit = {}) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer).padding(PageMargin)) {
        Text(stringResource(R.string.catalog_about, title), style = musicTypography.headlineSmall)
        if (note != null) EditorialText(note, online, Modifier.padding(top = 10.dp))
        details()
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
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = LocalHeaderInset.current, bottom = LocalPlayerInset.current + 16.dp)) {
        homeSection(R.string.category_songs, songs.isNotEmpty()) { TrackShelf(songs) }
        homeSection(R.string.category_albums, albums.isNotEmpty()) { HomeAlbumShelf(albums) }
        homeSection(R.string.category_artists, artists.isNotEmpty()) { ArtistShelf(artists) }
    }
}

@Composable
internal fun LibraryActions.TrackShelf(tracks: List<MediaItem>, artistPage: Boolean = false) {
    if (tracks.isEmpty()) return
    val rows = 4
    val columns = (tracks.size + rows - 1) / rows
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val peek = if (columns > 1) 48.dp else 0.dp
        val visible = ((maxWidth - peek) / 320.dp).toInt().coerceIn(1, columns)
        SnappingShelf((maxWidth - peek) / visible, spacing = 0.dp, inset = 0.dp) { width ->
            items(columns) { column ->
                val first = column * rows
                val end = minOf(first + rows, tracks.size)
                // Let the shared rows measure their labels at the user's font size.
                Column(Modifier.width(width)) {
                    for (index in first until end) {
                        val meta = tracks[index].mediaMetadata
                        val caption = if (artistPage) listOfNotNull(meta.albumTitle, meta.releaseYear?.toString())
                            .joinToString(" · ").ifBlank { null } else null
                        TrackRow(tracks, index, caption = caption,
                            showDivider = index < end - 1)
                    }
                }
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
    val embedded = meta.description.tag() ?: flac?.tags?.get("DESCRIPTION").tag()
    val duration = meta.extras?.getLong("Duration")?.takeIf { it > 0 }
    val label = meta.extras?.getString("Label").tag()
    val mood = meta.extras?.getString("Mood").tag()
    val missing = meta.albumTitle.tag() == null || meta.releaseYear == null || meta.genre.tag() == null ||
        meta.trackNumber == null || meta.discNumber == null || embedded == null || duration == null || mood == null
    val info = if (missing) catalogInfo(track.trackKey()) else null
    val albumInfo = if (label == null || (meta.releaseYear == null && info?.year == null))
        catalogInfo(track.cover().catalog?.takeIf { it.album != null && it.song == null }) else null
    SelectionContainer {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = LocalHeaderInset.current)
            .padding(horizontal = PageMargin).padding(bottom = LocalPlayerInset.current + 16.dp)) {
            Artwork(track.cover(), Modifier.align(Alignment.CenterHorizontally).padding(vertical = 14.dp)
                .size(162.dp).shadow(9.dp, RoundedCornerShape(10.dp)), stringResource(R.string.album_cover))
            Text(meta.title.tag() ?: stringResource(R.string.unknown_title), Modifier.fillMaxWidth(), style = musicTypography.titleLarge,
                textAlign = TextAlign.Center)
            Text(meta.artist.tag() ?: stringResource(R.string.unknown_artist), Modifier.fillMaxWidth().padding(bottom = 18.dp),
                style = musicTypography.bodyLarge, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
            (embedded ?: info?.description)?.let { EditorialText(it, embedded == null, Modifier.padding(bottom = 12.dp)) }
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(12.dp))
                .padding(horizontal = 15.dp)) {
                DetailField(R.string.dialog_title, meta.title ?: stringResource(R.string.unknown_title))
                DetailField(R.string.dialog_artist, meta.artist ?: stringResource(R.string.unknown_artist))
                DetailField(R.string.dialog_album, meta.albumTitle.tag() ?: info?.album ?: stringResource(R.string.unknown_album))
                DetailField(R.string.dialog_album_artist, meta.albumArtist ?: stringResource(R.string.unknown_artist))
                DetailField(R.string.dialog_disc_number, (meta.discNumber ?: info?.disc)?.toString().orEmpty())
                DetailField(R.string.dialog_track_number, (meta.trackNumber ?: info?.number)?.toString().orEmpty())
                DetailField(R.string.dialog_genre, meta.genre.tag() ?: info?.genre ?: albumInfo?.genre ?: stringResource(R.string.unknown_genre))
                DetailField(R.string.dialog_year, (meta.releaseYear ?: info?.year ?: albumInfo?.year)?.toString() ?: stringResource(R.string.unknown_year))
                (duration ?: info?.duration)?.let { DetailField(R.string.dialog_duration, convertDurationToTimeStamp(it)) }
                (label ?: albumInfo?.label)?.let { DetailField(R.string.catalog_label, it) }
                (mood ?: info?.mood)?.let { DetailField(R.string.catalog_mood, it) }
                meta.composer.tag()?.let { DetailField(R.string.music_composer, it) }
                meta.writer.tag()?.let { DetailField(R.string.music_writer, it) }
                DetailField(R.string.dialog_mime, mime ?: "—")
                DetailField(R.string.dialog_path, file?.path ?: track.requestMetadata.mediaUri?.toString() ?: "—")
            }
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
internal fun DetailField(label: Int, value: CharSequence) {
    if (value.isBlank()) return
    Text(stringResource(label), Modifier.padding(top = 10.dp), fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value.toString(), Modifier.padding(bottom = 10.dp), fontSize = 17.sp, fontWeight = FontWeight.Medium)
    DividerLine()
}
