package com.vidalwannabe.cicada.designsystem.layouts

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.components.buttons.PlayActions
import com.vidalwannabe.cicada.designsystem.components.rows.DividerLine
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography

@Composable
internal fun DetailHeader(
    title: String, cover: @Composable (Modifier) -> Unit,
    favorite: Boolean, enabled: Boolean, showActions: Boolean,
    hasDescription: Boolean, play: (Boolean) -> Unit, subtitle: @Composable () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = PageMargin),
        horizontalAlignment = Alignment.CenterHorizontally) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 4.dp), Alignment.TopCenter) {
            val side = ((maxWidth + PageMargin * 2) * .665f).coerceAtMost(330.dp)
            val shape = RoundedCornerShape(10.dp)
            cover(Modifier.size(side).shadow(14.dp, shape)
                .border(.5.dp, CicadaColors.outline, shape))
        }
        Row(Modifier.padding(top = 17.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f, fill = false), textAlign = TextAlign.Center, style = musicTypography.titleLarge)
            if (favorite) Icon(painterResource(R.drawable.ic_star_filled), stringResource(R.string.playlist_favorite_label),
                Modifier.padding(start = 4.dp).size(15.dp), tint = MaterialTheme.colorScheme.primary)
        }
        subtitle()
        androidx.compose.animation.AnimatedVisibility(showActions) {
            PlayActions(enabled, Modifier.padding(top = 15.dp, bottom = if (hasDescription) 0.dp else 24.dp), play)
        }
        if (!hasDescription) DividerLine()
    }
}
