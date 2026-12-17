package org.akanework.gramophone.ui.compose.library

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

@Composable
internal fun CardShelf(
    spacing: Dp,
    inset: Dp,
    visibleColumns: Int = 2,
    content: LazyListScope.(Dp) -> Unit
) = Shelf(null, spacing, inset, visibleColumns, content)

@Composable
private fun Shelf(
    cardWidth: Dp?,
    spacing: Dp,
    inset: Dp,
    visibleColumns: Int = 2,
    content: LazyListScope.(Dp) -> Unit
) {
    val state = rememberLazyListState()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val (effectiveWidth, padding) = with(LocalDensity.current) {
            val width = constraints.maxWidth
            val gap = spacing.roundToPx()
            val columnCount = maxOf(visibleColumns, (width / 185.dp.toPx()).toInt())
            val preferredInset = inset.roundToPx()
            val gapsBeforePreview = columnCount * gap
            val leadingInset = if (cardWidth != null) preferredInset
                else preferredInset.coerceAtMost(
                    (width - gapsBeforePreview - columnCount - 1).coerceAtLeast(0)
                )
            // Include a 12% preview of the next card in the width budget.
            val preferredCard = cardWidth?.roundToPx()
                ?: ((width - leadingInset - gapsBeforePreview) / (columnCount + 0.12)).toInt()
            val card = preferredCard.coerceIn(1, width.coerceAtLeast(1))
            val start = leadingInset.coerceAtMost((width - card).coerceAtLeast(0))
            val available = if (cardWidth != null) width - 2 * start else width - start
            val columnsThatFit = ((available + gap) / (card + gap)).coerceAtLeast(1)
            val columns = if (cardWidth != null) columnsThatFit else columnsThatFit.coerceAtMost(columnCount)
            // Make the scroll limit a snap position, using the same pixel rounding as LazyRow.
            val end = (width - start - columns * card - (columns - 1) * gap).coerceAtLeast(0)
            card.toDp() to PaddingValues(start = start.toDp(), end = end.toDp())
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
