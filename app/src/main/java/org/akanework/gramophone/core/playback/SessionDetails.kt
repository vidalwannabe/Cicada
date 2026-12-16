package org.akanework.gramophone.core.playback

import android.os.Bundle
import android.util.Log
import androidx.concurrent.futures.await
import androidx.core.os.BundleCompat
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.akanework.gramophone.logic.GramophonePlaybackService.Companion.SERVICE_GET_LYRICS
import org.akanework.gramophone.logic.GramophonePlaybackService.Companion.SERVICE_QUERY_TIMER
import org.akanework.gramophone.logic.GramophonePlaybackService.Companion.SERVICE_TIMER_CHANGED
import org.akanework.gramophone.logic.utils.MediaStoreUtils.Lyric

/** Media3 may send the first event before the activity has attached its player. */
internal class SessionDetails(
    private val scope: CoroutineScope,
    private val showLyrics: (List<Lyric>) -> Unit,
    private val showTimer: (Int) -> Unit
) : MediaController.Listener {
    private var active: MediaController? = null
    private var timer: Job? = null
    private var lyrics: Job? = null
    private var picker: Job? = null

    fun attach(controller: MediaController) {
        active = controller
        refreshTimer()
        refreshLyrics()
    }

    fun detach() {
        active = null
        timer?.cancel()
        lyrics?.cancel()
        picker?.cancel()
    }

    override fun onCustomCommand(
        controller: MediaController, command: SessionCommand, args: Bundle
    ): ListenableFuture<SessionResult> {
        if (controller === active) {
            when (command.customAction) {
                SERVICE_TIMER_CHANGED -> refreshTimer()
                SERVICE_GET_LYRICS -> refreshLyrics()
            }
        }
        return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
    }

    fun refreshTimer() {
        timer?.cancel()
        timer = query(SERVICE_QUERY_TIMER) { showTimer(it.getInt("duration")) }
    }

    fun openTimer(show: (Int) -> Unit) {
        picker?.cancel()
        picker = query(SERVICE_QUERY_TIMER) { show(it.getInt("duration")) }
    }

    fun refreshLyrics() {
        lyrics?.cancel()
        val track = active?.currentMediaItem?.mediaId
        lyrics = query(SERVICE_GET_LYRICS) {
            if (active?.currentMediaItem?.mediaId == track && it.getString("lyricsMediaId") == track) {
                val lines = BundleCompat.getParcelableArray(it, "lyrics", Lyric::class.java)
                showLyrics(lines?.filterIsInstance<Lyric>().orEmpty())
            }
        }
    }

    private fun query(action: String, consume: (Bundle) -> Unit): Job? {
        val controller = active ?: return null
        return scope.launch {
            val result = try {
                controller.sendCustomCommand(SessionCommand(action, Bundle.EMPTY), Bundle.EMPTY).await()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                Log.w("SessionDetails", "Failed to query $action", failure)
                return@launch
            }
            if (controller === active && result.resultCode == SessionResult.RESULT_SUCCESS) {
                consume(result.extras)
            }
        }
    }
}
