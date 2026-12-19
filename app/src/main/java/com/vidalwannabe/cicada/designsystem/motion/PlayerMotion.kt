package com.vidalwannabe.cicada.designsystem.motion

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/** UI transitions only. Playback and lyric clocks stay independent. */
internal object PlayerMotion {
    val expand = tween<Float>(360, easing = MusicEase)
    val collapse = tween<Float>(310, easing = MusicEase)
    val settle = spring(dampingRatio = .94f, stiffness = 375f, visibilityThreshold = .001f)
    val flingThreshold = 350.dp
    const val MAX_VELOCITY = 7f

    // Start growing only after the full player has covered the mini player.
    const val OPAQUE_AT = .055f
    fun miniAlpha(t: Float) = (2f - t * 12f).coerceIn(0f, 1f)
    fun panelAlpha(t: Float) = (t / OPAQUE_AT).coerceIn(0f, 1f)
    fun panelExpansion(t: Float) = ((t - OPAQUE_AT) / .12f).coerceIn(0f, 1f)
    fun artworkTravel(t: Float) = ((t - OPAQUE_AT) / (1f - OPAQUE_AT)).coerceIn(0f, 1f)

    val panel = tween<Float>(350, easing = MusicEase)
    val panelFade = tween<Float>(225)
    val credits = tween<Float>(180)
    val artwork = tween<Float>(260)
    val artworkScale = spring<Float>(dampingRatio = .77f, stiffness = 165f)
    const val SCRUB_SCALE = .93f
    const val PAUSED_SCALE = .85f
    const val SCRUB_HOLD_MS = 300L
    const val BACKGROUND_FRAME_MS = 34L
    val background = tween<Float>(400)
    val contrast = tween<Float>(300)

    val button = tween<Color>(185)
    val symbol = tween<Color>(180)
    val icon = tween<Float>(155)
    val mode = tween<Float>(160)
    val timer = tween<Float>(220, easing = MusicEase)
    val timeLabel = tween<Color>(130)
    val sliderTint = tween<Float>(130)
    val sliderHeight = tween<Float>(140)
    val volume = tween<Float>(100)
    val reorder = spring<Float>(.86f, 600f)
    const val DRAG_SCALE = 1.04f

    val controlsTint = tween<Float>(100)
    val showControls = tween<IntSize>(320, easing = MusicEase)
    val hideControls = tween<IntSize>(400, easing = MusicEase)
}

internal object LyricsMotion {
    private const val SCROLL_MS = 600
    val scroll = tween<Float>(SCROLL_MS, easing = LinearEasing)
    val focus = tween<Float>(185)
    val dim = tween<Float>(315)
    val scale = spring<Float>(.88f, 245f)
    val sharpen = tween<Float>(180)
    val soften = tween<Float>(300)
    val empty = tween<Float>(220)
    val breakIn = tween<IntSize>(230)
    val breakTint = tween<Float>(160)
    val breakOut = tween<IntSize>(230, delayMillis = SCROLL_MS)
}
