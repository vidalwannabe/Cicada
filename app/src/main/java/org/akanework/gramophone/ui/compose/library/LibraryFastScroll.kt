package org.akanework.gramophone.ui.compose.library

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import org.akanework.gramophone.R
import kotlin.math.roundToInt

@Composable
internal fun LibraryFastScroll(
    state: LazyGridState,
    count: Int,
    columns: Int,
    hint: (Int) -> String?,
    modifier: Modifier = Modifier
) {
    val scrollable by remember(state) { derivedStateOf { state.canScrollBackward || state.canScrollForward } }
    if (count < 2 || !scrollable) return

    var dragFraction by remember { mutableStateOf<Float?>(null) }
    val fraction by remember(state, count) {
        derivedStateOf {
            dragFraction ?: if (state.canScrollForward) (state.firstVisibleItemIndex.toFloat() /
                (count - 1)).coerceIn(0f, 1f) else 1f
        }
    }
    val label = stringResource(R.string.library_scroll)
    fun seek(target: Float) {
        val index = (target.coerceIn(0f, 1f) * (count - 1)).roundToInt()
        val rowStart = if (index <= 1) index else 1 + (index - 1) / columns * columns
        state.requestScrollToItem(rowStart)
    }
    BoxWithConstraints(modifier.padding(bottom = LocalPlayerInset.current).fillMaxHeight().width(18.dp)) {
        val trackHeight = (maxHeight - 40.dp).coerceAtLeast(0.dp)
        val color = MaterialTheme.colorScheme.primary
        val thumb by androidx.compose.animation.animateColorAsState(
            if (dragFraction != null) color else MaterialTheme.colorScheme.onSurface.copy(
                alpha = if (state.isScrollInProgress) .36f else .10f),
            androidx.compose.animation.core.tween(220), label = "Scroll indicator")
        Box(Modifier.offset { IntOffset(0, (trackHeight * fraction).roundToPx()) }
            .align(Alignment.TopEnd).padding(end = 2.dp)
            .width(if (dragFraction != null) 5.dp else 3.dp).height(40.dp).background(thumb, RoundedCornerShape(2.dp)))
        Box(Modifier.matchParentSize()
            .semantics {
                contentDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
                setProgress { seek(it); true }
            }
            .pointerInput(count, columns) {
                fun move(y: Float) {
                    val fraction = (y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                    dragFraction = fraction
                    seek(fraction)
                }
                detectDragGestures(
                    onDragStart = { move(it.y) },
                    onDragCancel = { dragFraction = null },
                    onDragEnd = { dragFraction = null }
                ) { change, _ ->
                    change.consume()
                    move(change.position.y)
                }
            })
        val text = dragFraction?.let { hint((it * (count - 1)).roundToInt()) }
        if (!text.isNullOrBlank()) {
            Text(text, Modifier.wrapContentWidth(Alignment.End, unbounded = true)
                .offset { IntOffset((-24).dp.roundToPx(), (trackHeight * fraction).roundToPx()) }
                .background(color, RoundedCornerShape(6.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
                color = MaterialTheme.colorScheme.onPrimary, maxLines = 1)
        }
    }
}
