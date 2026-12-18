package com.vidalwannabe.cicada.ui.compose

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import com.vidalwannabe.cicada.logic.appPreferences
import com.vidalwannabe.cicada.core.catalog.ONLINE_METADATA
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
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.ui.MainActivity
import com.vidalwannabe.cicada.ui.compose.library.LibraryHost
import com.vidalwannabe.cicada.ui.compose.library.LibraryData
import com.vidalwannabe.cicada.ui.compose.library.homeFeed
import com.vidalwannabe.cicada.ui.compose.library.LocalPlayerInset
import com.vidalwannabe.cicada.ui.compose.player.PlayerHost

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
        surfaceTint = androidx.compose.ui.graphics.Color.Transparent
    )
    MaterialTheme(colorScheme = scheme, typography = musicTypography) {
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
        MusicEmpty(R.drawable.tab_library, stringResource(R.string.library_no_access),
            Modifier.safeDrawingPadding(), stringResource(R.string.library_permission)) {
            MusicTextButton(R.string.library_permission_button, bold = true) {
                activity.startActivity(android.content.Intent(
                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.fromParts("package", activity.packageName, null)))
            }
        }
        return@CicadaTheme
    }
    val showLibrary = !settings && indexing == null

    fun navigateTrack(target: TrackDestination, fromPlayer: Boolean) {
        if (fromPlayer) collapseRequest++
        destination = target
    }

    BackHandler(enabled = showLibrary && tab != 0) { tab = 0 }
    val prefs = remember(activity) { activity.appPreferences() }
    val online by preferenceValue(prefs, ONLINE_METADATA) { prefs.getBoolean(ONLINE_METADATA, true) }
    val backdrop = rememberGraphicsLayer()
    CompositionLocalProvider(LocalTrackMenu provides menu, LocalCatalogEnabled provides online,
        LocalBackdrop provides backdrop) {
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
                Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).recordBackdrop(backdrop)) {
                    CompositionLocalProvider(LocalPlayerInset provides playerInset) {
                        // Keep rankings and the ListenBrainz observer alive across tab changes.
                        val feed = remember(activity) { LibraryData(activity) }.homeFeed()
                        Crossfade(tab, animationSpec = tween(130, easing = MusicEase), label = "Tab") { page ->
                            tabStates.SaveableStateProvider(page) {
                                LibraryHost(
                                    activity = activity,
                                    feed = feed,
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

internal val tabs = listOf(
    R.string.home to R.drawable.tab_home,
    R.string.tab_new to R.drawable.tab_browse,
    R.string.tab_radio to R.drawable.tab_radio,
    R.string.library to R.drawable.tab_library,
    R.string.search to R.drawable.tab_search
)

@Composable
private fun BottomNavigation(tab: Int, select: (Int) -> Unit) {
    Box(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .height(dimensionResource(R.dimen.bottom_sheet_height)).selectableGroup()) {
            tabs.forEachIndexed { index, (title, icon) ->
                val active = index == tab
                val color by animateColorAsState(if (active) MaterialTheme.colorScheme.primary
                    else colorResource(R.color.contrast_colorOnSurfaceFainted), tween(155), label = "Tab tint")
                val source = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                val pressed by source.collectIsPressedAsState()
                val scale by animateFloatAsState(when {
                    pressed -> .86f
                    active -> 1.055f
                    else -> 1f
                }, spring(.68f, 550f), label = "Tab press")
                Column(
                    Modifier.weight(1f).fillMaxHeight().selectable(active, interactionSource = source,
                        indication = null, role = Role.Tab, onClick = { select(index) }),
                    verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(painterResource(icon), null, Modifier.size(30.dp).graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }, tint = color)
                    Text(stringResource(title), color = color, style = musicTypography.labelSmall,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun Indexing(percent: Int) {
    val progress by androidx.compose.animation.core.animateFloatAsState(
        percent.coerceIn(0, 100) / 100f, tween(250), label = "Indexing")
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding().padding(horizontal = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Image(drawablePainter(R.mipmap.ic_launcher), null, Modifier.size(82.dp).clip(RoundedCornerShape(19.dp)))
            Text(when (percent) {
                0 -> stringResource(R.string.indexing_library)
                100 -> stringResource(R.string.indexing_finishing)
                else -> stringResource(R.string.indexing_percent, percent)
            }, Modifier.padding(vertical = 20.dp), textAlign = TextAlign.Center, style = musicTypography.titleMedium)
            Box(Modifier.size(225.dp, 4.dp).clip(RoundedCornerShape(2.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(progress).background(MaterialTheme.colorScheme.primary))
            }
        }
    }
}
