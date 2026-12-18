package com.vidalwannabe.cicada.core.playback

import android.content.SharedPreferences
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import com.vidalwannabe.cicada.core.recommendation.Recommendations
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal const val CONTINUE_QUEUE = "continue_queue"

/** An explicit station is scoped to one queue. It never changes the user's global preference. */
internal object RadioSession {
    val active = MutableStateFlow(false)
    var pool: List<MediaItem> = emptyList()
        private set
    private var request: Job? = null
    var generation = 0L
        private set

    fun reset() {
        generation++
        request?.cancel()
        request = null
        active.value = false
        pool = emptyList()
    }

    fun start(scope: CoroutineScope, initial: List<MediaItem>, enrich: (suspend () -> List<MediaItem>)?) {
        pool = initial
        active.value = true
        if (enrich != null) {
            val id = generation
            request = scope.launch {
                val matches = withContext(Dispatchers.Default) { enrich() }
                if (id == generation && matches.isNotEmpty()) pool = matches
            }
        }
    }
}

/** Prefer unseen tracks. Small stations may cycle after all other candidates have played. */
internal fun <T> continuation(
    candidates: List<T>, recent: List<String>, limit: Int, id: (T) -> String
): List<T> {
    val played = recent.toHashSet()
    val distinct = candidates.asSequence().distinctBy(id).filter { id(it) != recent.lastOrNull() }
    val fresh = distinct.filter { id(it) !in played }.take(limit).toList()
    return fresh.ifEmpty {
        val last = HashMap<String, Int>()
        recent.forEachIndexed { index, key -> last[key] = index }
        distinct.sortedBy { last[id(it)] }.take(limit).toList()
    }
}

internal class AutoQueue(private val scope: CoroutineScope) {
    private var pending: Job? = null

    fun update(player: Player, prefs: SharedPreferences) {
        pending?.cancel()
        val station = RadioSession.active.value
        val version = RadioSession.generation
        if (!station && !prefs.getBoolean(CONTINUE_QUEUE, false)) return
        if (!player.isPlaying || player.repeatMode != Player.REPEAT_MODE_OFF || player.hasNextMediaItem() ||
            !player.isCommandAvailable(Player.COMMAND_CHANGE_MEDIA_ITEMS)) return
        val seed = player.currentMediaItem ?: return
        val count = player.mediaItemCount
        val index = player.currentMediaItemIndex
        val recent = ((index - 99).coerceAtLeast(0)..index).map { player.getMediaItemAt(it).mediaId }
        val pool = RadioSession.pool
        pending = scope.launch {
            val next = withContext(Dispatchers.Default) {
                val engine = Recommendations.current
                val candidates = if (station) pool else engine.station(seed, exclude = recent.toSet())
                    .ifEmpty { engine.yours }
                continuation(candidates, recent, 12) { it.mediaId }
            }
            // A user edit or a new selection always takes precedence over a pending refill.
            if (next.isEmpty() || version != RadioSession.generation || !player.isPlaying ||
                player.currentMediaItemIndex != index || player.mediaItemCount != count ||
                player.currentMediaItem?.mediaId != seed.mediaId || player.hasNextMediaItem() ||
                player.repeatMode != Player.REPEAT_MODE_OFF) return@launch
            player.addMediaItems(next)
            if (station && !player.shuffleModeEnabled && index > 120) {
                player.removeMediaItems(0, index - 100)
            }
        }
    }
}
