package com.vidalwannabe.cicada.ui.compose

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import coil3.BitmapImage
import coil3.ImageLoader
import coil3.asImage
import coil3.decode.DataSource
import coil3.disk.DiskCache
import coil3.fetch.Fetcher
import coil3.fetch.ImageFetchResult
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.Options
import coil3.request.SuccessResult
import coil3.size.Precision
import coil3.size.pxOrElse
import com.vidalwannabe.cicada.core.catalog.CatalogRepository
import com.vidalwannabe.cicada.logic.utils.EmbeddedArtwork
import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Key the request before resolving the source. A warm hit must not wait for
// MediaStore, the audio file, or a second composition to display the cover.
internal fun Cover.request(context: Context, online: Boolean): ImageRequest.Builder {
    val source = if (online) this else copy(catalog = null)
    val key = "art:v1:${source.local}:${source.alternate}:$audio:$version:${source.catalog}"
    return ImageRequest.Builder(context)
        .data(source)
        .memoryCacheKey(key)
        .placeholderMemoryCacheKey(key)
        .diskCacheKey(key)
        .precision(Precision.INEXACT)
        .fetcherFactory(CoverLoader)
}

internal fun thumbnailEdge(pixels: Int): Int? = when {
    pixels <= 224 -> 224
    pixels <= 448 -> 448
    pixels <= 768 -> 768
    else -> null
}

private object CoverLoader : Fetcher.Factory<Cover> {
    private val locks = Array(32) { Mutex() }

    override fun create(data: Cover, options: Options, imageLoader: ImageLoader) = Fetcher {
        val requested = maxOf(options.size.width.pxOrElse { 0 }, options.size.height.pxOrElse { 0 })
            .takeIf { it > 0 } ?: 1440
        val edge = thumbnailEdge(requested)
        // Inline pictures lack a stable cross-process identifier.
        val disk = imageLoader.diskCache.takeIf { edge != null && data.local !is ByteArray }
        val key = "${options.diskCacheKey}:$edge"
        locks[key.hashCode() and 31].withLock {
            disk?.thumbnail(key)?.let {
                return@withLock ImageFetchResult(it.asImage(), true, DataSource.DISK)
            }
            val size = edge ?: requested.coerceAtMost(2048)
            suspend fun decode(source: Any?): SuccessResult? {
                if (source == null) return null
                val request = ImageRequest.Builder(options.context)
                    .data(source)
                    .size(size)
                    .scale(options.scale)
                    .precision(Precision.EXACT)
                    .memoryCachePolicy(CachePolicy.DISABLED)
                    .build()
                return imageLoader.execute(request) as? SuccessResult
            }
            val result = resolveCover(
                { decode(data.local) }, { decode(data.alternate) },
                { decode(EmbeddedArtwork.read(data.audio)) },
                {
                    val catalog = data.catalog ?: return@resolveCover null
                    // Flinging past a shelf shouldn't trigger dozens of lookups.
                    delay(110)
                    decode(CatalogRepository.get(options.context).artwork(catalog))
                }
            ) ?: throw IOException("No album art found")
            (result.image as? BitmapImage)?.let { disk?.storeThumbnail(key, it.bitmap) }
            ImageFetchResult(result.image, result.isSampled, result.dataSource)
        }
    }
}

internal suspend fun <T : Any> resolveCover(
    primary: suspend () -> T?, alternate: suspend () -> T?,
    embedded: suspend () -> T?, remote: suspend () -> T?
): T? = primary() ?: alternate() ?: embedded() ?: remote()

private const val MAX_AGE = 7L * 24 * 60 * 60 * 1000

private fun DiskCache.thumbnail(key: String): Bitmap? = try {
    openSnapshot(key)?.use { entry ->
        val file = entry.data.toFile()
        if (System.currentTimeMillis() - file.lastModified() in 0 until MAX_AGE) {
            BitmapFactory.decodeFile(file.path)
        } else null
    }
} catch (_: IOException) {
    null
}

private fun DiskCache.storeThumbnail(key: String, bitmap: Bitmap) {
    try {
        val editor = openEditor(key) ?: return
        try {
            val saved = editor.data.toFile().outputStream().buffered().use {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it)
            }
            if (saved) editor.commit() else editor.abort()
        } catch (failure: IOException) {
            editor.abort()
        }
    } catch (_: IOException) {
        // A full disk must not hide a successfully decoded cover.
    }
}
