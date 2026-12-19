package com.vidalwannabe.cicada.designsystem.components.rows

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.layouts.PageMargin
import com.vidalwannabe.cicada.designsystem.motion.musicTap

@Composable
internal fun Section(title: String, top: Dp = 12.dp, inset: Dp = PageMargin) {
    Text(title, Modifier.padding(start = inset, top = top, end = inset, bottom = 4.dp),
        style = musicTypography.headlineSmall)
}

@Composable
internal fun DividerLine(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier, 0.5.dp, CicadaColors.separator)
}

// For edge-to-edge rows. Rows inside an already inset container use DividerLine directly.
@Composable
internal fun ListDivider(leading: Dp = 0.dp) {
    DividerLine(Modifier.padding(start = PageMargin + leading, end = PageMargin))
}

@Composable
internal fun ShelfHeading(title: String, onAction: (() -> Unit)? = null) {
    Row(Modifier.padding(horizontal = PageMargin).padding(top = 23.dp, bottom = 9.dp)
        .then(if (onAction == null) Modifier else Modifier.musicTap(onClick = onAction)),
        verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f, fill = false), style = musicTypography.headlineSmall)
        if (onAction != null) androidx.compose.material3.Icon(painterResource(R.drawable.ic_disclosure),
            null, Modifier.padding(start = 3.dp).size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun Disclosure() {
    Icon(painterResource(R.drawable.ic_disclosure), null, Modifier.size(16.dp),
        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = .32f))
}
