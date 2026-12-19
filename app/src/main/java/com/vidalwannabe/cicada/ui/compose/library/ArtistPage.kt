@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.appPreferences
import com.vidalwannabe.cicada.logic.utils.Note
import com.vidalwannabe.cicada.logic.utils.PlayCounts
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.*
import com.vidalwannabe.cicada.designsystem.layouts.PageMargin
import com.vidalwannabe.cicada.designsystem.layouts.Layout
import com.vidalwannabe.cicada.designsystem.interaction.LocalSystemBarOverrides
import com.vidalwannabe.cicada.designsystem.navigation.ToolbarHeight
import com.vidalwannabe.cicada.designsystem.navigation.MusicHeader
import com.vidalwannabe.cicada.designsystem.effects.recordBackdrop
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.menus.CicadaMenu
import com.vidalwannabe.cicada.designsystem.components.menus.MenuAction
import com.vidalwannabe.cicada.designsystem.components.menus.MenuExpandHeader
import com.vidalwannabe.cicada.designsystem.components.menus.MenuGroupDivider
import com.vidalwannabe.cicada.designsystem.components.menus.MenuPreview
import com.vidalwannabe.cicada.designsystem.components.menus.MenuSortChoice
import com.vidalwannabe.cicada.designsystem.components.rows.ShelfHeading
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicIconButton
import com.vidalwannabe.cicada.designsystem.components.artwork.Artwork

internal const val STARRED_ARTISTS = "starred_artists"

@Composable
internal fun LibraryActions.starredArtists(): Set<String> {
    val prefs = remember(activity) { activity.appPreferences() }
    return preferenceValue(prefs, STARRED_ARTISTS) { prefs.getStringSet(STARRED_ARTISTS, null).orEmpty().toSet() }.value
}

@Composable
internal fun LibraryActions.ArtistPage(artist: Store.Artist, back: () -> Unit) {
    val name = artist.label()
    val nameKey = name.lowercase()
    val favorites = starredArtists()
    val saved = nameKey in favorites
    val counts = remember(artist) { PlayCounts.preferences(activity).all }
    val songs = remember(artist) { artist.songList.sortedByDescending { counts[it.mediaId] as? Int ?: 0 } }
    val titles = linkedMapOf(
        "album" to R.string.category_albums, "single" to R.string.category_singles,
        "compilation" to R.string.category_compilations, "ep" to R.string.category_eps,
        "live" to R.string.category_live, "soundtrack" to R.string.category_soundtracks
    )
    var albumSort by rememberSaveable(artist.id, nameKey) { mutableStateOf(ArtistAlbumSort.RELEASE_DATE) }
    var albumSortAsc by rememberSaveable(artist.id, nameKey) { mutableStateOf(false) }
    val releases = remember(artist, albumSort, albumSortAsc) {
        artist.albumList.distinct().groupBy { album ->
            album.songList.firstNotNullOfOrNull { it.mediaMetadata.extras?.getString("ReleaseType") } ?: "album"
        }.mapValues { (_, albums) -> sortArtistAlbums(albums, albumSort, albumSortAsc) }
    }

    val related = relatedMusic(songs)
    val latest = remember(releases) {
        releases.values.mapNotNull { it.firstOrNull() }.filter { it.albumYear != null }
            .maxByOrNull { album -> album.songList.firstNotNullOfOrNull { it.mediaMetadata.extras?.getString("ReleaseDate") }
                ?: album.albumYear.toString() }
    }
    val guestAlbums = remember(artist, library.index) {
        val own = artist.albumList.mapTo(hashSetOf()) { it.id }
        songs.asSequence().mapNotNull(library.index::album).filter { it.id !in own }.distinctBy { it.id }.take(16).toList()
    }
    val bio = embeddedNote(songs, Note.ARTIST)
    val info = catalogInfo(artist.portrait().catalog)
    val list = rememberLazyListState()
    val parallax = android.animation.ValueAnimator.areAnimatorsEnabled()
    val header = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + ToolbarHeight
    val titlePadding = 17.dp
    val limit = with(LocalDensity.current) { (header + titlePadding).roundToPx() }
    val fade = with(LocalDensity.current) { 24.dp.toPx() }
    var titleHeight by remember { mutableIntStateOf(0) }
    // Measure the whole row so a multi-line artist name also clears the toolbar.
    val titleAlpha = remember(list, limit, fade) {
        derivedStateOf {
            val first = list.layoutInfo.visibleItemsInfo.firstOrNull()
            when {
                first == null -> 1f
                first.index > 0 -> 0f
                else -> ((first.offset + first.size - titleHeight - limit) / fade).coerceIn(0f, 1f)
            }
        }
    }
    val collapsed by remember(titleAlpha) { derivedStateOf { titleAlpha.value <= .25f } }
    val layer = rememberGraphicsLayer()
    val tint by animateColorAsState(if (collapsed) MaterialTheme.colorScheme.primary else Color.White,
        label = "Artist actions")
    val circle by animateColorAsState(if (collapsed) CicadaColors.control
        else Color.Black.copy(.32f), label = "Artist button surface")
    val selection = LocalSongSelection.current
    val darkStatus = !collapsed && !selection.active
    val overrides = LocalSystemBarOverrides.current
    if (darkStatus && overrides != null) {
        DisposableEffect(overrides) {
            val owner = Any()
            overrides.darkArtistOwner = owner
            onDispose {
                if (overrides.darkArtistOwner === owner) overrides.darkArtistOwner = null
            }
        }
    }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize().recordBackdrop(layer).aboutFooter(list), state = list, contentPadding = PaddingValues(bottom = LocalPlayerInset.current + 16.dp)) {
            item("portrait") {
                BoxWithConstraints(Modifier.fillMaxWidth().clipToBounds()) {
                    val height = (maxWidth * 1.03f).coerceAtMost(480.dp)
                    Box(Modifier.fillMaxWidth().height(height)) {
                        Artwork(artist.portrait(), Modifier.matchParentSize().graphicsLayer {
                            translationY = if (parallax && list.firstVisibleItemIndex == 0) list.firstVisibleItemScrollOffset * .32f else 0f
                        }, fallback = R.drawable.ic_default_cover_artist)
                        Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                            0f to Color.Black.copy(.42f), .31f to Color.Transparent, .59f to Color.Transparent,
                            1f to Color.Black.copy(.65f))))
                        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                            .padding(horizontal = PageMargin, vertical = titlePadding)
                            .onSizeChanged { titleHeight = it.height }
                            .graphicsLayer { alpha = titleAlpha.value }, verticalAlignment = Alignment.CenterVertically) {
                            Text(name, Modifier.weight(1f).padding(end = 8.dp), color = Color.White,
                                style = musicTypography.headlineLarge, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            Icon(painterResource(R.drawable.ic_play_circle), stringResource(R.string.player_play),
                                Modifier.size(52.dp).musicTap(enabled = !collapsed && songs.isNotEmpty(), scale = .88f) {
                                    playback.playAll(songs, shuffle = false)
                                }, Color.White)
                        }
                    }
                }
            }
            if (latest != null && artist.albumList.size > 1) item {
                ShelfHeading(stringResource(R.string.artist_latest))
                GroupRow(latest, Layout.LIST, showDivider = false)
            }
            homeSection(R.string.home_top_songs, songs.isNotEmpty()) {
                TrackShelf(songs, artistPage = true)
            }
            (titles.keys + releases.keys.sorted()).forEach { type ->
                releases[type]?.let { albums ->
                    item(key = type) {
                        ShelfHeading(titles[type]?.let { stringResource(it) } ?: type.replaceFirstChar { it.titlecase() })
                        HomeAlbumShelf(albums)
                    }
                }
            }
            homeSection(R.string.artist_appears, guestAlbums.isNotEmpty()) { HomeAlbumShelf(guestAlbums) }
            homeSection(R.string.artist_similar, related.artists.isNotEmpty()) {
                ArtistShelf(related.artists)
            }
            if (info != null || bio != null) item(key = ABOUT_SECTION) {
                Spacer(Modifier.height(24.dp))
                AboutSection(name, bio ?: info?.description, bio == null) {
                    info?.country?.let { DetailField(R.string.catalog_artist_from, it) }
                    info?.year?.let { DetailField(R.string.catalog_artist_since, it.toString()) }
                    info?.genre?.let { DetailField(R.string.dialog_genre, it) }
                }
            }
        }
        if (selection.active) Surface { SelectionHeader(selection) }
        else {
            var menu by remember { mutableStateOf(false) }
            val actions: @Composable RowScope.() -> Unit = {
                MusicIconButton(if (saved) R.drawable.ic_star_filled else R.drawable.ic_star,
                    if (saved) R.string.player_remove_artist else R.string.player_add_artist,
                    tint = tint, background = circle) {
                    val next = if (saved) favorites - nameKey else favorites + nameKey
                    activity.appPreferences().edit { putStringSet(STARRED_ARTISTS, next) }
                }
                Box {
                    var sortExpanded by remember { mutableStateOf(false) }
                    LaunchedEffect(menu) { if (!menu) sortExpanded = false }
                    MusicIconButton(R.drawable.ic_ellipsis, R.string.player_more, tint = tint, background = circle) { menu = true }
                    CicadaMenu(menu, { menu = false }) {
                        if (artist.albumList.size > 1) {
                            MenuExpandHeader(
                                label = stringResource(R.string.sort_by),
                                expanded = sortExpanded,
                                icon = R.drawable.ic_apple_sort,
                                onClick = { sortExpanded = !sortExpanded },
                                showDivider = sortExpanded
                            )
                            if (sortExpanded) {
                                val entries = ArtistAlbumSort.entries
                                entries.forEachIndexed { index, option ->
                                    val active = option == albumSort
                                    MenuSortChoice(
                                        label = stringResource(option.labelRes),
                                        selected = active,
                                        ascending = if (active) albumSortAsc else option.defaultAscending,
                                        showDivider = index < entries.lastIndex,
                                        onClick = {
                                            if (active) albumSortAsc = !albumSortAsc else {
                                                albumSort = option
                                                albumSortAsc = option.defaultAscending
                                            }
                                            sortExpanded = false
                                            menu = false
                                        }
                                    )
                                }
                            }
                            MenuGroupDivider()
                        }
                        MenuAction({ Text(stringResource(R.string.player_play)) }, {
                            menu = false
                            playback.playAll(songs, false)
                        }, songs.isNotEmpty(), R.drawable.ic_apple_play)
                        MenuAction({ Text(stringResource(R.string.shuffle)) }, {
                            menu = false
                            playback.playAll(songs, true)
                        }, songs.isNotEmpty(), R.drawable.ic_shuffle)
                        MenuAction({ Text(stringResource(R.string.play_next)) }, {
                            menu = false
                            playback.enqueueNext(songs)
                        }, songs.isNotEmpty(), R.drawable.ic_playlist_play)
                        MenuAction({ Text(stringResource(R.string.play_last)) }, {
                            menu = false
                            playback.enqueueLast(songs)
                        }, songs.isNotEmpty(), R.drawable.ic_playlist_play_last, showDivider = false)
                        MenuGroupDivider()
                        MenuAction({ Text(stringResource(R.string.radio_create)) }, {
                            menu = false
                            activity.playStation(songs, related = true)
                        }, songs.isNotEmpty(), R.drawable.ic_radio, showDivider = false)
                        MenuGroupDivider()
                        MenuAction({ Text(stringResource(R.string.home_menu_settings)) }, {
                            menu = false
                            openSettings()
                        }, icon = R.drawable.ic_settings, showDivider = false)
                    }
                }
            }
            if (collapsed) {
                MusicHeader(name, back, null, layer = layer, actions = actions)
            } else {
                Row(Modifier.fillMaxWidth().statusBarsPadding().height(ToolbarHeight).padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    MusicIconButton(R.drawable.ic_back_chevron, R.string.navigate_back,
                        tint = tint, background = circle, onClick = back)
                    Spacer(Modifier.weight(1f))
                    actions()
                }
            }
        }
    }
}

@Composable
internal fun LibraryActions.ArtistMenu(
    artist: Store.Artist,
    expanded: Boolean,
    onDismiss: () -> Unit
) {
    val name = artist.label()
    val nameKey = name.lowercase()
    val favorites = starredArtists()
    val saved = nameKey in favorites
    val songs = artist.songList
    val hasTracks = songs.isNotEmpty()
    CicadaMenu(expanded = expanded, onDismissRequest = onDismiss) {
        MenuPreview(artist.portrait(), name, null)
        MenuAction({ Text(stringResource(R.string.player_play)) }, {
            onDismiss()
            playback.playAll(songs, false)
        }, hasTracks, R.drawable.ic_apple_play)
        MenuAction({ Text(stringResource(R.string.shuffle)) }, {
            onDismiss()
            playback.playAll(songs, true)
        }, hasTracks, R.drawable.ic_shuffle)
        MenuAction({ Text(stringResource(R.string.play_next)) }, {
            onDismiss()
            playback.enqueueNext(songs)
        }, hasTracks, R.drawable.ic_playlist_play)
        MenuAction({ Text(stringResource(R.string.play_last)) }, {
            onDismiss()
            playback.enqueueLast(songs)
        }, hasTracks, R.drawable.ic_playlist_play_last, showDivider = false)
        MenuGroupDivider()
        MenuAction({ Text(stringResource(R.string.radio_create)) }, {
            onDismiss()
            activity.playStation(songs, related = true)
        }, hasTracks, R.drawable.ic_radio)
        MenuAction(
            { Text(stringResource(if (saved) R.string.menu_undo_favorite else R.string.menu_favorite)) },
            {
                onDismiss()
                val next = if (saved) favorites - nameKey else favorites + nameKey
                activity.appPreferences().edit { putStringSet(STARRED_ARTISTS, next) }
            },
            icon = if (saved) R.drawable.ic_star_slash else R.drawable.ic_star,
            showDivider = false
        )
    }
}
