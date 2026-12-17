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

    // During an instrumental break keep the next verse in view without highlighting it.
    fun scrollTarget(lines: List<Lyric>, active: List<Int>, positionMs: Long, requested: Int): Int? {
        fun lead(index: Int) = lines[index].let {
            it.content.isNotBlank() && it.startTimestamp != null &&
                it.label != org.akanework.gramophone.logic.utils.LrcUtils.Label.Background
        }
        val candidates = active.filter(::lead)
        return focus(candidates, requested.takeIf { it in candidates } ?: -1)
            ?: lines.indices.firstOrNull { lead(it) && lines[it].startTimestamp!! > positionMs }
            ?: lines.indices.lastOrNull(::lead)
            ?: active.firstOrNull()
    }

    /** After a tap, don't scroll back to an earlier overlapping line. */
    fun focus(active: List<Int>, firstAllowed: Int): Int? =
        if (active.size > 1) active.firstOrNull { it >= firstAllowed }
        else active.firstOrNull()
}
