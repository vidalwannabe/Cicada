package com.vidalwannabe.cicada.designsystem.interaction

import android.view.HapticFeedbackConstants
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/** Compose 1.7 does not expose context-click and wheel-tick effects.
 * Route them through the existing host so Android respects the user's haptic preferences. */
internal enum class HapticCue(val effect: Int) {
    Action(HapticFeedbackConstants.CONTEXT_CLICK),
    Wheel(HapticFeedbackConstants.CLOCK_TICK)
}

@Composable
internal fun rememberHaptic(cue: HapticCue): () -> Unit {
    val host = LocalView.current
    return remember(host, cue) {
        { host.performHapticFeedback(cue.effect) }
    }
}
