package com.vidalwannabe.cicada.core.playback

import androidx.media3.common.MediaItem
import kotlinx.coroutines.flow.StateFlow

/** Screen-facing commands. No view needs to start or own the playback service. */
interface PlaybackController {
    val state: StateFlow<PlaybackState?>

    fun togglePlayback()
    fun next()
    fun playFrom(items: List<MediaItem>, index: Int, positionMs: Long = androidx.media3.common.C.TIME_UNSET)
    fun playAll(items: List<MediaItem>, shuffle: Boolean)
    fun enqueueNext(items: List<MediaItem>)
    fun enqueueLast(items: List<MediaItem>)
}

/** Track and transport change independently from the high-frequency position clock. */
data class PlaybackState(
    val item: MediaItem?,
    val hasQueue: Boolean,
    val isPlaying: Boolean,
    val isBuffering: Boolean
)
