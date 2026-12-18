package com.vidalwannabe.cicada.logic.utils

import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Only used after the media database has no usable thumbnail. This also
 * handles private or freshly indexed files whose albumart URI returns 404. */
internal object EmbeddedArtwork {
    private val locks = Array(12) { Mutex() }
    private val covers = object : LruCache<String, ByteArray>(12 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ByteArray) = value.size + 512
    }

    suspend fun read(uri: Uri?): ByteArray? {
        if (uri?.scheme != "file") return null
        val path = uri.path ?: return null
        return withContext(Dispatchers.IO) {
            val file = File(path)
            val key = "$path:${file.length()}:${file.lastModified()}"
            locks[key.hashCode().mod(locks.size)].withLock {
                val data = covers[key] ?: extract(file).also { covers.put(key, it) }
                data.takeIf { it.isNotEmpty() }
            }
        }
    }

    private fun extract(file: File): ByteArray = try {
        MediaMetadataRetriever().use { reader ->
            reader.setDataSource(file.path)
            reader.embeddedPicture ?: byteArrayOf()
        }
    } catch (_: IOException) {
        byteArrayOf()
    } catch (_: RuntimeException) {
        byteArrayOf()
    }
}
