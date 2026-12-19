package com.vidalwannabe.cicada.designsystem.layouts

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp

internal val PageMargin = 20.dp

internal object LibrarySpacing {
    val gridGap = 12.dp
    val shelfGap = 10.dp
}

internal enum class Layout { COMPACT_LIST, LIST, GRID, ARTIST_LIST }

@Composable
internal fun libraryGridColumns(): Int =
    if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) 4 else 2
