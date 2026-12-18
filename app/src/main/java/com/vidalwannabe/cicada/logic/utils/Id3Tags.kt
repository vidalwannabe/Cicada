package com.vidalwannabe.cicada.logic.utils

import java.io.File
import java.io.IOException
import java.io.RandomAccessFile

/** Read discovery fields that MediaStore omits, without loading the MP3 cover or lyrics.
 * All other fields continue to use the system index. Only plain ID3v2.3/2.4 frames are needed. */
internal object Id3Tags {
    private val names = mapOf(
        "TBPM" to "BPM", "TMOO" to "MOOD", "TDOR" to "ORIGINALDATE", "TORY" to "ORIGINALYEAR",
        "MUSICBRAINZ ARTIST ID" to "MUSICBRAINZ_ARTISTID",
        "MUSICBRAINZ ALBUM ID" to "MUSICBRAINZ_ALBUMID",
        "MUSICBRAINZ RELEASE GROUP ID" to "MUSICBRAINZ_RELEASEGROUPID",
        "MUSICBRAINZ TRACK ID" to "MUSICBRAINZ_TRACKID",
        "MUSICBRAINZ RECORDING ID" to "MUSICBRAINZ_TRACKID", "MOOD" to "MOOD"
    )

    private fun Int.syncSafe(): Int {
        if (this and 0x80808080.toInt() != 0) return -1
        return (this ushr 24 shl 21) or ((this ushr 16 and 127) shl 14) or
            ((this ushr 8 and 127) shl 7) or (this and 127)
    }

    fun read(file: File): List<String>? = try {
        RandomAccessFile(file, "r").use { input ->
            val magic = input.readInt()
            val version = magic and 0xff
            if (magic ushr 8 != 0x494433 || version !in 3..4) return emptyList()
            input.readByte()
            val flags = input.readUnsignedByte()
            val end = 10L + input.readInt().syncSafe()
            if (end !in 10..input.length() || flags and 0x80 != 0) return emptyList()
            if (flags and 0x40 != 0) {
                val value = input.readInt()
                val offset = if (version == 4) value.syncSafe().toLong() else value + 4L
                if (offset !in 4..end - 10) return emptyList()
                input.seek(10 + offset)
            }
            val result = ArrayList<String>()
            val header = ByteArray(10)
            var frames = 0
            while (input.filePointer + 10 <= end && ++frames <= 256 && result.size < 32) {
                input.readFully(header)
                if (header[0] == 0.toByte()) break
                val name = String(header, 0, 4, Charsets.US_ASCII)
                var size = 0
                for (i in 4..7) size = (size shl 8) or (header[i].toInt() and 255)
                if (version == 4) size = size.syncSafe()
                val next = input.filePointer + size
                if (size <= 0 || next > end) break
                if (size <= 2048 && header[9] == 0.toByte() && (name == "UFID" || name == "TXXX" || name in names)) {
                    field(name, ByteArray(size).also(input::readFully))?.let(result::add)
                } else input.seek(next)
            }
            result
        }
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    }

    private fun field(name: String, bytes: ByteArray): String? {
        if (name == "UFID") {
            val id = String(bytes, Charsets.US_ASCII).trimEnd('\u0000')
            if (id.substringBefore('\u0000') != "http://musicbrainz.org") return null
            return "MUSICBRAINZ_TRACKID=" + id.substringAfter('\u0000')
        }
        val charset = when (bytes[0].toInt()) {
            0 -> Charsets.ISO_8859_1
            1 -> Charsets.UTF_16
            2 -> Charsets.UTF_16BE
            3 -> Charsets.UTF_8
            else -> return null
        }
        val text = String(bytes, 1, bytes.size - 1, charset).trimEnd('\u0000')
        val description = if (name == "TXXX") text.substringBefore('\u0000').uppercase() else name
        val key = names[description] ?: return null
        val value = if (name == "TXXX") text.substringAfter('\u0000', "").trimStart('\uFEFF') else text
        return key + "=" + value.substringBefore('\u0000')
    }
}
