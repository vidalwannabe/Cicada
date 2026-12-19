package com.vidalwannabe.cicada.core.playback

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.vidalwannabe.cicada.logic.CicadaPlaybackService
import com.vidalwannabe.cicada.logic.playOrPause
import java.util.concurrent.CancellationException
import java.util.concurrent.ExecutionException

/**
 * One connection per started activity. Media3 callbacks, commands and observer
 * transitions all run on the main thread. Only a completed, live controller can
 * reach consumers, including when the activity stops during an asynchronous bind.
 */
internal class PlaybackConnection(
    context: Context,
    private val sessionListener: MediaController.Listener,
    private val shouldAutoPlay: () -> Boolean
) : PlaybackController, DefaultLifecycleObserver, Player.Listener {
    private val app = context.applicationContext
    private var pending: ListenableFuture<MediaController>? = null
    private val active = MutableStateFlow<MediaController?>(null)
    private val snapshot = MutableStateFlow<PlaybackState?>(null)
    override val state = snapshot.asStateFlow()

    // The expanded player still uses advanced Media3 session commands directly.
    val session = active.asStateFlow()

    private val listener = object : MediaController.Listener {
        override fun onDisconnected(controller: MediaController) {
            if (active.value !== controller) return
            active.value = null
            snapshot.value = null
        }

        override fun onCustomCommand(
            controller: MediaController,
            command: SessionCommand,
            args: Bundle
        ) = if (controller === active.value) {
            sessionListener.onCustomCommand(controller, command, args)
        } else {
            super.onCustomCommand(controller, command, args)
        }
    }

    override fun onStart(owner: LifecycleOwner) {
        if (pending != null || active.value != null) return
        val token = SessionToken(app, ComponentName(app, CicadaPlaybackService::class.java))
        val request = MediaController.Builder(app, token)
            .setListener(listener)
            .buildAsync()
        pending = request
        request.addListener({
            // A stopped activity may already have a newer pending connection.
            if (pending !== request) return@addListener
            pending = null
            val controller = try {
                request.get() // completion callback, never waits on the UI thread
            } catch (_: CancellationException) {
                return@addListener
            } catch (error: ExecutionException) {
                Log.w("PlaybackConnection", "Media session unavailable", error.cause)
                return@addListener
            }
            if (!controller.isConnected) return@addListener
            controller.addListener(this)
            publish(controller)
            active.value = controller
            if (shouldAutoPlay() && !controller.isPlaying) controller.play()
        }, ContextCompat.getMainExecutor(app))
    }

    override fun onStop(owner: LifecycleOwner) {
        val request = pending
        pending = null
        // Also releases a controller completed just before its main-thread callback.
        if (request != null) MediaController.releaseFuture(request)
        val controller = active.value
        active.value = null
        snapshot.value = null
        controller?.removeListener(this)
        controller?.release()
    }

    override fun onEvents(player: Player, events: Player.Events) {
        if (player === active.value) publish(player)
    }

    private fun publish(player: Player) {
        snapshot.value = PlaybackState(
            item = player.currentMediaItem,
            hasQueue = player.mediaItemCount > 0,
            isPlaying = player.isPlaying,
            isBuffering = player.playbackState == Player.STATE_BUFFERING
        )
    }

    override fun togglePlayback() {
        active.value?.playOrPause()
    }

    override fun next() {
        val player = active.value ?: return
        if (player.hasNextMediaItem()) player.seekToNextMediaItem()
        else if (player.mediaItemCount > 0) {
            player.pause()
            player.seekToDefaultPosition(player.currentTimeline.getFirstWindowIndex(player.shuffleModeEnabled))
        }
    }

    override fun enqueueNext(items: List<MediaItem>) = enqueue(items, next = true)

    override fun enqueueLast(items: List<MediaItem>) = enqueue(items, next = false)

    private fun enqueue(items: List<MediaItem>, next: Boolean) {
        val player = active.value ?: return
        when (val plan = QueueInsert.plan(player.mediaItemCount, player.currentMediaItemIndex, items, next)) {
            QueueInsert.None -> Unit
            is QueueInsert.Replace -> {
                player.setMediaItems(plan.items)
                player.prepare()
            }
            is QueueInsert.InsertAt -> player.addMediaItems(plan.index, plan.items)
            is QueueInsert.Append -> player.addMediaItems(plan.items)
        }
    }

    override fun playFrom(items: List<MediaItem>, index: Int, positionMs: Long) {
        start(items, QueueStart.selection(items.size, index) ?: return, positionMs)
    }

    override fun playAll(items: List<MediaItem>, shuffle: Boolean) {
        start(items, QueueStart.all(items.size, shuffle))
    }

    private fun start(items: List<MediaItem>, plan: QueueStart, positionMs: Long = C.TIME_UNSET) {
        val player = active.value ?: return
        RadioSession.reset()
        plan.shuffle?.let { player.shuffleModeEnabled = it }
        if (plan.resetRepeat) player.repeatMode = Player.REPEAT_MODE_OFF
        if (plan.shuffle == true) {
            player.setMediaItems(items)
            player.seekToDefaultPosition(plan.index ?: return)
        } else {
            player.setMediaItems(items, plan.index ?: 0, positionMs)
            if (plan.index == null) return
        }
        player.prepare()
        player.play()
    }
}
