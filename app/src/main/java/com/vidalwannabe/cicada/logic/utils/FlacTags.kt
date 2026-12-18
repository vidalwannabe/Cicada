package com.vidalwannabe.cicada.logic.utils

import androidx.annotation.OptIn
import androidx.media3.common.util.ParsableByteArray
import androidx.media3.common.util.UnstableApi
import androidx.media3.extractor.FlacStreamMetadata
import androidx.media3.extractor.VorbisUtil
import com.vidalwannabe.cicada.core.catalog.mbid
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal class FlacTags(val comments: List<String>) {
    // Do not split on punctuation. A single field may contain a comma, ampersand or equals sign.
    val fields = comments.mapNotNull { comment ->
        val separator = comment.indexOf('=')
        if (separator <= 0) null else comment.substring(0, separator) to comment.substring(separator + 1)
    }

    // The scanner asks for dozens of tags per file. Index once instead of rescanning
    // comments (including long biographies) and allocating a list on every miss.
    private val byName = HashMap<String, MutableList<String>>(fields.size).apply {
        for ((key, raw) in fields) {
            val value = raw.trim()
            if (value.isEmpty()) continue
            val values = getOrPut(key.uppercase()) { ArrayList(1) }
            if (values.none { it.equals(value, ignoreCase = true) }) values.add(value)
        }
    }
    fun values(key: String): List<String> = byName[key.uppercase()].orEmpty()

    operator fun get(key: String): String? = values(key).firstOrNull()
    fun number(key: String) = get(key)?.substringBefore('/')?.trim()?.toIntOrNull()?.takeIf { it > 0 }

    fun id(key: String) = values(key).firstNotNullOfOrNull { it.substringBefore(';').mbid() }
    val bpm get() = (get("BPM") ?: get("TEMPO"))?.replace(',', '.')?.toFloatOrNull()?.takeIf { it in 1f..500f }
    val originalYear get() = (get("ORIGINALDATE") ?: get("ORIGINALYEAR"))?.take(4)
        ?.toIntOrNull()?.takeIf { it in 1000..9999 }

    fun releaseType(compilation: String?): String? {
        val types = typeKeys.asSequence().map { values(it) }.firstOrNull { it.isNotEmpty() }
            .orEmpty().flatMap { it.lowercase().split(';', '/', ',') }
            .map { it.trim() }.filter { it.isNotEmpty() }
        // MusicBrainz can pair "album" with a more specific secondary type.
        return types.firstOrNull { it != "album" } ?: types.firstOrNull()
            ?: "compilation".takeIf { (get("COMPILATION") ?: compilation)?.lowercase() in setOf("1", "true", "yes") }
    }

    companion object {
        val discoveryKeys = setOf("MUSICBRAINZ_TRACKID", "MUSICBRAINZ_ARTISTID", "MUSICBRAINZ_ALBUMID",
            "MUSICBRAINZ_RELEASEGROUPID", "ORIGINALDATE", "ORIGINALYEAR", "BPM", "TEMPO", "MOOD")
        val typeKeys = listOf("TYPE", "RELEASETYPE", "RELEASE TYPE", "RELEASE_TYPE",
            "ALBUMTYPE", "ALBUM TYPE", "MUSICBRAINZ_ALBUMTYPE", "MUSICBRAINZ ALBUM TYPE")
        val EMPTY = FlacTags(emptyList())
    }
}

internal data class FlacInfo(
    val tags: FlacTags,
    val sampleRate: Int,
    val bitsPerSample: Int,
    val channels: Int,
    val pictures: Int
)

@OptIn(UnstableApi::class)
internal object FlacReader {
    private const val MAGIC = 0x664c6143 // fLaC

    fun read(file: File): FlacInfo? = try {
        RandomAccessFile(file, "r").use { input ->
            var magic = input.readInt()
            if (magic ushr 8 == 0x494433) {
                // Some taggers prepend an ID3v2 header to an otherwise native FLAC.
                input.seek(6)
                var size = 0
                repeat(4) {
                    val octet = input.readUnsignedByte()
                    require(octet < 128)
                    size = size * 128 + octet
                }
                input.seek(10L + size)
                magic = input.readInt()
            }
            if (magic != MAGIC) return null
            val length = input.length()
            var stream: FlacStreamMetadata? = null
            var tags = FlacTags.EMPTY
            var pictures = 0
            do {
                val header = input.readInt()
                val type = (header ushr 24) and 0x7f
                val size = header and 0xffffff
                val next = input.filePointer + size
                require(next <= length)
                when (type) {
                    0 -> {
                        require(size == 34)
                        stream = FlacStreamMetadata(ByteArray(size).also(input::readFully), 0)
                    }
                    4 -> tags = decodeComments(ByteArray(size).also(input::readFully))
                    6 -> pictures++
                }
                // In particular, skip picture data without decoding or copying the artwork.
                input.seek(next)
            } while (header >= 0)
            val info = stream ?: return null
            FlacInfo(tags, info.sampleRate, info.bitsPerSample, info.channels, pictures)
        }
    } catch (_: IOException) {
        null
    } catch (_: RuntimeException) {
        // Inaccessible or malformed files still have the MediaStore fallback.
        null
    }

    private fun decodeComments(bytes: ByteArray): FlacTags {
        // Media3 allocates the array from the count in the file. Validate lengths first.
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        fun skipString() {
            val length = buffer.int
            require(length in 0..buffer.remaining())
            buffer.position(buffer.position() + length)
        }
        skipString()
        val count = buffer.int
        require(count in 0..minOf(65536, buffer.remaining() / 4))
        repeat(count) { skipString() }
        val header = VorbisUtil.readVorbisCommentHeader(ParsableByteArray(bytes), false, false)
        return FlacTags(header.comments.asList())
    }
}
