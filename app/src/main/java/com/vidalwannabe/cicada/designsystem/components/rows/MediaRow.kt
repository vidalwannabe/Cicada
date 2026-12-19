package com.vidalwannabe.cicada.designsystem.components.rows

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.*
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.components.artwork.Artwork
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicIconButton
import com.vidalwannabe.cicada.designsystem.components.cards.GridCard
import com.vidalwannabe.cicada.designsystem.components.indicators.PlaybackIndicator
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.layouts.Layout
import com.vidalwannabe.cicada.designsystem.layouts.PageMargin
import com.vidalwannabe.cicada.designsystem.motion.ControlMotion
import com.vidalwannabe.cicada.designsystem.motion.musicTap

private val TrackNumberWidth = 28.dp
private val ArtworkGap = 12.dp

@Composable
internal fun MediaRow(
    title: String,
    subtitle: String,
    artwork: Any?,
    layout: Layout,
    onClick: () -> Unit,
    onMore: () -> Unit,
    onSelect: (() -> Unit)? = null,
    playlist: Boolean = false,
    track: Boolean = false,
    editing: Boolean = false,
    checked: Boolean = false,
    favorite: Boolean = false,
    current: Boolean = false,
    anchor: Modifier = Modifier,
    number: String? = null,
    fallback: Int = R.drawable.ic_default_cover,
    showDivider: Boolean = true,
    artist: Boolean = false,
    shelf: Boolean = false,
    moreMenu: @Composable () -> Unit = {}
) {
    val press = if (editing) null else onSelect ?: onMore
    val action = Modifier.then(if (editing) Modifier.semantics { selected = checked } else Modifier)
        .musicTap(scale = if (layout == Layout.GRID) ControlMotion.CARD_SCALE else ControlMotion.ROW_SCALE, onLongClick = press, onClick = onClick)
    if (layout == Layout.GRID) {
        Box {
            GridCard(title, subtitle, artwork, anchor.then(action), fallback, favorite, artist, shelf)
            if (editing) SelectionMark(checked, Modifier.align(Alignment.TopEnd).padding(top = 16.dp, end = 8.dp))
            moreMenu()
        }
        return
    }
    val artistLayout = layout == Layout.ARTIST_LIST
    val large = layout == Layout.LIST
    val size = when {
        large -> 62.dp
        artistLayout -> 48.dp
        else -> 44.dp
    }
    val shape = if (artist || artistLayout) CircleShape else RoundedCornerShape(5.dp)
    val tint = MaterialTheme.colorScheme.primary
    val selectionSpace = if (track) {
        val width by animateDpAsState(if (editing) SelectionStyle.mark + SelectionStyle.gap else 0.dp,
            SelectionStyle.offset, label = "Selection inset")
        width
    } else 0.dp
    Column(Modifier.fillMaxWidth().then(action)) {
        Row(Modifier.fillMaxWidth().heightIn(min = when {
            number != null && subtitle.isBlank() -> 45.dp
            artistLayout -> 60.dp
            large -> 74.dp
            else -> 56.dp
        }).padding(end = if (playlist) PageMargin else PageMargin - 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(PageMargin), Alignment.Center) {
                if (favorite && !editing) Icon(painterResource(R.drawable.ic_star_filled), null, Modifier.size(12.dp), tint)
            }
            if (selectionSpace > 0.dp) {
                Box(Modifier.width(selectionSpace).clipToBounds()) {
                    SelectionMark(checked, Modifier.requiredWidth(SelectionStyle.mark))
                }
            }
            if (number != null) {
                Box(Modifier.width(TrackNumberWidth).padding(end = 6.dp), Alignment.Center) {
                    if (current) PlaybackIndicator(Modifier.size(20.dp), tint)
                    else Text(number, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = musicTypography.bodyMedium, textAlign = TextAlign.Center)
                }
            } else {
                Box(Modifier.size(size).clip(shape).border(.5.dp, CicadaColors.outline, shape),
                    Alignment.Center) {
                    Artwork(artwork, Modifier.fillMaxSize(), fallback = fallback)
                    if (current) {
                        Box(Modifier.matchParentSize().background(androidx.compose.ui.graphics.Color.Black.copy(.42f)))
                        PlaybackIndicator(Modifier.size(24.dp),
                            androidx.compose.ui.graphics.Color.White)
                    }
                }
                Spacer(Modifier.width(ArtworkGap))
            }
            Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                Text(title, style = musicTypography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!artistLayout && !playlist && subtitle.isNotBlank()) Text(subtitle, style = musicTypography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (!editing && !artistLayout) Box {
                if (playlist) Box(Modifier.padding(start = 8.dp)) { Disclosure() }
                else MusicIconButton(R.drawable.ic_ellipsis, if (track) R.string.track_options else R.string.player_more,
                    anchor, glyph = 19.dp,
                    tint = MaterialTheme.colorScheme.onSurface, background = androidx.compose.ui.graphics.Color.Transparent,
                    onClick = onMore)
                moreMenu()
            }
        }
        if (artistLayout) moreMenu()
        if (showDivider) {
            val inset = if (number == null) size + ArtworkGap else TrackNumberWidth
            ListDivider(inset + selectionSpace)
        }
    }
}
