package com.vidalwannabe.cicada.ui.compose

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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.vidalwannabe.cicada.R

internal val LocalBackdrop = staticCompositionLocalOf<GraphicsLayer?> { null }

/** Render the library once. Both glass surfaces can reuse the display list
 * without copying any pixels to the CPU, even during a fling. */
internal fun Modifier.recordBackdrop(layer: GraphicsLayer) = drawWithContent {
    layer.record { this@drawWithContent.drawContent() }
    drawLayer(layer)
}

@Composable
private fun BoxScope.BlurredLibrary(blur: Dp, saturation: Float, sampleAbove: Dp = 0.dp) {
    val layer = LocalBackdrop.current ?: return
    var viewport by remember { mutableStateOf(Rect.Zero) }
    val radius = with(LocalDensity.current) { blur.toPx() / BLUR_SAMPLE }
    val effect = remember(radius, saturation) {
        val filter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(saturation) })
        AndroidEffect.createColorFilterEffect(filter,
            AndroidEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP)).asComposeRenderEffect()
    }
    Box(Modifier.matchParentSize().onGloballyPositioned { viewport = Rect(it.positionInRoot(), it.size.toSize()) }
        .blurBuffer()
        .graphicsLayer { renderEffect = effect; clip = true }
        .drawBehind {
            val frame = viewport
            if (!frame.isEmpty && !layer.isReleased && drawContext.canvas.nativeCanvas.isHardwareAccelerated) {
                scale(size.width / frame.width, size.height / frame.height, pivot = Offset.Zero) {
                    translate(-frame.left, sampleAbove.toPx() - frame.top) { drawLayer(layer) }
                }
            }
        })
}

/** The blur starts behind the floating player and extends under the gesture
 * inset. Sampling above the tabs keeps artwork colors in the material, rather
 * than blurring only the white padding below the last shelf. */
@Composable
internal fun NavigationGlass(modifier: Modifier) {
    val tint = colorResource(R.color.music_tabs)
    Box(modifier.fillMaxWidth().clipToBounds()
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithCache {
            val edge = Brush.verticalGradient(0f to Color.Transparent, .23f to Color.Black.copy(.05f),
                .5f to Color.Black, 1f to Color.Black)
            onDrawWithContent {
                drawContent()
                drawRect(edge, blendMode = BlendMode.DstIn)
            }
        }) {
        BlurredLibrary(34.dp, 1.85f, sampleAbove = 58.dp)
        Box(Modifier.matchParentSize().background(tint))
    }
}

@Composable
internal fun FrostedSurface(tint: Color, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.clipToBounds()) {
        BlurredLibrary(24.dp, 1.65f)
        Box(Modifier.matchParentSize().background(tint))
        content()
    }
}

// Each page records only its scrolling content. The toolbar shares its origin and
// is drawn afterwards, so it never samples itself or the departing page.
@Composable
internal fun BoxScope.HeaderGlass(layer: GraphicsLayer, tint: Color) {
    val radius = with(LocalDensity.current) { 20.dp.toPx() / BLUR_SAMPLE }
    val effect = remember(radius) {
        AndroidEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP).asComposeRenderEffect()
    }
    Box(Modifier.matchParentSize().clipToBounds().blurBuffer()
        .graphicsLayer { renderEffect = effect; clip = true }
        .drawBehind {
            if (!layer.isReleased && layer.size.width > 0 && drawContext.canvas.nativeCanvas.isHardwareAccelerated) {
                scale(size.width / layer.size.width, pivot = Offset.Zero) { drawLayer(layer) }
            }
        })
    Box(Modifier.matchParentSize().background(tint.copy(alpha = .76f)))
}
