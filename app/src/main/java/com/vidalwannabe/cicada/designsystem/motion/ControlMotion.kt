package com.vidalwannabe.cicada.designsystem.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset

internal val MusicEase = CubicBezierEasing(.23f, .8f, .24f, 1f)

internal object ControlMotion {
    val press = tween<Float>(100, easing = MusicEase)
    val release = tween<Float>(165, easing = MusicEase)
    const val BUTTON_SCALE = .87f
    const val CARD_SCALE = .965f
    const val ROW_SCALE = .99f
    val favorite = tween<Float>(145)
    val toggle = spring<Float>(.86f, 560f)
    val selectionTint = tween<Color>(160)
    val toggleTint = tween<Color>(175)
    val waveform = tween<Float>(1900, easing = LinearEasing)
}

internal object NavigationMotion {
    private val pageCurve = CubicBezierEasing(.29f, .14f, .18f, 1f)
    private const val PAGE_MS = 340
    val page = tween<IntOffset>(PAGE_MS, easing = pageCurve)
    val dim = tween<Float>(PAGE_MS, easing = pageCurve)
    val title = tween<Float>(175)
    val tab = tween<Float>(130, easing = MusicEase)
    val tabTint = tween<Color>(155)
    val tabPress = spring<Float>(.68f, 550f)
}
