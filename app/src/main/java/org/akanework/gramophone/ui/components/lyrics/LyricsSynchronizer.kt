package org.akanework.gramophone.ui.components.lyrics

import org.akanework.gramophone.logic.utils.MediaStoreUtils.Lyric

/** Timestamps are inclusive. Duets and backing voices may overlap. */
internal object LyricsSynchronizer {
    fun activeLines(lines: List<Lyric>, positionMs: Long): List<Int> = buildList {
        lines.forEachIndexed { index, line ->
            if ((line.startTimestamp ?: 0L) <= positionMs &&
                (line.endTimestamp ?: 0L) >= positionMs
            ) add(index)
        }
    }

    /** After a tap, don't scroll back to an earlier overlapping line. */
    fun focus(active: List<Int>, firstAllowed: Int): Int? =
        if (active.size > 1) active.firstOrNull { it >= firstAllowed }
        else active.firstOrNull()
}
