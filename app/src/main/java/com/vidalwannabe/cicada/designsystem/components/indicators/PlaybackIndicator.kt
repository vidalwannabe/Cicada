package com.vidalwannabe.cicada.designsystem.components.indicators

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.motion.ControlMotion
import kotlin.math.sin

internal val LocalPlaybackActive = compositionLocalOf { false }

/** One draw-only clock per visible current row. Paused rows keep a static waveform. */
@Composable
internal fun PlaybackIndicator(modifier: Modifier, tint: Color) {
    val playing = LocalPlaybackActive.current
    val description = stringResource(R.string.player_playing_now)
    val phase = if (playing && android.animation.ValueAnimator.areAnimatorsEnabled()) {
        rememberInfiniteTransition(label = "Playing").animateFloat(
            initialValue = 0f, targetValue = (2 * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(ControlMotion.waveform), label = "Waveform"
        )
    } else null
    Canvas(modifier.semantics { contentDescription = description }) {
        val t = phase?.value ?: 0f
        for (i in 0..4) {
            val x = size.width * (.14f + i * .18f)
            val envelope = .32f - kotlin.math.abs(i - 2) * .065f
            val h = size.height * envelope * (.74f + .33f * sin(t * (i % 3 + 2) + i * 1.6f))
            drawLine(tint, Offset(x, center.y - h), Offset(x, center.y + h), size.width * .097f, StrokeCap.Round)
        }
    }
}
