@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.vidalwannabe.cicada.ui.compose

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.ui.compose.library.PageMargin

/** A single action slot travels with the large title on root pages. Child pages keep
 * their navigation actions in the upper row as the title scrolls out underneath. */
@Composable
internal fun MusicHeader(
    title: String, back: (() -> Unit)?, behavior: TopAppBarScrollBehavior?,
    background: Color = MaterialTheme.colorScheme.background, backLabel: String? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val density = LocalDensity.current
    val base = 46.dp + 12.dp * (density.fontScale - 1f).coerceAtLeast(0f)
    val extra = if (behavior == null) 0.dp else (if (back == null) 31.dp else 48.dp) +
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
    Column(Modifier.fillMaxWidth().background(background).windowInsetsPadding(
        WindowInsets.safeDrawing.only(WindowInsetsSides.Top))) {
        val separator = colorResource(R.color.music_separator)
        Box(Modifier.fillMaxWidth().height(base + extra * (1f - collapse)).clipToBounds().drawBehind {
            if (state != null && smallAlpha > 0f) {
                val y = size.height - .5f
                drawLine(separator, androidx.compose.ui.geometry.Offset(0f, y),
                    androidx.compose.ui.geometry.Offset(size.width, y), alpha = smallAlpha)
            }
        }) {
            if (behavior != null && largeAlpha > 0f) {
                BoxWithConstraints(Modifier.align(Alignment.BottomStart)
                    .padding(start = PageMargin, end = if (back == null) 68.dp else PageMargin, bottom = 5.dp)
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
                val pad = if (back != null && backLabel != null) 99.dp else if (back != null) 86.dp else 62.dp
                Box(Modifier.align(Alignment.TopCenter).height(base).padding(horizontal = pad)
                    .graphicsLayer { alpha = smallAlpha }.then(
                        if (largeAlpha > 0f) Modifier.clearAndSetSemantics {} else Modifier.semantics { heading() }
                    ), Alignment.Center) {
                    Crossfade(title, animationSpec = tween(175), label = "Navigation title") {
                        Text(it, color = MaterialTheme.colorScheme.onSurface, style = musicTypography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            if (back != null) {
                Row(Modifier.align(Alignment.TopStart).height(base).widthIn(min = 48.dp, max = 102.dp)
                    .musicTap(onClick = back).padding(start = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_back_chevron), stringResource(R.string.navigate_back),
                        Modifier.size(25.dp), accent)
                    if (backLabel != null) Text(backLabel, color = accent, style = musicTypography.bodyLarge,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(Modifier.align(if (back == null) Alignment.BottomEnd else Alignment.TopEnd)
                .padding(end = PageMargin - 6.dp, bottom = if (back == null) 3.dp * (1f - collapse) else 0.dp)
                .height(base), verticalAlignment = Alignment.CenterVertically, content = actions)
        }
    }
}
