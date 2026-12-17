package org.akanework.gramophone.ui.compose

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.akanework.gramophone.R
import org.akanework.gramophone.ui.MainActivity
import org.akanework.gramophone.ui.compose.library.LibraryHost
import org.akanework.gramophone.ui.compose.library.LocalPlayerInset
import org.akanework.gramophone.ui.compose.player.PlayerHost

@Composable
internal fun CicadaTheme(content: @Composable () -> Unit) {
    val base = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    val background = colorResource(R.color.contrast_colorBackground)
    val foreground = colorResource(R.color.contrast_colorOnSurface)
    val scheme = base.copy(
        background = background,
        onBackground = foreground,
        surface = background,
        onSurface = foreground,
        primary = colorResource(R.color.contrast_themeColor),
        onPrimary = colorResource(R.color.contrast_colorBackgroundFixed),
        secondary = colorResource(R.color.md_theme_secondary),
        surfaceVariant = colorResource(R.color.contrast_colorBackgroundElevated),
        secondaryContainer = colorResource(R.color.contrast_themeColor).copy(alpha = .16f),
        onSecondaryContainer = colorResource(R.color.contrast_themeColor),
        surfaceContainerHighest = colorResource(R.color.contrast_colorBackgroundContainer),
        surfaceContainer = colorResource(R.color.contrast_colorBackgroundElevated),
        surfaceContainerHigh = colorResource(R.color.contrast_colorBackgroundContainer),
        onSurfaceVariant = colorResource(R.color.contrast_colorOnSurfaceSecondary),
        outlineVariant = colorResource(R.color.contrast_colorBackgroundContainer),
        surfaceTint = colorResource(R.color.md_theme_primary)
    )
    MaterialTheme(colorScheme = scheme) {
        Surface(Modifier.fillMaxSize(), content = content)
    }
}

@Composable
internal fun CicadaApp(activity: MainActivity) = CicadaTheme {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabStates = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    var tabRequests by rememberSaveable { mutableStateOf(IntArray(tabs.size)) }
    var settings by rememberSaveable { mutableStateOf(false) }
    var destination by remember { mutableStateOf<TrackDestination?>(null) }
    var collapseRequest by rememberSaveable { mutableIntStateOf(0) }
    val menu = remember { TrackMenuState() }
    val indexing = activity.libraryViewModel.indexing.observeValue()
    if (activity.needsAudioAccess) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(painterResource(R.drawable.tab_library), null, Modifier.size(56.dp), MaterialTheme.colorScheme.primary)
            Text(stringResource(R.string.library_permission), Modifier.padding(vertical = 20.dp),
                textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
            Button(onClick = {
                activity.startActivity(android.content.Intent(
                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.fromParts("package", activity.packageName, null)))
            }) { Text(stringResource(R.string.library_permission_button)) }
        }
        return@CicadaTheme
    }
    val showLibrary = !settings && indexing == null

    fun navigateTrack(target: TrackDestination, fromPlayer: Boolean) {
        if (fromPlayer) collapseRequest++
        destination = target
    }

    BackHandler(enabled = showLibrary && tab != 0) { tab = 0 }
    CompositionLocalProvider(LocalTrackMenu provides menu) {
        Box(Modifier.fillMaxSize()) {
            PlayerHost(
                activity = activity,
                visible = indexing == null,
                bottomBar = {
                    BottomNavigation(tab) { selected ->
                        destination = null
                        menu.dismiss()
                        if (tab == selected) {
                            tabRequests = tabRequests.copyOf().also { it[tab]++ }
                        } else tab = selected
                    }
                },
                onTrackAction = { menu.show(it, fromPlayer = true) },
                onArtistAction = { item, name ->
                    navigateTrack(TrackDestination(R.id.artist, item, name), fromPlayer = true)
                },
                collapseRequest = collapseRequest
            ) { padding, playerInset, backEnabled ->
                Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
                    CompositionLocalProvider(LocalPlayerInset provides playerInset) {
                        Crossfade(tab, animationSpec = tween(150), label = "Tab") { page ->
                            tabStates.SaveableStateProvider(page) {
                                LibraryHost(
                                    activity = activity,
                                    tab = page,
                                    tabRequest = tabRequests[page],
                                    backEnabled = backEnabled && showLibrary && page == tab,
                                    onSettings = { settings = true },
                                    onTrackAction = { menu.show(it, fromPlayer = false) },
                                    destination = destination.takeIf { tab == page },
                                    onDestinationConsumed = { destination = null }
                                )
                            }
                        }
                    }
                }
            }
            TrackMenu(activity, menu, ::navigateTrack)
            AnimatedVisibility(
                visible = settings,
                enter = slideInHorizontally(pageMotion) { it },
                exit = slideOutHorizontally(pageMotion) { it }
            ) {
                Box(Modifier.fillMaxSize().pageEdge()) {
                    Settings(activity, settings) { settings = false }
                }
            }
            if (indexing != null) Indexing(indexing)
        }
    }
}

private val tabs = listOf(
    R.string.home to R.drawable.tab_home,
    R.string.category_playlists to R.drawable.tab_playlists,
    R.string.library to R.drawable.tab_library,
    R.string.search to R.drawable.tab_search
)

@Composable
private fun BottomNavigation(tab: Int, select: (Int) -> Unit) {
    Box(
        Modifier.fillMaxWidth()
            .background(colorResource(R.color.contrast_colorBackgroundBottomNav))
            .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
    ) {
        HorizontalDivider(thickness = 0.5.dp, color = colorResource(R.color.contrast_colorBackgroundContainer))
        Row(Modifier.fillMaxWidth().height(dimensionResource(R.dimen.bottom_sheet_height)).selectableGroup()) {
            tabs.forEachIndexed { index, (title, icon) ->
                val selected = index == tab
                val color = if (selected) MaterialTheme.colorScheme.primary
                    else colorResource(R.color.contrast_colorOnSurfaceFainted)
                Column(
                    Modifier.weight(1f).fillMaxHeight()
                        .selectable(selected, role = Role.Tab, onClick = { select(index) }),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(painterResource(icon), null, Modifier.size(26.dp), tint = color)
                    Text(
                        stringResource(title), color = color, fontSize = 11.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                        lineHeight = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun Indexing(percent: Int) {
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.safeDrawingPadding().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(drawablePainter(R.mipmap.ic_launcher), null, Modifier.size(80.dp))
            Text(
                when (percent) {
                    0 -> stringResource(R.string.indexing_library)
                    100 -> stringResource(R.string.indexing_finishing)
                    else -> stringResource(R.string.indexing_percent, percent)
                },
                Modifier.padding(top = 24.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium
            )
            LinearProgressIndicator(
                progress = { percent / 100f },
                modifier = Modifier.padding(top = 16.dp).size(240.dp, 6.dp),
                color = colorResource(R.color.md_theme_primary)
            )
        }
    }
}
