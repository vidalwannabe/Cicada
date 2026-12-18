package com.vidalwannabe.cicada.core.playback

import androidx.media3.common.MediaItem

private val losslessMimeTypes = setOf("audio/flac", "audio/x-flac", "audio/alac", "audio/x-alac", "audio/true-hd")

internal enum class Quality { LOSSLESS, ATMOS }

internal fun qualityOf(mime: String?, codec: String? = null): Quality? {
    val type = mime?.lowercase()
    return when {
        type == "audio/eac3-joc" || codec.equals("ec+3", true) -> Quality.ATMOS
        type in losslessMimeTypes ||
            codec.equals("alac", true) || codec.equals("flac", true) -> Quality.LOSSLESS
        else -> null
    }
}

internal fun MediaItem.quality() = qualityOf(localConfiguration?.mimeType ?: mediaMetadata.extras?.getString("AudioMime"))
