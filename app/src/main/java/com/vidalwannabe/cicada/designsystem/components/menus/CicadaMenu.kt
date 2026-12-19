package com.vidalwannabe.cicada.designsystem.components.menus

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.components.artwork.Artwork
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.musicTap

internal const val MenuExitMillis = 180L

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
            .border(.5.dp, CicadaColors.outline, shape),
        shape = shape,
        containerColor = CicadaColors.menu,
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
    HorizontalDivider(thickness = 5.dp, color = CicadaColors.outline)
}

@Composable
internal fun MenuGroupDivider() {
    HorizontalDivider(thickness = 6.dp, color = CicadaColors.outline)
}

@Composable
internal fun MenuAction(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    enabled: Boolean = true,
    @DrawableRes icon: Int? = null,
    checked: Boolean? = null,
    showDivider: Boolean = true,
    destructive: Boolean = false
) {
    val baseColor = if (destructive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
    val contentColor = if (enabled) baseColor else baseColor.copy(alpha = 0.38f)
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
        Box(Modifier.weight(1f)) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                ProvideTextStyle(musicTypography.bodyLarge.copy(color = contentColor)) { text() }
            }
        }
        if (icon != null) Icon(painterResource(icon), null, Modifier.padding(start = 12.dp).size(22.dp),
            tint = contentColor)
    }
    if (showDivider) {
        HorizontalDivider(thickness = .5.dp, color = CicadaColors.separator)
    }
}

@Composable
internal fun MenuExpandHeader(
    label: String,
    expanded: Boolean,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    showDivider: Boolean = true
) {
    val rotation by animateFloatAsState(if (expanded) 90f else 0f,
        spring(.8f, 600f), label = "Menu expand chevron")
    val tint = MaterialTheme.colorScheme.onSurface
    Row(Modifier.fillMaxWidth()
        .musicTap(true, scale = .984f, onClick = onClick)
        .heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(R.drawable.ic_chevron_right), null,
            Modifier.padding(end = 8.dp).size(14.dp).graphicsLayer { rotationZ = rotation },
            tint = tint.copy(alpha = 0.72f))
        Text(label, Modifier.weight(1f),
            style = if (expanded) musicTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
            else musicTypography.bodyLarge,
            color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Icon(painterResource(icon), null, Modifier.padding(start = 12.dp).size(22.dp), tint = tint)
    }
    if (showDivider) {
        HorizontalDivider(thickness = .5.dp, color = CicadaColors.separator)
    }
}

@Composable
internal fun MenuSortChoice(
    label: String,
    selected: Boolean,
    ascending: Boolean,
    showDivider: Boolean = true,
    onClick: () -> Unit
) {
    val tint = MaterialTheme.colorScheme.onSurface
    val directionRotation by animateFloatAsState(if (ascending) 180f else 0f,
        spring(.8f, 600f), label = "Sort direction")
    Row(Modifier.fillMaxWidth().semantics { this.selected = selected }
        .musicTap(true, scale = .984f, onClick = onClick)
        .heightIn(min = 46.dp).padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(27.dp)) {
            val mark by animateFloatAsState(if (selected) 1f else 0f,
                spring(.77f, 720f), label = "Sort mark")
            Icon(painterResource(R.drawable.ic_check_mark), null, Modifier.size(18.dp).graphicsLayer {
                alpha = mark.coerceIn(0f, 1f)
                scaleX = mark
                scaleY = mark
            }, MaterialTheme.colorScheme.primary)
        }
        Text(label, Modifier.weight(1f), style = musicTypography.bodyLarge, color = tint,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (selected) {
            Icon(painterResource(R.drawable.ic_expand_more), null,
                Modifier.padding(start = 12.dp).size(20.dp).graphicsLayer { rotationZ = directionRotation },
                tint = tint)
        }
    }
    if (showDivider) {
        HorizontalDivider(thickness = .5.dp, color = CicadaColors.separator)
    }
}
