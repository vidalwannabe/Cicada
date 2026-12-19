package com.vidalwannabe.cicada.designsystem.components.player

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.designsystem.foundation.ControlSize
import com.vidalwannabe.cicada.designsystem.interaction.HapticCue
import com.vidalwannabe.cicada.designsystem.interaction.rememberHaptic
import com.vidalwannabe.cicada.designsystem.motion.PlayerMotion
import com.vidalwannabe.cicada.designsystem.motion.musicTap

internal val playerPrimary = Color.White
internal val playerSecondary = Color.White.copy(alpha = .76f)

@Composable
internal fun PlayerButton(
    icon: Int, description: Int, iconSize: Dp,
    modifier: Modifier = Modifier, tint: Color = playerPrimary,
    checked: Boolean? = null, enabled: Boolean = true,
    circle: Boolean = false, highlight: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val feedback = rememberHaptic(HapticCue.Action)
    val buttonColor by animateColorAsState(when {
        highlight -> playerSecondary
        circle -> Color.White.copy(.135f)
        else -> Color.Transparent
    }, PlayerMotion.button, label = "Player button")
    val glyphColor by animateColorAsState(if (highlight) Color(0xFF38363A) else tint,
        PlayerMotion.symbol, label = "Player symbol")
    Box(modifier.size(ControlSize.touch)
        .semantics { if (checked != null) selected = checked }
        .musicTap(enabled, scale = .82f, onLongClick = onLongClick) {
            feedback()
            onClick()
        }, Alignment.Center) {
        Box(Modifier.size(if (circle) 29.dp else maxOf(iconSize, 32.dp))
            .background(buttonColor, if (circle) CircleShape else RoundedCornerShape(7.dp)), Alignment.Center) {
            Crossfade(icon, animationSpec = PlayerMotion.icon, label = "Player icon") { glyph ->
                Icon(painterResource(glyph), stringResource(description), Modifier.size(iconSize), glyphColor)
            }
        }
    }
}

@Composable
internal fun QueueToggle(
    modifier: Modifier, icon: Int, description: Int, checked: Boolean, enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val feedback = rememberHaptic(HapticCue.Action)
    val tint by animateColorAsState(if (checked) playerPrimary.copy(.67f) else playerPrimary.copy(.13f),
        PlayerMotion.button, label = "Queue option")
    Box(modifier.height(44.dp).clip(RoundedCornerShape(9.dp)).background(tint)
        .semantics { selected = checked }.musicTap(enabled) {
            feedback()
            onToggle(!checked)
        }, Alignment.Center) {
        Icon(painterResource(icon), stringResource(description), Modifier.size(22.dp),
            if (checked) Color.Black.copy(alpha = .72f) else playerPrimary)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayerSlider(
    value: Float, maximum: Float, description: String,
    onChange: (Float) -> Unit, onFinished: () -> Unit,
    modifier: Modifier = Modifier, enabled: Boolean = true
) {
    val interactions = remember { MutableInteractionSource() }
    val dragging by interactions.collectIsDraggedAsState()
    val pressed by interactions.collectIsPressedAsState()
    val adjusting = dragging || pressed
    val opacity by animateFloatAsState(if (adjusting) 1f else .68f, PlayerMotion.sliderTint, label = "Slider tint")
    val thickness by animateFloatAsState(if (adjusting) 12f else 6f, PlayerMotion.sliderHeight, label = "Track height")
    Slider(
        interactionSource = interactions,
        value = value.coerceIn(0f, maximum),
        onValueChange = onChange,
        onValueChangeFinished = onFinished,
        modifier = modifier.fillMaxWidth().height(36.dp).semantics { contentDescription = description },
        enabled = enabled,
        valueRange = 0f..maximum,
        thumb = {},
        track = { state ->
            Canvas(Modifier.fillMaxWidth().height(12.dp)) {
                val height = thickness.dp.toPx()
                val top = (size.height - height) / 2f
                val fraction = (state.value / maximum).coerceIn(0f, 1f)
                val radius = CornerRadius(height / 2f)
                drawRoundRect(playerSecondary.copy(alpha = .26f), Offset(0f, top), Size(size.width, height), radius)
                if (fraction > 0) {
                    val width = size.width * fraction
                    val left = if (layoutDirection == LayoutDirection.Ltr) 0f else size.width - width
                    drawRoundRect(playerPrimary.copy(alpha = opacity), topLeft = Offset(left, top),
                        size = Size(width, height), cornerRadius = radius)
                }
            }
        }
    )
}
