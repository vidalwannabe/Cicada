package com.vidalwannabe.cicada.designsystem.layouts

import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
internal fun SnappingShelf(
    cardWidth: Dp,
    spacing: Dp,
    inset: Dp,
    content: LazyListScope.(Dp) -> Unit
) = Shelf(cardWidth, spacing, inset, content = content)

// All horizontal media collections share the same leading edge, gutter and
// preview. Fixed widths are reserved for feature banners and track columns.
@Composable
internal fun CardShelf(content: LazyListScope.(Dp) -> Unit) =
    Shelf(null, LibrarySpacing.shelfGap, PageMargin, content)

@Composable
internal fun ArtistCardShelf(content: LazyListScope.(Dp) -> Unit) =
    Shelf(null, LibrarySpacing.shelfGap, PageMargin, content, minimumColumns = 3, preferredWidth = 120.dp)

internal data class ShelfLayout(val card: Int, val start: Int, val end: Int)

internal fun shelfLayout(width: Int, gap: Int, inset: Int, columns: Int, fixed: Int? = null): ShelfLayout {
    // Keep a 24% preview of the next card even when the collection is short.
    val available = (width - inset - columns * gap).coerceAtLeast(1)
    val card = (fixed ?: (available / (columns + .24)).toInt()).coerceIn(1, width.coerceAtLeast(1))
    val start = inset.coerceAtMost((width - card).coerceAtLeast(0))
    val viewport = width - start - if (fixed != null) start else 0
    val fit = ((viewport + gap) / (card + gap)).coerceAtLeast(1)
    val count = if (fixed == null) fit.coerceAtMost(columns) else fit
    // End at a snap position using the same integer pixels as LazyRow.
    val end = (width - start - count * card - (count - 1) * gap).coerceAtLeast(0)
    return ShelfLayout(card, start, end)
}

@Composable
private fun Shelf(
    cardWidth: Dp?,
    spacing: Dp,
    inset: Dp,
    content: LazyListScope.(Dp) -> Unit,
    minimumColumns: Int = 2,
    preferredWidth: Dp = 185.dp
) {
    val state = rememberLazyListState()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val (effectiveWidth, padding) = with(LocalDensity.current) {
            val width = constraints.maxWidth
            val columns = maxOf(minimumColumns, (width / preferredWidth.toPx()).toInt())
            val layout = shelfLayout(width, spacing.roundToPx(), inset.roundToPx(), columns, cardWidth?.roundToPx())
            layout.card.toDp() to PaddingValues(start = layout.start.toDp(), end = layout.end.toDp())
        }
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            state = state,
            flingBehavior = rememberSnapFlingBehavior(state, SnapPosition.Start),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            contentPadding = padding,
        ) {
            content(effectiveWidth)
        }
    }
}

@Composable
internal fun HomePortraitShelf(variant: PortraitShelf = PortraitShelf.TopPicks, content: LazyListScope.(Dp) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        SnappingShelf(cardWidth = (maxWidth * variant.fraction).coerceAtMost(272.dp), spacing = LibrarySpacing.gridGap, inset = PageMargin, content = content)
    }
}

internal enum class PortraitShelf(val fraction: Float) { TopPicks(.62f), Mixes(.665f), Replay(.665f) }
