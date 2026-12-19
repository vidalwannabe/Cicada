package com.vidalwannabe.cicada.designsystem.foundation

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import com.vidalwannabe.cicada.R

@Composable
internal fun CicadaTheme(content: @Composable () -> Unit) {
    val base = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    val background = colorResource(R.color.contrast_colorBackground)
    val foreground = colorResource(R.color.contrast_colorOnSurface)
    val scheme = base.copy(
        background = background,
        onBackground = foreground,
        surface = background,
        onSurface = foreground,
        primary = colorResource(R.color.contrast_themeColor),
        onPrimary = colorResource(R.color.contrast_colorBackgroundFixed),
        secondary = colorResource(R.color.md_theme_secondary),
        surfaceVariant = colorResource(R.color.contrast_colorBackgroundElevated),
        secondaryContainer = colorResource(R.color.contrast_themeColor).copy(alpha = .16f),
        onSecondaryContainer = colorResource(R.color.contrast_themeColor),
        surfaceContainerHighest = colorResource(R.color.contrast_colorBackgroundContainer),
        surfaceContainer = colorResource(R.color.contrast_colorBackgroundElevated),
        surfaceContainerHigh = colorResource(R.color.contrast_colorBackgroundContainer),
        onSurfaceVariant = colorResource(R.color.contrast_colorOnSurfaceSecondary),
        outlineVariant = colorResource(R.color.contrast_colorBackgroundContainer),
        surfaceTint = androidx.compose.ui.graphics.Color.Transparent
    )
    MaterialTheme(colorScheme = scheme, typography = musicTypography) {
        Surface(Modifier.fillMaxSize(), content = content)
    }
}
