@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package org.akanework.gramophone.ui.compose.library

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
import org.akanework.gramophone.R
import org.akanework.gramophone.ui.compose.CicadaMenu
import org.akanework.gramophone.ui.compose.MenuAction
import org.akanework.gramophone.logic.utils.MediaStoreUtils.Playlist
import org.akanework.gramophone.logic.utils.MediaStoreUtils.Date
import org.akanework.gramophone.logic.utils.MediaStoreUtils.Genre
import org.akanework.gramophone.logic.utils.MediaStoreUtils.Artist
import org.akanework.gramophone.logic.utils.MediaStoreUtils.Album
import org.akanework.gramophone.logic.utils.MediaStoreUtils.Item
import org.akanework.gramophone.ui.MainActivity
import org.akanework.gramophone.ui.compose.NavigationPages
import org.akanework.gramophone.ui.compose.TrackDestination

// Reserve room after the last item while allowing artwork and rows to pass behind the player.
internal val LocalPlayerInset = compositionLocalOf { 0.dp }

internal enum class Page(val categoryTitle: Int? = null) {
    ALBUM, ARTIST, ALBUM_ARTIST, GENRE, DATE, PLAYLIST, DETAILS, FAVORITES,
    PLAYLISTS(R.string.category_playlists),
    ARTISTS(R.string.category_artists),
    ALBUMS(R.string.category_albums),
    SONGS(R.string.category_songs),
    GENRES(R.string.category_genres),
    YEARS(R.string.category_dates),
    FILESYSTEM(R.string.filesystem),
    FOLDERS(R.string.folders)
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

internal class LibraryActions(
    val activity: MainActivity,
    val open: (Route) -> Unit,
    val onTrackAction: (MediaItem) -> Unit
) {
    val library get() = activity.libraryViewModel
    val playback get() = activity.playback

    fun openArtist(name: String) {
        val artist = library.artistItemList.value?.firstOrNull { it.title.equals(name, true) }
        val match = artist ?: library.albumArtistItemList.value?.firstOrNull { it.title.equals(name, true) }
        match?.let { open(it.route(albumArtist = artist == null)) }
    }

    fun navigate(target: TrackDestination) {
        val trackId = target.track.mediaId
        if (target.action == R.id.details) {
            open(Route(Page.DETAILS, trackId))
            return
        }
        val groups = when (target.action) {
            R.id.artist -> library.artistItemList.value
            R.id.genres -> library.genreItemList.value
            R.id.album -> library.albumItemList.value
            else -> null
        }
        groups?.firstOrNull { item ->
            (target.name == null || item.title.equals(target.name, true)) &&
                item.songList.any { it.mediaId == trackId }
        }?.let { open(it.route()) }
    }
}

@Composable
internal fun LibraryHost(
    activity: MainActivity,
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
        // Keep the background ranking work alive while a child page is visible.
        val feed = if (tab == 0) actions.homeFeed() else null
        NavigationPages(stack, { it.size }) { path ->
            states.SaveableStateProvider(path.toString()) {
                actions.SelectionHost(backEnabled && path == stack) {
                    val route = path.lastOrNull()
                    if (route != null) {
                        if (route.page.categoryTitle != null) {
                            actions.CategoryPage(route.page, back, backEnabled && path == stack)
                        } else {
                            actions.DetailPage(route, back)
                        }
                    } else key(rootKey) {
                        val title = listOf(R.string.home, R.string.category_playlists, R.string.library, R.string.search)[tab]
                        LibraryPage(stringResource(title), actions = {
                            GeneralMenu(activity, onSettings, onCategory = { actions.open(Route(it)) }) { message ->
                                scope.launch {
                                    snackbar.showSnackbar(message, activity.getString(R.string.dismiss),
                                        duration = SnackbarDuration.Long)
                                }
                            }
                        }) {
                            when (tab) {
                                0 -> actions.Home(requireNotNull(feed))
                                1 -> actions.CategoryBrowser(Page.PLAYLISTS)
                                2 -> actions.Collection()
                                3 -> actions.Search()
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
internal fun LibraryPage(
    title: String,
    back: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    compact: Boolean = false,
    content: @Composable () -> Unit
) {
    val behavior = if (compact || androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 500) null else TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val modifier = Modifier.fillMaxSize()
    Column(behavior?.let { modifier.nestedScroll(it.nestedScrollConnection) } ?: modifier) {
        val selection = LocalSongSelection.current
        if (selection.active) SelectionHeader(selection) else LibraryToolbar(title, back, behavior, actions)
        content()
    }
}

@Composable
internal fun LibraryToolbar(
    title: String,
    onBack: (() -> Unit)?,
    behavior: TopAppBarScrollBehavior?,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val background = colorResource(R.color.contrast_colorBackground)
    val colors = TopAppBarDefaults.topAppBarColors(
        containerColor = background,
        scrolledContainerColor = background,
        titleContentColor = colorResource(R.color.contrast_colorOnSurface),
        navigationIconContentColor = colorResource(R.color.contrast_themeColor),
        actionIconContentColor = colorResource(R.color.contrast_themeColor)
    )
    val navigation: @Composable () -> Unit = {
        if (onBack != null) IconButton(onClick = onBack, modifier = Modifier.padding(start = PageMargin - 16.dp)) {
            Icon(painterResource(R.drawable.ic_back_chevron),
                stringResource(R.string.navigate_back), Modifier.size(24.dp))
        }
    }
    val trailing: @Composable RowScope.() -> Unit = {
        Row(Modifier.padding(end = PageMargin - 16.dp), content = actions)
    }
    val topInset = WindowInsets.safeDrawing.only(WindowInsetsSides.Top)
    if (behavior == null) {
        CenterAlignedTopAppBar(title = {
            androidx.compose.animation.Crossfade(title, animationSpec = androidx.compose.animation.core.tween(180),
                label = "Toolbar title") { label ->
                Text(label, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
                    overflow = TextOverflow.Ellipsis)
            }
        }, navigationIcon = navigation, actions = trailing, colors = colors, windowInsets = topInset)
    } else {
        val typography = MaterialTheme.typography
        MaterialTheme(typography = typography.copy(
            headlineMedium = typography.headlineMedium.copy(
                fontSize = 34.sp, lineHeight = 41.sp, fontWeight = FontWeight.Bold
            ),
            titleLarge = typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        )) {
            LargeTopAppBar(
                title = {
                    Text(title, Modifier.padding(start = PageMargin - 16.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                navigationIcon = navigation,
                actions = trailing,
                colors = colors,
                expandedHeight = 112.dp,
                windowInsets = topInset,
                scrollBehavior = behavior
            )
        }
    }
}

@Composable
private fun GeneralMenu(
    activity: MainActivity,
    onSettings: () -> Unit,
    onCategory: (Page) -> Unit,
    onMessage: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(painterResource(R.drawable.ic_ellipsis),
                stringResource(R.string.player_more), Modifier.size(30.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = .12f),
                        androidx.compose.foundation.shape.CircleShape).padding(5.dp))
        }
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
            })
            DividerLine()
            listOf(Page.YEARS to R.drawable.ic_calendar, Page.FILESYSTEM to R.drawable.ic_collections_bookmark,
                Page.FOLDERS to R.drawable.ic_folder).forEach { (page, icon) ->
                MenuAction({ Text(stringResource(requireNotNull(page.categoryTitle))) }, icon = icon, onClick = {
                    expanded = false
                    onCategory(page)
                })
            }
            DividerLine()
            MenuAction({ Text(stringResource(R.string.home_menu_settings)) }, icon = R.drawable.ic_settings, onClick = {
                expanded = false
                onSettings()
            })
        }
    }
}
