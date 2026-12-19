package com.vidalwannabe.cicada.designsystem.effects

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.designsystem.components.player.PlayerLayout

internal fun Modifier.miniPlayerShadow() = shadow(
    8.dp, RoundedCornerShape(PlayerLayout.miniRadius),
    ambientColor = Color.Black.copy(.38f), spotColor = Color.Black.copy(.4f)
)

internal object PlayerEffects {
    // Bound the blur buffer in physical pixels on high-density screens.
    const val BUFFER_PX = 120
    const val BLUR_PX = BUFFER_PX * .22f
    val fallback = Brush.linearGradient(listOf(Color(0xFF5B5158), Color(0xFF333136), Color(0xFF2A292D)))

    fun contrast(shallow: Boolean) = if (shallow) .46f else .31f

    fun shade(alpha: Float) = Brush.verticalGradient(
        0f to Color.Black.copy(alpha),
        .42f to Color.Black.copy(alpha - .025f),
        .65f to Color.Black.copy(alpha + .13f),
        1f to Color(0xFF080509).copy(alpha + .28f)
    )
}

internal fun Modifier.lyricFade() = graphicsLayer {
    compositingStrategy = CompositingStrategy.Offscreen
}.drawWithCache {
    val fade = minOf(36.dp.toPx(), size.height / 3f)
    val top = Brush.verticalGradient(listOf(Color.Transparent, Color.Black), endY = fade)
    val bottom = Brush.verticalGradient(listOf(Color.Black, Color.Transparent), startY = size.height - fade)
    onDrawWithContent {
        drawContent()
        if (fade > 0f) {
            drawRect(top, size = Size(size.width, fade), blendMode = BlendMode.DstIn)
            drawRect(bottom, topLeft = Offset(0f, size.height - fade), size = Size(size.width, fade),
                blendMode = BlendMode.DstIn)
        }
    }
}
