package com.vidalwannabe.cicada.designsystem.components.rows

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.*
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.motion.MusicEase

internal object SelectionStyle {
    val mark = 23.dp
    val gap = 12.dp
    val toolbarHeight = 56.dp
    val enter = slideInVertically(tween(230, easing = MusicEase)) { it } + fadeIn(tween(175))
    val exit = slideOutVertically(tween(190, easing = MusicEase)) { it } + fadeOut(tween(160))
    val offset = tween<androidx.compose.ui.unit.Dp>(210, easing = MusicEase)
    val fill = tween<Color>(145, easing = MusicEase)
}

@Composable
internal fun SelectionMark(checked: Boolean, modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    val fill by androidx.compose.animation.animateColorAsState(
        if (checked) accent else Color.Transparent, animationSpec = SelectionStyle.fill, label = "Selection"
    )
    Box(modifier.size(SelectionStyle.mark).background(fill, CircleShape)
        .border(1.5.dp, if (checked) accent else MaterialTheme.colorScheme.onSurface.copy(.27f), CircleShape),
        contentAlignment = Alignment.Center) {
        if (checked) Icon(painterResource(R.drawable.ic_check_mark), null, Modifier.size(16.dp), Color.White)
    }
}
