package com.vidalwannabe.cicada.designsystem.foundation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.vidalwannabe.cicada.R

/** Roles outside Material's palette, resolved again when the configuration changes. */
internal object CicadaColors {
    val field @Composable get() = colorResource(R.color.music_search)
    val control @Composable get() = colorResource(R.color.music_control)
    val outline @Composable get() = colorResource(R.color.contrast_colorOutline)
    val separator @Composable get() = colorResource(R.color.music_separator)
    val card @Composable get() = colorResource(R.color.contrast_cardBackground)
    val menu @Composable get() = colorResource(R.color.music_menu)
    val groupedBackground @Composable get() = colorResource(R.color.contrast_listBackground)
    val bottomBar @Composable get() = colorResource(R.color.contrast_colorBackgroundBottomNav)
    val inactiveTab @Composable get() = colorResource(R.color.contrast_colorOnSurfaceFainted)
}
