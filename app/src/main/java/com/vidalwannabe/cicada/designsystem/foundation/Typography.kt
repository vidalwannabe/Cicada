package com.vidalwannabe.cicada.designsystem.foundation

import androidx.compose.material3.*
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.vidalwannabe.cicada.R

internal val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_display_bold, FontWeight.Bold)
)

private fun type(size: Int, line: Int, weight: FontWeight, spacing: Float) = TextStyle(
    fontFamily = Inter, fontSize = size.sp, lineHeight = line.sp,
    fontWeight = weight, letterSpacing = spacing.sp, platformStyle = PlatformTextStyle(includeFontPadding = false)
)

internal val musicTypography = Typography(
    displayLarge = type(48, 52, FontWeight.Bold, -1.4f),
    displayMedium = type(40, 44, FontWeight.Bold, -1.1f),
    displaySmall = type(34, 41, FontWeight.Bold, -.65f),
    headlineLarge = type(34, 41, FontWeight.Bold, -.65f),
    headlineMedium = type(28, 34, FontWeight.Bold, -.45f),
    headlineSmall = type(22, 27, FontWeight.Bold, -.25f),
    titleLarge = type(20, 25, FontWeight.SemiBold, -.5f),
    titleMedium = type(17, 22, FontWeight.SemiBold, -.4f),
    titleSmall = type(15, 20, FontWeight.SemiBold, -.25f),
    bodyLarge = type(17, 22, FontWeight.Normal, -.4f),
    bodyMedium = type(15, 19, FontWeight.Normal, -.25f),
    bodySmall = type(13, 17, FontWeight.Normal, -.1f),
    labelLarge = type(17, 22, FontWeight.Medium, -.4f),
    labelMedium = type(13, 17, FontWeight.Medium, -.1f),
    labelSmall = type(10, 13, FontWeight.Medium, 0f)
)
