package com.vidalwannabe.cicada.designsystem.motion

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.semantics.Role
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch

/** Compose creates this indication lazily on the first interaction. Scrolling
 * through a library no longer starts an animation and collector per tap target. */
private data class TapFeedback(val pressedScale: Float) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): Modifier.Node = object : Modifier.Node(), DrawModifierNode {
        private val pressure = Animatable(0f)
        private val ink = Paint()

        override fun onAttach() {
            coroutineScope.launch {
                pressure.snapTo(0f)
                interactionSource.interactions.filterIsInstance<PressInteraction>().collectLatest { event ->
                    if (event is PressInteraction.Press) {
                        pressure.animateTo(1f, ControlMotion.press)
                    } else {
                        // Scroll containers dispatch a quick tap's press and release together.
                        if (event is PressInteraction.Release && pressure.value < .42f) pressure.snapTo(.42f)
                        pressure.animateTo(0f, ControlMotion.release)
                    }
                }
            }
        }

        override fun ContentDrawScope.draw() {
            val amount = pressure.value
            if (amount == 0f) return drawContent()
            ink.alpha = 1f - .29f * amount
            scale(1f - (1f - pressedScale) * amount) {
                drawContext.canvas.saveLayer(Rect(Offset.Zero, size), ink)
                this@draw.drawContent()
                drawContext.canvas.restore()
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
internal fun Modifier.musicTap(
    enabled: Boolean = true,
    scale: Float = ControlMotion.CARD_SCALE,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) = (if (enabled) this else alpha(.4f)).combinedClickable(
    interactionSource = null, indication = TapFeedback(scale), role = Role.Button,
    enabled = enabled, onLongClick = onLongClick, onClick = onClick
)
