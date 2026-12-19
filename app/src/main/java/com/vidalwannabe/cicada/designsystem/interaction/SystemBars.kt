package com.vidalwannabe.cicada.designsystem.interaction

import android.view.Window
import android.view.WindowInsetsController
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*

internal class SystemBarOverrides {
    var playerDark by mutableStateOf(false)
    var darkArtistOwner by mutableStateOf<Any?>(null)
}

internal val LocalSystemBarOverrides = staticCompositionLocalOf<SystemBarOverrides?> { null }

@Composable
internal fun SystemBars(window: Window, systemBars: SystemBarOverrides, settings: Boolean) {
    val dark = isSystemInDarkTheme()
    val lightNav = !dark && (settings || !systemBars.playerDark)
    val lightStatus = lightNav && (settings || systemBars.darkArtistOwner == null)
    LaunchedEffect(window, lightStatus, lightNav) {
        window.setBarIcons(lightStatus, lightNav)
    }
}

private fun Window.setBarIcons(lightStatus: Boolean, lightNavigation: Boolean) {
    val status = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
    val navigation = WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
    val appearance = (if (lightStatus) status else 0) or (if (lightNavigation) navigation else 0)
    insetsController?.setSystemBarsAppearance(appearance, status or navigation)
}
