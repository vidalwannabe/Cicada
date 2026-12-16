package org.akanework.gramophone.logic.utils

import android.content.Context
import android.os.Handler
import android.os.SystemClock
import androidx.media3.common.Player

/** Count once per playback, using time spent playing so seeks never add listening time. */
internal class PlayCounts(context: Context, private val handler: Handler) {
    private val counts = preferences(context)
    private var id: String? = null
    private var remaining = 0L
    private var startedAt: Long? = null

    private val finish = Runnable {
        startedAt = null
        remaining = 0
        id?.let { counts.edit().putInt(it, counts.getInt(it, 0) + 1).apply() }
    }

    fun onEvents(player: Player, events: Player.Events) {
        val changed = events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION)
        if (!changed && !events.contains(Player.EVENT_IS_PLAYING_CHANGED)) return
        pause()
        if (changed || id == null) {
            val item = player.currentMediaItem
            id = item?.mediaId
            val duration = item?.mediaMetadata?.extras?.getLong("Duration") ?: 0L
            remaining = if (duration > 0) (duration / 2).coerceIn(1L, 30_000L) else 30_000L
        }
        if (player.isPlaying && id != null && remaining > 0) {
            startedAt = SystemClock.elapsedRealtime()
            handler.postDelayed(finish, remaining)
        }
    }

    fun pause() {
        val start = startedAt ?: return
        handler.removeCallbacks(finish)
        startedAt = null
        remaining -= SystemClock.elapsedRealtime() - start
        if (remaining <= 0) finish.run()
    }

    companion object {
        fun preferences(context: Context) = context.getSharedPreferences("play_counts", Context.MODE_PRIVATE)
    }
}
