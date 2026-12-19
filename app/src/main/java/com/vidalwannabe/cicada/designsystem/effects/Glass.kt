package com.vidalwannabe.cicada.designsystem.effects

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect as AndroidEffect
import android.graphics.Shader
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.R

internal val LocalBackdrop = staticCompositionLocalOf<GraphicsLayer?> { null }

/** Render the library once. Both glass surfaces can reuse the display list
 * without copying any pixels to the CPU, even during a fling. */
internal fun Modifier.recordBackdrop(layer: GraphicsLayer) = drawWithContent {
    layer.record { this@drawWithContent.drawContent() }
    drawLayer(layer)
}

internal enum class GlassSurface { Header, Player, Tabs }
private val GlassSurface.blurRadius get() = if (this == GlassSurface.Header) 34.dp else 40.dp

/** Let nearby pixels enter the filter before crossing the visible edge. */
private fun Modifier.extendSample(surface: GlassSurface) = layout { measurable, constraints ->
    val extra = surface.blurRadius.roundToPx()
    val above = if (surface == GlassSurface.Header) 0 else extra
    val below = if (surface == GlassSurface.Tabs) 0 else extra
    val side = if (surface == GlassSurface.Player) extra else 0
    val width = constraints.maxWidth
    val height = constraints.maxHeight
    val buffer = measurable.measure(Constraints.fixed(width + 2 * side, height + above + below))
    layout(width, height) { buffer.place(-side, -above) }
}

@Composable
internal fun BarGlass(
    modifier: Modifier,
    layer: GraphicsLayer? = LocalBackdrop.current,
    surface: GlassSurface = GlassSurface.Header,
    fadeHeight: Dp = 0.dp
) {
    val base = colorResource(R.color.contrast_colorBackground)
    val tint = colorResource(when (surface) {
        GlassSurface.Header -> R.color.music_header_glass
        GlassSurface.Player -> R.color.music_glass
        GlassSurface.Tabs -> R.color.music_tabs
    })
    val radius = with(LocalDensity.current) { surface.blurRadius.toPx() / BLUR_SAMPLE }
    val saturation = if (surface == GlassSurface.Header) 1.85f else 1.32f
    val effect = remember(radius, saturation) {
        val filter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(saturation) })
        AndroidEffect.createColorFilterEffect(filter,
            AndroidEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP)).asComposeRenderEffect()
    }
    val fade = if (fadeHeight <= 0.dp) Modifier else Modifier
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithCache {
            // Smoothstep keeps the artwork sharp at the top and softens both ends.
            val edge = Brush.verticalGradient(
                colors = List(9) { index ->
                    val t = index / 8f
                    Color.Black.copy(alpha = t * t * (3f - 2f * t))
                },
                endY = fadeHeight.toPx()
            )
            onDrawWithContent {
                drawContent()
                drawRect(edge, blendMode = BlendMode.DstIn)
            }
        }
    Box(modifier.clipToBounds().then(fade)) {
        var origin by remember { mutableStateOf(Offset.Zero) }
        Box(Modifier.matchParentSize().extendSample(surface)
            .onGloballyPositioned {
                // Each header shares its page's origin, including during page transitions.
                if (surface != GlassSurface.Header) origin = it.positionInRoot()
            }
            .blurBuffer()
            .graphicsLayer { renderEffect = effect; clip = true }
            .drawBehind {
                // Flatten transparent list gaps before filtering. The opaque result also
                // hides the inside of the floating player's elevation shadow.
                drawRect(base)
                if (layer == null || layer.isReleased || !drawContext.canvas.nativeCanvas.isHardwareAccelerated) return@drawBehind
                scale(1f / BLUR_SAMPLE, pivot = Offset.Zero) {
                    translate(-origin.x, -origin.y) { drawLayer(layer) }
                }
            })
        Box(Modifier.matchParentSize().background(tint))
    }
}
