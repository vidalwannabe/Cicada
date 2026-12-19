package com.vidalwannabe.cicada.designsystem.components.cards

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.components.artwork.Artwork
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography

internal val GridCoverShape = RoundedCornerShape(6.dp)
internal val CardLabelStyle = musicTypography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 17.sp)

@Composable
internal fun GridCard(
    title: String,
    subtitle: String,
    artwork: Any?,
    modifier: Modifier = Modifier,
    fallback: Int = R.drawable.ic_default_cover,
    favorite: Boolean = false,
    artist: Boolean = false,
    shelf: Boolean = false
) {
    val shape = if (artist) CircleShape else GridCoverShape
    Column(if (shelf) modifier else modifier.padding(top = 6.dp, bottom = 10.dp)) {
        Artwork(artwork, Modifier.fillMaxWidth().aspectRatio(1f).clip(shape)
            .border(0.5.dp, CicadaColors.outline, shape), fallback = fallback)
        CardCaption(title, subtitle, favorite)
    }
}

@Composable
internal fun CardCaption(title: String, subtitle: String, favorite: Boolean = false) {
    Row(Modifier.padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, Modifier.weight(1f, fill = false), style = CardLabelStyle,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (favorite) Icon(painterResource(R.drawable.ic_star_filled), null,
            Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
    }
    Text(subtitle, style = CardLabelStyle, maxLines = 1,
        color = MaterialTheme.colorScheme.onSurfaceVariant, overflow = TextOverflow.Ellipsis)
}

@Composable
internal fun ArtistCaption(name: String, favorite: Boolean) {
    Row(Modifier.padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(name, Modifier.weight(1f, fill = false), style = CardLabelStyle,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (favorite) Icon(painterResource(R.drawable.ic_star_filled), null,
            Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
    }
}
