@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.vidalwannabe.cicada.ui.compose.library

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Parcelable
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.ui.compose.*
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils.Playlist
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils.Date
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils.Genre
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils.Artist
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils.Album
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils.Item
import com.vidalwannabe.cicada.ui.MainActivity
import com.vidalwannabe.cicada.ui.compose.NavigationPages
import com.vidalwannabe.cicada.ui.compose.TrackDestination

// Reserve room after the last item while allowing artwork and rows to pass behind the player.
internal val LocalPlayerInset = compositionLocalOf { 0.dp }

internal enum class Page(val categoryTitle: Int? = null) {
    ALBUM, ARTIST, ALBUM_ARTIST, GENRE, DATE, PLAYLIST, DETAILS, FAVORITES, RECENT,
    MOODS, DECADES, SMART(R.string.smart_playlists), SMART_LIST, REPLAY(R.string.replay_title),
    PLAYLISTS(R.string.category_playlists),
    ARTISTS(R.string.category_artists),
    ALBUMS(R.string.category_albums),
    SONGS(R.string.category_songs),
    GENRES(R.string.category_genres),
    YEARS(R.string.category_dates),
    FILESYSTEM(R.string.filesystem),
    FOLDERS(R.string.folders),
    ALBUM_ARTISTS(R.string.library_album_artists),
    FAVORITE_ARTISTS(R.string.music_favorite_artists),
    FAVORITE_ALBUMS(R.string.library_favorite_albums),
    FAVORITE_PLAYLISTS(R.string.home_playlists),
    RECENTLY_ADDED(R.string.recently_added)
}

// Store keys, never library contents or positions. Re-resolve after indexing and refresh.
@Parcelize
internal data class Route(val page: Page, val id: String? = null, val title: String? = null) : Parcelable

internal fun Item.route(albumArtist: Boolean = false) = Route(
    when (this) {
        is Album -> Page.ALBUM
        is Artist -> if (albumArtist) Page.ALBUM_ARTIST else Page.ARTIST
        is Genre -> Page.GENRE
        is Date -> Page.DATE
        is Playlist -> Page.PLAYLIST
        else -> error("Unsupported library item")
    }, id?.toString(), title
)

internal open class LibraryData(val activity: MainActivity) {
    val library get() = activity.libraryViewModel
}

internal class LibraryActions(
    activity: MainActivity,
    val open: (Route) -> Unit,
    val onTrackAction: (MediaItem) -> Unit
) : LibraryData(activity) {
    val playback get() = activity.playback

    fun openArtist(name: String) {
        val artist = library.index.artists[name.lowercase()]
        val match = artist ?: library.index.albumArtists[name.lowercase()]
        match?.let { open(it.route(albumArtist = artist == null)) }
    }

    fun navigate(target: TrackDestination) {
        val trackId = target.track.mediaId
        if (target.action == R.id.details) {
            open(Route(Page.DETAILS, trackId))
            return
        }
        val name = target.name?.lowercase()
        val index = library.index
        val group = when (target.action) {
            R.id.artist -> index.artists[name]
            R.id.genres -> index.genres[name]
            R.id.album -> index.tracks[trackId]?.let(index::album)
            else -> null
        }
        group?.let { open(it.route()) }
    }
}

@Composable
internal fun LibraryHost(
    activity: MainActivity,
    feed: HomeFeed,
    tab: Int,
    tabRequest: Int,
    backEnabled: Boolean,
    onSettings: () -> Unit,
    onTrackAction: (MediaItem) -> Unit,
    destination: TrackDestination?,
    onDestinationConsumed: () -> Unit
) = key(tab) {
    val states = rememberSaveableStateHolder()
    var stack by rememberSaveable { mutableStateOf<List<Route>>(emptyList()) }
    var handledRequest by rememberSaveable { mutableIntStateOf(tabRequest) }
    var rootKey by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(tabRequest) {
        if (handledRequest != tabRequest) {
            handledRequest = tabRequest
            if (stack.isEmpty()) rootKey++ else {
                stack.indices.forEach { states.removeState(stack.take(it + 1).toString()) }
                stack = emptyList()
            }
        }
    }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val currentTrackAction by rememberUpdatedState(onTrackAction)
    val actions = remember(activity) {
        LibraryActions(activity, { route ->
            if (stack.lastOrNull() != route) stack = stack + route
        }, { currentTrackAction(it) })
    }
    val back = {
        if (stack.isNotEmpty()) {
            states.removeState(stack.toString())
            stack = stack.dropLast(1)
        }
    }
    BackHandler(backEnabled && stack.isNotEmpty()) { back() }
    LaunchedEffect(destination) {
        if (destination != null) {
            actions.navigate(destination)
            onDestinationConsumed()
        }
    }
    Box(Modifier.fillMaxSize().background(colorResource(R.color.contrast_colorBackground))
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
        NavigationPages(stack, { it.size }) { path ->
            states.SaveableStateProvider(path.toString()) {
                actions.SelectionHost(backEnabled && path == stack) {
                    val route = path.lastOrNull()
                    if (route != null) CompositionLocalProvider(LocalBackLabel provides previousTitle(path, tab)) {
                        if (route.page == Page.MOODS || route.page == Page.DECADES) {
                            actions.StationBrowser(feed.recommendations, route.page == Page.MOODS, back)
                        } else if (route.page == Page.RECENTLY_ADDED) {
                            LibraryPage(stringResource(R.string.recently_added), back) {
                                actions.AddedAlbums(feed.recentlyAdded)
                            }
                        } else if (route.page == Page.RECENT) {
                            LibraryPage(stringResource(R.string.home_recently_played), back) {
                                actions.Recent(feed)
                            }
                        } else if (route.page.categoryTitle != null && route.page != Page.SMART && route.page != Page.REPLAY) {
                            actions.CategoryPage(route.page, back, backEnabled && path == stack)
                        } else {
                            CompositionLocalProvider(
                                LocalRecommendations provides feed.recommendations,
                                LocalSystemBarOverrides provides LocalSystemBarOverrides.current
                                    .takeIf { backEnabled && path == stack }
                            ) {
                                actions.DetailPage(route, back)
                            }
                        }
                    } else key(rootKey) {
                        val title = tabs[tab].first
                        val general: @Composable RowScope.() -> Unit = {
                            GeneralMenu(activity, onSettings) { message ->
                                scope.launch {
                                    snackbar.showSnackbar(message, activity.getString(R.string.dismiss),
                                        duration = SnackbarDuration.Long)
                                }
                            }
                        }
                        if (tab == 3) actions.Collection(feed.recentlyAdded, backEnabled && path == stack, general)
                        else if (tab == 4) actions.Search(backEnabled && path == stack, general)
                        else LibraryPage(stringResource(title), actions = general) {
                            when (tab) {
                                0 -> actions.Home(feed)
                                1 -> actions.NewMusic(feed)
                                2 -> actions.Radio(feed)
                            }
                        }
                    }
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = LocalPlayerInset.current)) { data ->
            Snackbar(data,
                containerColor = colorResource(R.color.contrast_colorBackgroundElevated),
                contentColor = colorResource(R.color.contrast_colorOnSurface),
                actionColor = colorResource(R.color.contrast_themeColor))
        }
    }
}

@Composable
private fun previousTitle(path: List<Route>, tab: Int): String {
    val parent = path.getOrNull(path.size - 2) ?: return stringResource(tabs[tab].first)
    parent.title?.takeIf { it.isNotBlank() }?.let { return it }
    return stringResource(parent.page.categoryTitle ?: when (parent.page) {
        Page.RECENT -> R.string.home_recently_played
        Page.MOODS -> R.string.category_moods
        Page.DECADES -> R.string.category_decades
        Page.FAVORITES -> R.string.home_favorites_playlist
        Page.DETAILS -> R.string.details
        else -> tabs[tab].first
    })
}

@Composable
internal fun LibraryPage(
    title: String,
    back: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    compact: Boolean = false,
    hideTitle: Boolean = false,
    backLabel: String? = LocalBackLabel.current,
    content: @Composable () -> Unit
) {
    val behavior = if (compact || androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 500) null else TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val layer = rememberGraphicsLayer()
    val selection = LocalSongSelection.current
    val modifier = Modifier.fillMaxSize()
    Scaffold(
        modifier = behavior?.let { modifier.nestedScroll(it.nestedScrollConnection) } ?: modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (selection.active) Surface { SelectionHeader(selection) }
            else Box(if (hideTitle) Modifier.statusBarsPadding() else Modifier) {
                androidx.compose.animation.AnimatedVisibility(!hideTitle,
                    enter = androidx.compose.animation.expandVertically(
                        androidx.compose.animation.core.tween(210, easing = MusicEase)),
                    exit = androidx.compose.animation.shrinkVertically(
                        androidx.compose.animation.core.tween(175, easing = MusicEase))) {
                    MusicHeader(title, back, behavior, backLabel = backLabel, layer = layer, actions = actions)
                }
            }
        }
    ) { padding ->
        CompositionLocalProvider(LocalHeaderInset provides padding.calculateTopPadding()) {
            Column(Modifier.fillMaxSize().recordBackdrop(layer)) { content() }
        }
    }
}

@Composable
private fun GeneralMenu(
    activity: MainActivity,
    onSettings: () -> Unit,
    onMessage: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        MusicIconButton(R.drawable.ic_profile, R.string.library_more, diameter = 36.dp,
            glyph = 36.dp, background = androidx.compose.ui.graphics.Color.Transparent) { expanded = true }
        CicadaMenu(expanded, { expanded = false }) {
            MenuAction({ Text(stringResource(R.string.home_menu_refresh)) }, icon = R.drawable.ic_refresh, onClick = {
                expanded = false
                activity.updateLibrary {
                    onMessage(activity.getString(R.string.refreshed_songs,
                        activity.libraryViewModel.mediaItemList.value.orEmpty().size.toString()))
                }
            })
            MenuAction({ Text(stringResource(R.string.home_menu_equalizer)) }, icon = R.drawable.ic_equalizer, onClick = {
                expanded = false
                val intent = Intent(android.media.audiofx.AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL)
                    .putExtra(android.media.audiofx.AudioEffect.EXTRA_PACKAGE_NAME, activity.packageName)
                    .putExtra(android.media.audiofx.AudioEffect.EXTRA_CONTENT_TYPE, android.media.audiofx.AudioEffect.CONTENT_TYPE_MUSIC)
                try {
                    activity.startingActivity.launch(intent)
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(activity, R.string.equalizer_not_found, Toast.LENGTH_LONG).show()
                }
            }, showDivider = false)
            DividerLine()
            MenuAction({ Text(stringResource(R.string.home_menu_settings)) }, icon = R.drawable.ic_settings, onClick = {
                expanded = false
                onSettings()
            }, showDivider = false)
        }
    }
}
