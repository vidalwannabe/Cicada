package org.akanework.gramophone.ui.compose

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset

private val pageCurve = CubicBezierEasing(.29f, .14f, .18f, 1f)
internal val pageMotion = tween<IntOffset>(340, easing = pageCurve)

// Draw the shadow outside the moving page so both titles stay legible as they pass.
internal fun Modifier.pageEdge() = drawWithCache {
    val width = 18.dp.toPx()
    val edge = Brush.horizontalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = .16f)), -width, 0f)
    onDrawBehind { drawRect(edge, Offset(-width, 0f), Size(width, size.height)) }
}

@Composable
internal fun <T : Any> NavigationPages(
    target: T,
    depth: (T) -> Int,
    background: Color = MaterialTheme.colorScheme.background,
    content: @Composable (T) -> Unit
) {
    AnimatedContent(
        targetState = target,
        modifier = Modifier.fillMaxSize().background(Color.Black),
        label = "Navigation",
        transitionSpec = {
            val push = depth(targetState) > depth(initialState)
            val dim = tween<Float>(340, easing = pageCurve)
            val enter = if (push) slideInHorizontally(pageMotion) { it }
                else slideInHorizontally(pageMotion) { -it / 3 } + fadeIn(dim, initialAlpha = .90f)
            val exit = if (push) slideOutHorizontally(pageMotion) { -it / 3 } + fadeOut(dim, targetAlpha = .90f)
                else slideOutHorizontally(pageMotion) { it }
            // The departing page stays on top even when popping multiple levels.
            (enter togetherWith exit).apply { targetContentZIndex = depth(targetState).toFloat() }.using(null)
        }
    ) { page ->
        Box(Modifier.fillMaxSize().pageEdge().background(background)) { content(page) }
    }
}
