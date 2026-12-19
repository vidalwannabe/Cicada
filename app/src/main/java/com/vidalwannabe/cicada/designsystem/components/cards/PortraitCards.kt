package com.vidalwannabe.cicada.designsystem.components.cards

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.components.artwork.Artwork
import com.vidalwannabe.cicada.designsystem.effects.coverBlur
import com.vidalwannabe.cicada.designsystem.motion.musicTap

internal val PortraitShape = RoundedCornerShape(12.dp)

@Composable
internal fun AlbumPortrait(artwork: Any?, width: Dp, title: String, artist: String, year: Int?) {
    Column(Modifier.fillMaxWidth().border(.5.dp, MaterialTheme.colorScheme.onSurface.copy(.14f), PortraitShape)
        .clip(PortraitShape)) {
        Artwork(artwork, Modifier.fillMaxWidth().aspectRatio(1f))
        Box(Modifier.fillMaxWidth().heightIn(min = width / 3).clip(androidx.compose.ui.graphics.RectangleShape), contentAlignment = Alignment.Center) {
            Artwork(artwork, Modifier.matchParentSize().graphicsLayer {
                scaleX = 1.25f
                scaleY = 1.25f
            }.coverBlur(39.dp), colorFilter = remember {
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1.4f) })
            })
            Box(Modifier.matchParentSize().background(Color.Black.copy(.49f)))
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Caption(title, lines = if (year == null) 2 else 1)
                Caption(artist, .91f)
                year?.let {
                    Caption(it.toString(), .9f)
                }
            }
        }
    }
}

@Composable
private fun Caption(text: String, alpha: Float = 1f, lines: Int = 1) {
    Text(text, color = Color.White.copy(alpha), textAlign = TextAlign.Center, style = CardLabelStyle, maxLines = lines, overflow = TextOverflow.Ellipsis)
}

@Composable
internal fun MixPortrait(width: Dp, title: String, base: Color, artwork: Int, artists: String,
                         onClick: () -> Unit) {
    val typeSize = with(LocalDensity.current) { (width * (if (title.length > 16) .127f else .14f)).toSp() }
    Column(Modifier.width(width).clip(PortraitShape).background(base)
        .musicTap(onClick = onClick)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
            Image(painterResource(artwork), null, Modifier.matchParentSize())
            Column(Modifier.padding(width * .09f)) {
                Text(stringResource(R.string.app_name), color = Color.White, fontWeight = FontWeight.SemiBold,
                    fontSize = typeSize * .5f, lineHeight = typeSize * .6f)
                Spacer(Modifier.height(width * .065f))
                val prefix = listOf("Mix de ", "Mix da ", "Mix ").firstOrNull { title.startsWith(it) }
                val suffix = if (title.endsWith(" Mix")) " Mix" else ""
                if (prefix != null) MixLine(prefix.trim(), typeSize, FontWeight.Normal)
                val headline = title.removePrefix(prefix.orEmpty()).removeSuffix(suffix)
                MixLine(if (prefix == null && suffix.isEmpty()) headline.replaceFirst(" ", "\n") else headline,
                    typeSize, FontWeight.Bold)
                if (suffix.isNotEmpty()) MixLine(suffix.trim(), typeSize, FontWeight.Normal)
            }
        }
        Box(Modifier.fillMaxWidth().background(Color.Black.copy(.27f))
            .heightIn(min = width / 3).padding(horizontal = 12.dp, vertical = 9.dp), Alignment.Center) {
            Caption(artists.ifBlank { stringResource(R.string.unknown_artist) }, lines = 3)
        }
    }
}

@Composable
private fun MixLine(text: String, size: androidx.compose.ui.unit.TextUnit, weight: FontWeight) {
    Text(text, color = Color.White, fontWeight = weight, fontSize = size, lineHeight = size,
        letterSpacing = size * -.03f, maxLines = 3, overflow = TextOverflow.Ellipsis)
}
