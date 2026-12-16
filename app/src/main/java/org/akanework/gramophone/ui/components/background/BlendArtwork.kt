package org.akanework.gramophone.ui.components.background

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.IOException

/** The original sample is kept solely to avoid a new crossfade for identical artwork. */
internal class BlendArtwork(
    val source: Bitmap,
    val background: Bitmap,
    val topLeft: Bitmap,
    val bottomRight: Bitmap
)

private const val SAMPLE_SIZE = 60
private const val SATURATION = 2.5f

internal suspend fun ContentResolver.loadBlendArtwork(
    uri: Uri,
    previous: BlendArtwork?
): BlendArtwork? = withContext(Dispatchers.IO) {
    val source = try {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        ensureActive()
        options.inJustDecodeBounds = false
        options.inSampleSize = 1
        val halfSide = minOf(options.outWidth, options.outHeight) / 2
        while (halfSide / options.inSampleSize >= SAMPLE_SIZE) {
            options.inSampleSize *= 2
        }
        openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        // A library entry may outlive permission to read the underlying file.
        null
    } ?: return@withContext null

    ensureActive()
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
