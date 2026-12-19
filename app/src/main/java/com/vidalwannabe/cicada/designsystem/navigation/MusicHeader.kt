@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.vidalwannabe.cicada.designsystem.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.effects.BarGlass
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.foundation.ControlSize
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.layouts.PageMargin
import com.vidalwannabe.cicada.designsystem.motion.NavigationMotion
import com.vidalwannabe.cicada.designsystem.motion.musicTap

internal val LocalBackLabel = compositionLocalOf<String?> { null }
internal val LocalHeaderInset = compositionLocalOf { 0.dp }
internal val ToolbarHeight = 50.dp

/** A single action slot travels with the large title on root pages. Child pages keep
 * their navigation actions in the upper row as the title scrolls out underneath. */
@Composable
internal fun MusicHeader(
    title: String, back: (() -> Unit)?, behavior: TopAppBarScrollBehavior?,
    background: Color = MaterialTheme.colorScheme.background, backLabel: String? = LocalBackLabel.current,
    layer: GraphicsLayer? = null,
    showGlass: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val density = LocalDensity.current
    val base = ToolbarHeight + 12.dp * (density.fontScale - 1f).coerceAtLeast(0f)
    val extra = if (behavior == null) 0.dp else (if (back == null) 38.dp else 50.dp) +
        29.dp * (density.fontScale - 1f).coerceAtLeast(0f)
    val state = behavior?.state
    val limit = with(density) { -extra.toPx() }
    SideEffect {
        if (state != null && state.heightOffsetLimit != limit) {
            state.heightOffsetLimit = limit
            state.heightOffset = state.heightOffset.coerceIn(limit, 0f)
        }
    }
    val collapse = state?.collapsedFraction?.coerceIn(0f, 1f) ?: 1f
    val smallAlpha = ((collapse - .36f) / .54f).coerceIn(0f, 1f)
    val largeAlpha = 1f - smallAlpha
    val accent = MaterialTheme.colorScheme.primary
    Box(Modifier.fillMaxWidth().pointerInput(Unit) {
        // Keep taps in empty toolbar space from reaching rows underneath.
        awaitPointerEventScope { while (true) awaitPointerEvent() }
    }) {
        if (showGlass && layer != null && smallAlpha > 0f) BarGlass(Modifier.matchParentSize(), layer)
        else Box(Modifier.matchParentSize().background(background))
        val separator = CicadaColors.separator
        BoxWithConstraints(Modifier.fillMaxWidth().statusBarsPadding().height(base + extra * (1f - collapse)).clipToBounds().drawBehind {
            if (showGlass && smallAlpha > 0f) {
                val y = size.height - .5f
                drawLine(separator, androidx.compose.ui.geometry.Offset(0f, y),
                    androidx.compose.ui.geometry.Offset(size.width, y), alpha = smallAlpha)
            }
        }) {
            val backWidth = (maxWidth * .30f).coerceAtMost(126.dp)
            if (behavior != null && largeAlpha > 0f) {
                BoxWithConstraints(Modifier.align(Alignment.BottomStart)
                    .padding(start = PageMargin, end = if (back == null) ControlSize.touch * 2 + PageMargin else PageMargin, bottom = 5.dp)
                    .graphicsLayer { alpha = largeAlpha }) {
                    val font = when {
                        title.length >= 18 && maxWidth < 355.dp -> 26.sp
                        title.length >= 13 && maxWidth < 300.dp -> 29.sp
                        else -> 34.sp
                    }
                    Text(title, Modifier.semantics { heading() }, color = MaterialTheme.colorScheme.onSurface, style = musicTypography.headlineLarge,
                        fontSize = font, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (smallAlpha > 0f) {
                val pad = if (back != null) maxOf(ControlSize.touch * 2 + 12.dp, backWidth + 3.dp) else 96.dp
                Box(Modifier.align(Alignment.TopCenter).height(base).padding(horizontal = pad)
                    .graphicsLayer { alpha = smallAlpha }.then(
                        if (largeAlpha > 0f) Modifier.clearAndSetSemantics {} else Modifier.semantics { heading() }
                    ), Alignment.Center) {
                    Crossfade(title, animationSpec = NavigationMotion.title, label = "Navigation title") {
                        Text(it, color = MaterialTheme.colorScheme.onSurface, style = musicTypography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            if (back != null) {
                Row(Modifier.align(Alignment.TopStart).height(base).widthIn(min = 48.dp, max = if (smallAlpha > 0f) backWidth.coerceAtLeast(48.dp) else maxWidth * .56f)
                    .musicTap(onClick = back).padding(start = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_back_chevron), stringResource(R.string.navigate_back),
                        Modifier.size(25.dp), accent)
                    if (backLabel != null) Text(backLabel, color = accent, fontSize = 17.sp, style = musicTypography.bodyLarge,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(Modifier.align(if (back == null) Alignment.BottomEnd else Alignment.TopEnd)
                .padding(end = PageMargin - (ControlSize.touch - ControlSize.circle) / 2, bottom = if (back == null) 3.dp * (1f - collapse) else 0.dp)
                .height(base), verticalAlignment = Alignment.CenterVertically, content = actions)
        }
    }
}
