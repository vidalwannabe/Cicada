package com.vidalwannabe.cicada.designsystem.foundation

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** The hit area is independent of the visible circle. */
internal object ControlSize {
    val touch = 48.dp
    val circle = 30.dp
    val glyph = 19.dp
    val playGap = 16.dp
    val playShape = RoundedCornerShape(10.dp)
    val playHeight = 45.dp
    val toggleWidth = 51.dp
    val toggleHeight = 31.dp
    val thumb = 27.dp
    val thumbShadow = 3.dp
    val toggleOn = Color(0xFF34C759)
    val toggleOff = Color(0x40787880)
}
