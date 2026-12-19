package com.vidalwannabe.cicada.designsystem.effects

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp

internal const val BLUR_SAMPLE = 4

/** Reduce both axes before applying a blur. Keep the original layout size and
 * place the filtered layer at the precise scale, including odd-sized windows. */
internal fun Modifier.blurBuffer() = layout { measurable, constraints ->
    val width = constraints.maxWidth
    val height = constraints.maxHeight
    val layer = measurable.measure(Constraints.fixed(
        (width / BLUR_SAMPLE).coerceAtLeast(1), (height / BLUR_SAMPLE).coerceAtLeast(1)
    ))
    layout(width, height) {
        layer.placeWithLayer(0, 0) {
            transformOrigin = TransformOrigin(0f, 0f)
            scaleX = width.toFloat() / layer.width
            scaleY = height.toFloat() / layer.height
        }
    }
}

internal fun Modifier.coverBlur(radius: Dp) = blurBuffer().blur(radius / BLUR_SAMPLE)
