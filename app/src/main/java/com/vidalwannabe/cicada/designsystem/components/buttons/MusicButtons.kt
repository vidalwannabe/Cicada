package com.vidalwannabe.cicada.designsystem.components.buttons

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.foundation.ControlSize
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.ControlMotion
import com.vidalwannabe.cicada.designsystem.motion.musicTap

@Composable
internal fun MusicIconButton(
    icon: Int, label: Int, modifier: Modifier = Modifier, diameter: Dp = ControlSize.circle,
    glyph: Dp = ControlSize.glyph, tint: Color = MaterialTheme.colorScheme.primary,
    background: Color = CicadaColors.control, onClick: () -> Unit
) {
    Box(modifier.size(ControlSize.touch).musicTap(scale = ControlMotion.BUTTON_SCALE, onClick = onClick), Alignment.Center) {
        Box(Modifier.size(diameter).background(background, CircleShape), Alignment.Center) {
            if (icon == R.drawable.ic_star || icon == R.drawable.ic_star_filled) {
                androidx.compose.animation.Crossfade(icon, animationSpec = ControlMotion.favorite, label = "Favorite") { image ->
                    Icon(painterResource(image), stringResource(label), Modifier.size(glyph), tint)
                }
            } else Icon(painterResource(icon), stringResource(label), Modifier.size(glyph), tint)
        }
    }
}

@Composable
internal fun MusicTextButton(label: Int, modifier: Modifier = Modifier, bold: Boolean = false,
                             onClick: () -> Unit) {
    Box(modifier.heightIn(min = ControlSize.touch).musicTap(onClick = onClick), Alignment.Center) {
        Text(stringResource(label), color = MaterialTheme.colorScheme.primary, maxLines = 1,
            overflow = TextOverflow.Ellipsis, style = if (bold) musicTypography.titleMedium else musicTypography.bodyLarge)
    }
}

@Composable
internal fun PlayActions(
    enabled: Boolean, modifier: Modifier = Modifier,
    play: (shuffle: Boolean) -> Unit
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ControlSize.playGap)) {
        for (shuffle in listOf(false, true)) {
            Row(
                Modifier.weight(1f).musicTap(enabled) { play(shuffle) }
                    .background(CicadaColors.control, ControlSize.playShape)
                    .heightIn(min = ControlSize.playHeight).padding(horizontal = 5.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) {
                val accent = MaterialTheme.colorScheme.primary
                Icon(painterResource(if (shuffle) R.drawable.ic_shuffle else R.drawable.ic_apple_play), null,
                    Modifier.size(if (shuffle) 21.dp else 16.dp), accent)
                Spacer(Modifier.width(5.dp))
                Text(stringResource(if (shuffle) R.string.music_shuffle else R.string.player_play),
                    color = accent, style = musicTypography.titleMedium, textAlign = TextAlign.Center,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
