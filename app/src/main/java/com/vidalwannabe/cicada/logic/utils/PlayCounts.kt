package com.vidalwannabe.cicada.logic.utils

import android.content.Context
import android.os.Handler
import android.os.SystemClock
import androidx.media3.common.Player
import com.vidalwannabe.cicada.core.recommendation.Listen
import com.vidalwannabe.cicada.core.recommendation.ListeningHistory
import kotlin.random.Random

/** Keep the existing all-time counters, and checkpoint actual listening time for Replay.
 * Seeking, buffering and pauses never contribute to elapsed listening time. */
internal class PlayCounts(context: Context, private val handler: Handler) {
    private val counts = preferences(context)
    private val history = ListeningHistory.get(context)
    private var attempt: Listen? = null
    private var threshold = 0L
    private var startedAt: Long? = null
    private var manualChange = false
    private val qualify = Runnable { checkpoint(playing = true) }

    fun transition(reason: Int) {
        manualChange = reason == Player.MEDIA_ITEM_TRANSITION_REASON_SEEK ||
            reason == Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED
    }

    fun onEvents(player: Player, events: Player.Events) {
        val changed = events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION)
        if (!changed && !events.contains(Player.EVENT_IS_PLAYING_CHANGED)) return
        checkpoint(playing = false, skip = changed && manualChange)
        if (changed) {
            attempt = null
            manualChange = false
        }
        if (!player.isPlaying) return
        val item = player.currentMediaItem ?: return
        if (attempt == null) {
            val now = System.currentTimeMillis()
            attempt = Listen(Random.nextLong(), item.mediaId, now, 0L, qualified = false, skipped = false)
            threshold = Listen.threshold(item.mediaMetadata.extras?.getLong("Duration") ?: player.duration)
            counts.edit().putLong(lastPlayedKey(item.mediaId), now).apply()
        }
        startedAt = SystemClock.elapsedRealtime()
        schedule()
    }

    private fun schedule() {
        val current = attempt ?: return
        if (!current.qualified) handler.postDelayed(qualify, threshold - current.millis)
    }

    private fun checkpoint(playing: Boolean, skip: Boolean = false) {
        val previous = attempt ?: return
        handler.removeCallbacks(qualify)
        val now = SystemClock.elapsedRealtime()
        val elapsed = previous.millis + (startedAt?.let { now - it } ?: 0L)
        startedAt = if (playing) now else null
        val qualified = elapsed >= threshold
        if (qualified && !previous.qualified) {
            counts.edit().putInt(previous.track, counts.getInt(previous.track, 0) + 1).apply()
        }
        val current = previous.copy(millis = elapsed, qualified = qualified, skipped = skip && !qualified)
        if (current != previous) {
            attempt = current
            history.record(current)
        }
        if (playing) schedule()
    }

    fun pause() = checkpoint(playing = false)

    companion object {
        fun preferences(context: Context) = context.getSharedPreferences("play_counts", Context.MODE_PRIVATE)

        fun lastPlayedAt(snapshot: Map<String, *>, mediaId: String): Long =
            (snapshot[lastPlayedKey(mediaId)] as? Long ?: 0L).coerceAtLeast(0L)

        internal fun lastPlayedKey(mediaId: String) = "last_played:$mediaId"
    }
}
