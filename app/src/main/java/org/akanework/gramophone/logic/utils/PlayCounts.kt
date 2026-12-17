package org.akanework.gramophone.logic.utils

import android.content.Context
import android.os.Handler
import android.os.SystemClock
import androidx.media3.common.Player

/** Record playback starts and qualify counts using time spent playing. */
internal class PlayCounts(context: Context, private val handler: Handler) {
    private val counts = preferences(context)
    private var id: String? = null
    private var remaining = 0L
    private var startedAt: Long? = null
    private var recordedStart = false

    private val finish = Runnable {
        startedAt = null
        remaining = 0
        id?.let {
            counts.edit()
                .putInt(it, counts.getInt(it, 0) + 1)
                .apply()
        }
    }

    fun onEvents(player: Player, events: Player.Events) {
        val changed = events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION)
        if (!changed && !events.contains(Player.EVENT_IS_PLAYING_CHANGED)) return
        pause()
        if (changed || id == null) {
            val item = player.currentMediaItem
            id = item?.mediaId
            recordedStart = false
            val duration = item?.mediaMetadata?.extras?.getLong("Duration") ?: 0L
            remaining = if (duration > 0) (duration / 2).coerceIn(1L, 30_000L) else 30_000L
        }
        val mediaId = id ?: return
        if (player.isPlaying) {
            if (!recordedStart) {
                counts.edit().putLong(lastPlayedKey(mediaId), System.currentTimeMillis()).apply()
                recordedStart = true
            }
            if (remaining > 0) {
                startedAt = SystemClock.elapsedRealtime()
                handler.postDelayed(finish, remaining)
            }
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

        fun lastPlayedAt(snapshot: Map<String, *>, mediaId: String): Long =
            (snapshot[lastPlayedKey(mediaId)] as? Long ?: 0L).coerceAtLeast(0L)

        private fun lastPlayedKey(mediaId: String) = "last_played:$mediaId"
    }
}
