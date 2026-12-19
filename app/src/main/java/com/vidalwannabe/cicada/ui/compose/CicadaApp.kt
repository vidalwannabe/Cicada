package com.vidalwannabe.cicada.ui.compose

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.res.stringResource
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.core.catalog.ONLINE_METADATA
import com.vidalwannabe.cicada.designsystem.components.artwork.LocalArtworkResolver
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicTextButton
import com.vidalwannabe.cicada.designsystem.components.indicators.MusicEmpty
import com.vidalwannabe.cicada.designsystem.components.sheets.SheetHost
import com.vidalwannabe.cicada.designsystem.effects.LocalBackdrop
import com.vidalwannabe.cicada.designsystem.effects.recordBackdrop
import com.vidalwannabe.cicada.designsystem.foundation.CicadaTheme
import com.vidalwannabe.cicada.designsystem.interaction.LocalSystemBarOverrides
import com.vidalwannabe.cicada.designsystem.interaction.SystemBarOverrides
import com.vidalwannabe.cicada.designsystem.interaction.SystemBars
import com.vidalwannabe.cicada.designsystem.motion.NavigationMotion
import com.vidalwannabe.cicada.designsystem.navigation.BottomNavigation
import com.vidalwannabe.cicada.designsystem.navigation.pageEdge
import com.vidalwannabe.cicada.designsystem.navigation.pageMotion
import com.vidalwannabe.cicada.designsystem.navigation.tabs
import com.vidalwannabe.cicada.logic.appPreferences
import com.vidalwannabe.cicada.ui.MainActivity
import com.vidalwannabe.cicada.ui.compose.library.LibraryData
import com.vidalwannabe.cicada.ui.compose.library.LibraryHost
import com.vidalwannabe.cicada.ui.compose.library.LocalPlayerInset
import com.vidalwannabe.cicada.ui.compose.library.homeFeed
import com.vidalwannabe.cicada.ui.compose.player.PlayerHost

@Composable
internal fun CicadaApp(activity: MainActivity) = CicadaTheme {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabStates = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    var tabRequests by rememberSaveable { mutableStateOf(IntArray(tabs.size)) }
    var settings by rememberSaveable { mutableStateOf(false) }
    var destination by remember { mutableStateOf<TrackDestination?>(null) }
    var collapseRequest by rememberSaveable { mutableIntStateOf(0) }
    val menu = remember { TrackMenuState() }
    val editor = remember { PlaylistEditor() }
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
    val showLibrary = !settings

    fun navigateTrack(target: TrackDestination, fromPlayer: Boolean) {
        if (fromPlayer) collapseRequest++
        destination = target
    }

    BackHandler(enabled = showLibrary && tab != 0) { tab = 0 }
    val prefs = remember(activity) { activity.appPreferences() }
    val online by preferenceValue(prefs, ONLINE_METADATA) { prefs.getBoolean(ONLINE_METADATA, true) }
    val resolveArtwork = remember(online) {
        { context: android.content.Context, model: Any? ->
            if (model is Cover) model.request(context, online).build() else model
        }
    }
    val backdrop = rememberGraphicsLayer()
    val systemBars = remember { SystemBarOverrides() }
    SystemBars(activity.window, systemBars, settings)
    CompositionLocalProvider(LocalPlaylistEditor provides editor, LocalTrackMenu provides menu, LocalCatalogEnabled provides online,
        LocalArtworkResolver provides resolveArtwork, LocalBackdrop provides backdrop, LocalSystemBarOverrides provides systemBars) {
        SheetHost(visible = editor.request != null, sheet = { PlaylistSheet(activity, editor) }) {
            PlayerHost(
                activity = activity,
                visible = true,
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
                        Crossfade(tab, animationSpec = NavigationMotion.tab, label = "Tab") { page ->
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
                    Settings(activity, settings, stringResource(tabs[tab].first)) { settings = false }
                }
            }
        }
    }
}
