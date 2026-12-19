package com.vidalwannabe.cicada.designsystem.layouts

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.*
import com.vidalwannabe.cicada.designsystem.effects.recordBackdrop
import com.vidalwannabe.cicada.designsystem.motion.MusicEase
import com.vidalwannabe.cicada.designsystem.navigation.LocalBackLabel
import com.vidalwannabe.cicada.designsystem.navigation.LocalHeaderInset
import com.vidalwannabe.cicada.designsystem.navigation.MusicHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PageScaffold(
    title: String,
    back: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    compact: Boolean = false,
    scrolled: Boolean? = null,
    hideTitle: Boolean = false,
    backLabel: String? = LocalBackLabel.current,
    selectionHeader: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val pinned = compact || androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 500
    val behavior = if (pinned) TopAppBarDefaults.pinnedScrollBehavior()
        else TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val pastTop by remember(behavior) { derivedStateOf { behavior.state.contentOffset < 0f } }
    val layer = rememberGraphicsLayer()
    Scaffold(
        modifier = Modifier.fillMaxSize().nestedScroll(behavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (selectionHeader != null) Surface { selectionHeader() }
            else Box(if (hideTitle) Modifier.statusBarsPadding() else Modifier) {
                androidx.compose.animation.AnimatedVisibility(!hideTitle,
                    enter = androidx.compose.animation.expandVertically(
                        androidx.compose.animation.core.tween(210, easing = MusicEase)),
                    exit = androidx.compose.animation.shrinkVertically(
                        androidx.compose.animation.core.tween(175, easing = MusicEase))) {
                    MusicHeader(title, back, behavior.takeUnless { pinned }, backLabel = backLabel,
                        // Let the cover shadow extend behind the toolbar at the top of detail pages.
                        background = if (scrolled == false) Color.Transparent else MaterialTheme.colorScheme.background,
                        layer = layer, showGlass = !pinned || (scrolled ?: pastTop), actions = actions)
                }
            }
        }
    ) { padding ->
        CompositionLocalProvider(LocalHeaderInset provides padding.calculateTopPadding()) {
            Column(Modifier.fillMaxSize().recordBackdrop(layer)) { content() }
        }
    }
}
