package com.vidalwannabe.cicada.ui.components.background

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The original sample is kept solely to avoid a new crossfade for identical artwork. */
internal class BlendArtwork(
    val source: Bitmap,
    val background: Bitmap,
    val topLeft: Bitmap,
    val bottomRight: Bitmap
)

private const val SAMPLE_SIZE = 60
private const val SATURATION = 2.5f

internal suspend fun Bitmap.loadBlendArtwork(previous: BlendArtwork?): BlendArtwork? = withContext(Dispatchers.Default) {
    val source = Bitmap.createScaledBitmap(this@loadBlendArtwork, SAMPLE_SIZE, SAMPLE_SIZE, true)
    if (previous != null && source.sameAs(previous.source)) return@withContext previous

    val enhanced = createBitmap(source.width, source.height)
    enhanced.density = source.density
    val paint = Paint().apply {
        colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(SATURATION) })
    }
    Canvas(enhanced).drawBitmap(source, 0f, 0f, paint)
    // Keep the original crops for odd dimensions and handle single-pixel artwork.
    val x = source.width / 2
    val y = source.height / 2
    val width = x.coerceAtLeast(1)
    val height = y.coerceAtLeast(1)
    BlendArtwork(
        source,
        enhanced,
        Bitmap.createBitmap(enhanced, 0, 0, width, height),
        Bitmap.createBitmap(enhanced, x, y, width, height)
    )
}
