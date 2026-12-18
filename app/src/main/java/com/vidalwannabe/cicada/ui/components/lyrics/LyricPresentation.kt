package com.vidalwannabe.cicada.ui.components.lyrics

import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils.Lyric

/** An instrumental interval has a known end. Do not guess when an untimed
 * recording ends, or introduce gaps between overlapping vocal parts. */
internal fun presentedLyrics(lines: List<Lyric>, durationMs: Long? = null): List<Lyric> {
    if (lines.none { it.startTimestamp != null && it.content.isNotBlank() }) return lines
    var previousEnd = 0L
    return buildList {
        for (line in lines) {
            val start = line.startTimestamp
            if (start != null && line.content.isBlank() && line.translationContent.isBlank()) continue
            if (start != null) {
                if (start - previousEnd >= 2_400L) add(Lyric(previousEnd, start - 1))
                previousEnd = maxOf(previousEnd, line.endTimestamp ?: start)
            }
            add(line)
        }
        // Only a known vocal end and a real track duration can bound an outro.
        if (durationMs != null && durationMs > previousEnd && durationMs - previousEnd >= 2_400L &&
            lines.lastOrNull { it.content.isNotBlank() }?.endTimestamp != null
        ) add(Lyric(previousEnd, durationMs - 1))
    }
}

/** The set of singers only changes at a cue boundary. This is independent
 * of the display refresh rate used for a word's sweep. */
internal class LyricTimeline(private val lines: List<Lyric>) {
    private val changes = buildSet {
        for (line in lines) {
            line.startTimestamp?.let { add(it) }
            line.endTimestamp?.takeUnless { it == Long.MAX_VALUE }?.let { add(it + 1) }
        }
    }.sorted().toLongArray()

    fun interval(position: Long): Int {
        val found = changes.binarySearch(position)
        return if (found < 0) -found - 1 else found + 1
    }

    fun visible(interval: Int) = if (interval == 0) emptyList()
        else LyricsSynchronizer.activeLines(lines, changes[interval - 1])

    fun scrollTarget(interval: Int, active: List<Int>, requested: Int): Int? {
        val at = changes.getOrNull(interval - 1) ?: 0L
        return active.firstOrNull { lines[it].content.isBlank() }
            ?: LyricsSynchronizer.scrollTarget(lines, active, at, requested)
    }

    fun nextChange(interval: Int) = changes.getOrNull(interval)
}

/** Interpolate between real transport samples. Correct small reporting jitter
 * over time and honor discontinuities (seeks, loops, new tracks) immediately. */
internal class LyricClock {
    private var anchorMs = 0L
    private var anchorNanos = 0L
    private var rate = 0f

    fun at(nanos: Long): Long =
        anchorMs + ((nanos - anchorNanos).coerceAtLeast(0L) * rate / 1_000_000.0).toLong()

    /** Plain timed lines can sleep until the next cue or transport sample.
     * Reserve a frame for the transition and interpolate through word sweeps. */
    fun idleMillis(nextCue: Long?, nanos: Long): Long {
        if (nextCue == null || rate <= 0f) return SAMPLE_MS
        val remaining = (nextCue - at(nanos)).coerceAtLeast(0L)
        return ((remaining / rate).toLong() - 16L).coerceIn(0L, SAMPLE_MS)
    }

    fun sample(positionMs: Long, nanos: Long, speed: Float, seek: Boolean = false) {
        val drift = at(nanos) - positionMs
        val correction = if (!seek && speed > 0f && rate == speed && drift in -80L..80L) drift * 3 / 4 else 0L
        anchorMs = (positionMs + correction).coerceAtLeast(0L)
        anchorNanos = nanos
        rate = speed
    }

    companion object {
        const val SAMPLE_MS = 160L
    }
}
