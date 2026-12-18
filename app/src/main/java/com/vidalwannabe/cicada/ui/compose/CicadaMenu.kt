package com.vidalwannabe.cicada.ui.compose

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.R

@Composable
internal fun CicadaMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    inset: androidx.compose.ui.unit.Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val width = if (LocalDensity.current.fontScale > 1.15f) 320.dp else 278.dp
    DropdownMenu(
        expanded = expanded,
        offset = androidx.compose.ui.unit.DpOffset(inset, 0.dp),
        onDismissRequest = onDismissRequest,
        modifier = Modifier.width(width)
            .border(.5.dp, colorResource(R.color.contrast_colorOutline), shape),
        shape = shape,
        containerColor = colorResource(R.color.music_menu),
        shadowElevation = 12.dp,
        content = content
    )
}

@Composable
internal fun MenuPreview(art: Any?, label: String, subtitle: String?) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Artwork(art, Modifier.size(46.dp).clip(RoundedCornerShape(7.dp)))
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(label, style = musicTypography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) Text(subtitle, style = musicTypography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    HorizontalDivider(thickness = 5.dp, color = colorResource(R.color.contrast_colorOutline))
}

@Composable
internal fun MenuAction(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    enabled: Boolean = true,
    @DrawableRes icon: Int? = null,
    checked: Boolean? = null,
    showDivider: Boolean = true
) {
    Row(Modifier.fillMaxWidth().semantics { if (checked != null) selected = checked }
        .musicTap(enabled, scale = .984f, onClick = onClick)
        .heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        if (checked != null) Box(Modifier.width(27.dp)) {
            val mark by animateFloatAsState(if (checked) 1f else 0f,
                spring(.77f, 720f), label = "Menu selection")
            Icon(painterResource(R.drawable.ic_check_mark), null, Modifier.size(19.dp).graphicsLayer {
                alpha = mark.coerceIn(0f, 1f)
                scaleX = mark
                scaleY = mark
            }, MaterialTheme.colorScheme.primary)
        }
        Box(Modifier.weight(1f)) { ProvideTextStyle(musicTypography.bodyLarge) { text() } }
        if (icon != null) Icon(painterResource(icon), null, Modifier.padding(start = 12.dp).size(22.dp),
            tint = MaterialTheme.colorScheme.onSurface)
    }
    if (showDivider) {
        HorizontalDivider(Modifier.padding(start = 16.dp), thickness = .5.dp, color = colorResource(R.color.music_separator))
    }
}
