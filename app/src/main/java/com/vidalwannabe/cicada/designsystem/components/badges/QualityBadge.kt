package com.vidalwannabe.cicada.designsystem.components.badges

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
import com.vidalwannabe.cicada.core.playback.Quality
import com.vidalwannabe.cicada.core.playback.quality
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography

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
