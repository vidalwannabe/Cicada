package com.vidalwannabe.cicada.ui.compose

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.R

internal enum class Quality { LOSSLESS, ATMOS }

internal fun qualityOf(mime: String?, codec: String? = null): Quality? {
    val type = mime?.lowercase()
    return when {
        type == "audio/eac3-joc" || codec.equals("ec+3", true) -> Quality.ATMOS
        type in setOf("audio/flac", "audio/x-flac", "audio/alac", "audio/x-alac", "audio/true-hd") ||
            codec.equals("alac", true) || codec.equals("flac", true) -> Quality.LOSSLESS
        else -> null
    }
}

internal fun MediaItem.quality() = qualityOf(localConfiguration?.mimeType ?: mediaMetadata.extras?.getString("AudioMime"))

@Composable
internal fun commonQuality(tracks: List<MediaItem>) = remember(tracks) {
    tracks.firstOrNull()?.quality()?.takeIf { quality -> tracks.all { it.quality() == quality } }
}

@Composable
internal fun QualityBadge(quality: Quality, tint: Color) {
    if (quality == Quality.ATMOS) {
        Icon(painterResource(R.drawable.ic_dolby_atmos), "Dolby Atmos", Modifier.size(79.dp, 11.dp), tint)
    } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_lossless), null, Modifier.size(15.dp, 10.dp), tint)
            Text(stringResource(R.string.lossless), Modifier.padding(start = 3.dp), color = tint,
                style = musicTypography.labelMedium, fontSize = 11.sp, lineHeight = 14.sp)
        }
    }
}
