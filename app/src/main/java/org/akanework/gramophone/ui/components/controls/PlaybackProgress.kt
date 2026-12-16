package org.akanework.gramophone.ui.components.controls

import org.akanework.gramophone.logic.utils.CalculationUtils.convertDurationToTimeStamp

/** The scrub preview is independent of the media clock until the finger is released. */
internal data class PlaybackProgress(val position: Long, val duration: Long) {
    val elapsed: String get() = convertDurationToTimeStamp(position)
    val remaining: String get() = "-" + convertDurationToTimeStamp(duration - position)

    companion object {
        fun at(position: Long, duration: Long?): PlaybackProgress? {
            if (duration == null || duration <= 0) return null
            return PlaybackProgress(position.coerceIn(0L, duration), duration)
        }
    }
}
