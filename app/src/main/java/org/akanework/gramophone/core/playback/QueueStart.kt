package org.akanework.gramophone.core.playback

import kotlin.random.Random

/**
 * A song tap preserves both modes. Play-all switches both off. Shuffle-all
 * preserves repeat and seeks *after* replacing the queue, as required by the
 * existing shuffle implementation. An empty play-all clears without starting.
 */
internal class QueueStart private constructor(
    val index: Int?,
    val shuffle: Boolean?,
    val resetRepeat: Boolean
) {
    companion object {
        fun selection(size: Int, index: Int): QueueStart? =
            if (index in 0 until size) QueueStart(index, null, false) else null

        fun all(size: Int, shuffle: Boolean, random: Random = Random.Default): QueueStart {
            val index = when {
                size == 0 -> null
                shuffle -> random.nextInt(size)
                else -> 0
            }
            return QueueStart(index, shuffle, !shuffle)
        }
    }
}
