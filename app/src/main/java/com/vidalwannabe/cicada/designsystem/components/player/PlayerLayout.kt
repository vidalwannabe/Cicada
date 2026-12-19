package com.vidalwannabe.cicada.designsystem.components.player

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Shared geometry keeps the floating cover aligned at either end of a drag. */
internal object PlayerLayout {
    const val SHORT_HEIGHT_DP = 500
    val compactHeight = 700.dp
    const val COMPACT_FONT_SCALE = 1.3f
    fun inset(compact: Boolean) = if (compact) 24.dp else 32.dp
    fun miniHeight(short: Boolean) = if (short) 48.dp else 56.dp
    fun miniClearance(short: Boolean) = if (short) 58.dp else 68.dp
    fun miniCover(short: Boolean) = if (short) 34.dp else 40.dp
    val miniGap = 4.dp
    val miniMargin = 12.dp
    val miniMaxWidth = 540.dp
    val miniRadius = 14.dp
    val miniCoverRadius = 5.dp
    val coverRadius = 10.dp
    val headerCoverRadius = 6.dp
    val coverShadow = 18.dp
    val headerCoverShadow = 4.dp
    val maxCover = 550.dp

    fun transportHeight(compact: Boolean) = if (compact) 66.dp else 92.dp
    fun transportGlyph(compact: Boolean) = if (compact) 40.dp else 46.dp
    fun transportTarget(compact: Boolean) = if (compact) 60.dp else 72.dp

    fun verseSize(timed: Boolean, background: Boolean, heightDp: Int, widthDp: Int) = when {
        !timed -> 23.sp
        background -> 22.sp
        heightDp < SHORT_HEIGHT_DP -> 26.sp
        else -> (widthDp * .085f).coerceIn(27f, 34f).sp
    }
}
