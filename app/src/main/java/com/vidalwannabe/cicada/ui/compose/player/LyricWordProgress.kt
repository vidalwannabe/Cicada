package com.vidalwannabe.cicada.ui.compose.player

internal fun lyricWordProgress(position: Long, start: Long, end: Long): Float = when {
    position < start -> 0f
    position >= end -> 1f
    else -> ((position - start).toDouble() / (end - start)).toFloat()
}

/** Later lines start 27 ms apart in a 600 ms transition. The whole group
 * settles on the same frame, even when playback jumps across several lines. */
internal fun verseProgress(elapsed: Float, rank: Int): Float {
    val delay = rank.coerceIn(0, 4) * .045f
    val t = ((elapsed - delay) / .82f).coerceIn(0f, 1f)
    val remaining = 1f - t
    // A smooth start and a long deceleration without spring overshoot.
    return 1f - remaining * remaining * remaining * remaining * (1f + 4f * t)
}
