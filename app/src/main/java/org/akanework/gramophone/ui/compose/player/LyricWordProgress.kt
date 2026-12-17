package org.akanework.gramophone.ui.compose.player

internal fun lyricWordProgress(position: Long, start: Long, end: Long): Float = when {
    position < start -> 0f
    position >= end -> 1f
    else -> ((position - start).toDouble() / (end - start)).toFloat()
}
