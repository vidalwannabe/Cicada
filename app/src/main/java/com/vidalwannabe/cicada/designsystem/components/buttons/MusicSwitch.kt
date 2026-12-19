package com.vidalwannabe.cicada.designsystem.components.buttons

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.*
import com.vidalwannabe.cicada.designsystem.foundation.ControlSize
import com.vidalwannabe.cicada.designsystem.motion.ControlMotion

@Composable
internal fun MusicSwitch(checked: Boolean) {
    val on by animateFloatAsState(if (checked) 1f else 0f, ControlMotion.toggle, label = "Switch")
    val fill by animateColorAsState(if (checked) ControlSize.toggleOn else ControlSize.toggleOff,
        ControlMotion.toggleTint, label = "Switch color")
    Box(Modifier.padding(start = 12.dp).size(ControlSize.toggleWidth, ControlSize.toggleHeight).background(fill, CircleShape).padding(2.dp)) {
        Box(Modifier.offset { IntOffset(((ControlSize.toggleWidth - ControlSize.toggleHeight).toPx() * on).toInt(), 0) }.size(ControlSize.thumb)
            .graphicsLayer { shadowElevation = ControlSize.thumbShadow.toPx(); shape = CircleShape }
            .background(Color.White, CircleShape))
    }
}
