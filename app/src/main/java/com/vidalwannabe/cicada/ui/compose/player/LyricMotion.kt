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
import com.vidalwannabe.cicada.ui.compose.MusicEase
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
internal class VerseMotion(density: Float) {
    // Reuse the platform blur effects across visible lines. Half-pixel steps
    // keep the transition smooth without allocating a shader per line and frame.
    private val focusEffects = Array<RenderEffect?>((2.1f * density * 2f).roundToInt() + 1) { index ->
        if (index == 0) null else BlurEffect(index / 2f, index / 2f, TileMode.Decal)
    }
    fun effect(px: Float) = focusEffects[(px * 2f).roundToInt().coerceIn(focusEffects.indices)]

    private var distance by mutableFloatStateOf(0f)
    private var progress by mutableFloatStateOf(1f)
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
                animate(0f, 1f, animationSpec = tween(CicadaMotion.LYRIC_SCROLL_MS.toInt(), easing = MusicEase)) { t, _ ->
                    consumed += scrollBy(distance * t - consumed)
                    progress = t
                }
            }
        } finally {
            progress = 1f
        }
    }

    // Lower lines follow the leading verse with a decreasing, bounded delay.
    fun trailingOffset(index: Int): Float {
        val rank = (index - focus).coerceIn(0, 4)
        return distance * progress * (1f - progress) * rank * .18f
    }
}

@Composable
internal fun Modifier.verseMotion(
    index: Int, motion: VerseMotion, selected: Boolean, browsing: Boolean, alignEnd: Boolean
): Modifier {
    val rank = abs(index - motion.focus)
    val target = when {
        selected -> 1f
        browsing -> .76f
        else -> (.62f - rank.coerceAtMost(5) * .043f)
    }
    val ink by animateFloatAsState(target, tween(245), label = "Verse emphasis")
    val scale by animateFloatAsState(if (selected || browsing) 1f else .961f,
        spring(.84f, 225f), label = "Verse scale")
    val blur = if (browsing || selected) 0f else (rank * .65f).coerceAtMost(2.1f)
    val radius by animateFloatAsState(with(LocalDensity.current) { blur.dp.toPx() },
        tween(245), label = "Verse focus")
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
