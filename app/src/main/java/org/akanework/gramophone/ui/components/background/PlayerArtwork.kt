package org.akanework.gramophone.ui.components.background

import android.util.Size
import android.widget.ImageView
import androidx.media3.common.MediaItem
import coil3.Image
import coil3.asDrawable
import coil3.imageLoader
import coil3.request.Disposable
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.error
import coil3.size.Scale
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.getFile
import org.akanework.gramophone.logic.hasImagePermission
import org.akanework.gramophone.logic.hasScopedStorageV1
import org.akanework.gramophone.logic.hasScopedStorageWithMediaTypes

/** A single request feeds both covers so switching panels never shows a placeholder. */
internal class PlayerArtwork(private val cover: ImageView, private val header: ImageView) {
    private val context get() = cover.context
    private var request: Disposable? = null

    fun load(item: MediaItem?) {
        cancel()
        val fallback = item?.mediaMetadata?.artworkUri
        val file = item?.getFile()
        if (file != null && hasScopedStorageV1() &&
            (!hasScopedStorageWithMediaTypes() || context.hasImagePermission())
        ) {
            enqueue(file to Size(cover.width, cover.height)) { enqueue(fallback) }
        } else {
            enqueue(fallback)
        }
    }

    private fun enqueue(data: Any?, onFailure: (Image?) -> Unit = ::show) {
        request = context.imageLoader.enqueue(
            ImageRequest.Builder(context)
                .data(data)
                .scale(Scale.FILL)
                .allowHardware(false)
                .error(R.drawable.ic_default_cover)
                .target(onSuccess = ::show, onError = onFailure)
                .build()
        )
    }

    private fun show(image: Image?) {
        cover.setImageDrawable(image?.asDrawable(context.resources))
        header.setImageDrawable(image?.asDrawable(context.resources))
    }

    fun cancel() {
        request?.dispose()
        request = null
    }
}
