package com.vidalwannabe.cicada.ui.compose.player

import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import com.vidalwannabe.cicada.designsystem.CicadaMotion
import com.vidalwannabe.cicada.logic.CicadaPlaybackService
import com.vidalwannabe.cicada.ui.components.lyrics.LyricClock
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
internal fun SyncLyricPosition(
    player: MediaController, playing: Boolean, state: MutableLongState,
    nextCue: Long?, sweeping: Boolean, onSeek: () -> Unit
) {
    val clock = remember(player) { LyricClock() }
    val seek by rememberUpdatedState(onSeek)
    fun sample(nanos: Long, jump: Boolean) {
        // Prefer the service clock, which also handles the end-of-track Media3 workaround.
        val ms = CicadaPlaybackService.instanceForWidgetAndLyricsOnly?.endedWorkaroundPlayer?.currentPosition
            ?: player.currentPosition
        clock.sample(ms, nanos, if (player.isPlaying) player.playbackParameters.speed else 0f, jump)
        state.longValue = clock.at(nanos)
    }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                val jumped = events.contains(Player.EVENT_POSITION_DISCONTINUITY)
                if (jumped) seek()
                sample(System.nanoTime(), jumped)
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }
    LaunchedEffect(player, playing, sweeping, nextCue.takeUnless { sweeping }) {
        var last = System.nanoTime()
        sample(last, false)
        while (playing) {
            if (!sweeping) delay(clock.idleMillis(nextCue, System.nanoTime()))
            withFrameNanos { frame ->
                if (frame - last >= LyricClock.SAMPLE_MS * 1_000_000L) {
                    last = frame
                    sample(frame, false)
                } else state.longValue = clock.at(frame)
            }
        }
    }
}

@Stable
internal class VerseMotion(private val density: Float) {
    // Reuse the platform blur effects across visible lines. Half-pixel steps
    // keep the transition smooth without allocating a shader per line and frame.
    private val focusEffects = Array<RenderEffect?>((MAX_BLUR * density * 2f).roundToInt() + 1) { index ->
        if (index == 0) null else BlurEffect(index / 2f, index / 2f, TileMode.Decal)
    }
    fun effect(px: Float) = focusEffects[(px * 2f).roundToInt().coerceIn(focusEffects.indices)]

    private var distance by mutableFloatStateOf(0f)
    private var elapsed by mutableFloatStateOf(1f)
    var focus by mutableIntStateOf(-1)
        private set

    suspend fun follow(list: LazyListState, target: Int, immediate: Boolean) {
        val slot = list.layoutInfo.visibleItemsInfo.firstOrNull { it.index == target }
        if (target == focus && slot != null && abs(slot.offset) < 2) return
        val jump = immediate || slot == null || focus < 0
        focus = target
        if (jump) {
            if (slot?.offset != 0) list.scrollToItem(target)
            return
        }
        distance = slot.offset.toFloat()
        try {
            list.scroll {
                var consumed = 0f
                val spec = tween<Float>(CicadaMotion.LYRIC_SCROLL_MS.toInt(), easing = LinearEasing)
                animate(0f, 1f, animationSpec = spec) { time, _ ->
                    consumed += scrollBy(distance * verseProgress(time, 0) - consumed)
                    elapsed = time
                }
            }
        } finally {
            elapsed = 1f
        }
    }

    fun trailingOffset(index: Int): Float {
        val time = elapsed
        if (time >= 1f) return 0f
        val rank = if (distance > 0f) index - focus else focus - index
        if (rank <= 0) return 0f
        val lag = verseProgress(time, 0) - verseProgress(time, rank)
        // Cap the separation when following a multi-line verse or a long seek.
        return distance.coerceIn(-114f * density, 114f * density) * lag
    }

    companion object {
        const val MAX_BLUR = 2.8f
    }
}

@Composable
internal fun Modifier.verseMotion(
    index: Int, motion: VerseMotion, selected: Boolean, browsing: Boolean, playing: Boolean, alignEnd: Boolean
): Modifier {
    val rank = abs(index - motion.focus)
    val clear = selected || browsing || !playing
    val target = when {
        selected -> 1f
        browsing -> .78f
        !playing -> .46f
        else -> (.38f - .05f * rank).coerceAtLeast(.16f)
    }
    val ink by animateFloatAsState(target, tween(if (selected) CicadaMotion.LYRIC_FOCUS_MS else 315), label = "Verse emphasis")
    val scale by animateFloatAsState(if (clear) 1f else .976f,
        spring(.88f, 245f), label = "Verse scale")
    val blur = if (clear) 0f else (.72f + rank * .61f).coerceAtMost(VerseMotion.MAX_BLUR)
    val radius by animateFloatAsState(with(LocalDensity.current) { blur.dp.toPx() },
        tween(if (clear) 180 else 300), label = "Verse focus")
    return graphicsLayer {
        compositingStrategy = CompositingStrategy.ModulateAlpha
        transformOrigin = TransformOrigin(if (alignEnd) 1f else 0f, .5f)
        scaleX = scale
        scaleY = scale
        alpha = ink
        translationY = motion.trailingOffset(index)
        renderEffect = motion.effect(radius)
    }
}

internal fun Modifier.lyricFade() = graphicsLayer {
    compositingStrategy = CompositingStrategy.Offscreen
}.drawWithCache {
    val fade = minOf(36.dp.toPx(), size.height / 3f)
    val top = Brush.verticalGradient(listOf(Color.Transparent, Color.Black), endY = fade)
    val bottom = Brush.verticalGradient(listOf(Color.Black, Color.Transparent), startY = size.height - fade)
    onDrawWithContent {
        drawContent()
        if (fade > 0f) {
            drawRect(top, size = Size(size.width, fade), blendMode = BlendMode.DstIn)
            drawRect(bottom, topLeft = Offset(0f, size.height - fade), size = Size(size.width, fade),
                blendMode = BlendMode.DstIn)
        }
    }
}
