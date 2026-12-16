package org.akanework.gramophone.ui.components.lyrics

import android.content.Context
import kotlin.math.absoluteValue
import org.akanework.gramophone.designsystem.CicadaMotion
import org.akanework.gramophone.logic.dpToPx
import org.akanework.gramophone.logic.ui.CustomSmoothScroller
import org.akanework.gramophone.logic.utils.LrcUtils
import org.akanework.gramophone.logic.utils.MediaStoreUtils.Lyric
import org.akanework.gramophone.ui.components.CustomLinearLayoutManager

internal class LyricsScrollController(
    private val context: Context,
    private val lines: List<Lyric>,
    private val adapter: LyricAdapter,
    private val layout: CustomLinearLayoutManager,
    private val isVisible: () -> Boolean
) {
    var isFingerOnScreen = false

    fun reset() {
        adapter.currentHighlightLyricPositions.clear()
        adapter.activeAnimatorPosition.clear()
        adapter.currentFocusLyricPosition = -1
        adapter.ignoredPositionAtMost = -1
        adapter.animationLock = false
        if (lines.isNotEmpty()) scrollTo(0, skipAnimation = true)
    }

    fun update(positionMs: Long, resume: Boolean) {
        val active = LyricsSynchronizer.activeLines(lines, positionMs)
        val highlighted = adapter.currentHighlightLyricPositions
        if (active != highlighted || resume) {
            val extended = adapter.isExtendedLRC
            val changed = (active + highlighted).toSortedSet()
            for (row in changed) {
                if (row < adapter.ignoredPositionAtMost && row in active && !resume) continue
                adapter.updateHighlight(row, row !in active)
                if (extended) adapter.notifyItemChanged(row, LYRIC_UPDATE_PROGRESS)
            }
        }

        val target = LyricsSynchronizer.focus(active, adapter.ignoredPositionAtMost)
        if (active.size <= 1) adapter.ignoredPositionAtMost = -1
        if (target == null || isFingerOnScreen || target !in highlighted) return

        val previous = adapter.currentFocusLyricPosition
        val line = lines[target]
        if (previous == target || line.label == LrcUtils.Label.Background || line.content.isEmpty()) return
        val previousLine = lines.getOrNull(previous)
        if (previousLine?.absolutePosition != null && previousLine.absolutePosition == line.absolutePosition) return

        adapter.blurLock = false
        scrollTo(target, adapter.animationLock || target == 0)
        adapter.currentFocusLyricPosition = target
        adapter.animationLock = false
    }

    private fun visibleRows(): IntRange {
        // Include buffered rows so they are styled before scrolling into view.
        val first = (layout.findFirstVisibleItemPosition() - 3).coerceAtLeast(0)
        val last = (layout.findLastVisibleItemPosition() + 3).coerceAtMost(lines.lastIndex)
        return first..last
    }

    fun updateBlur(clear: Boolean = false) {
        for (row in visibleRows()) {
            adapter.notifyItemChanged(row, if (clear) LYRIC_REMOVE_BLUR else LYRIC_SET_BLUR)
        }
    }

    private fun scrollTo(row: Int, skipAnimation: Boolean) {
        val scroller = object : CustomSmoothScroller(context) {
            override fun calculateDtToFit(
                viewStart: Int, viewEnd: Int, boxStart: Int, boxEnd: Int, snapPreference: Int
            ): Int = super.calculateDtToFit(
                viewStart, viewEnd, boxStart, boxEnd, snapPreference
            ) + 72.dpToPx(context)

            override fun getVerticalSnapPreference() = SNAP_TO_START
            override fun calculateTimeForDeceleration(dx: Int) = CicadaMotion.LYRIC_SCROLL_MS.toInt()
            override fun calculateTimeForScrolling(dx: Int) = CicadaMotion.LYRIC_SCROLL_MS.toInt()

            override fun afterTargetFound() {
                if (targetPosition <= 1 || !isVisible()) return
                val target = lines.getOrNull(targetPosition)?.absolutePosition
                for (i in visibleRows()) {
                    val position = lines[i].absolutePosition
                    if (!skipAnimation && i > targetPosition && target != null &&
                        position != null && layout.findViewByPosition(i) != null
                    ) {
                        adapter.notifyItemChanged(i, (position - target).absoluteValue.toDouble())
                    }
                    adapter.notifyItemChanged(i, LYRIC_SET_BLUR)
                }
            }
        }
        scroller.targetPosition = row
        layout.startSmoothScroll(scroller)
    }
}
