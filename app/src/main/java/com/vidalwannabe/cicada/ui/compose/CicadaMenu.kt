package com.vidalwannabe.cicada.ui.compose

import androidx.annotation.DrawableRes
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
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = Modifier.width(264.dp)
            .border(.5.dp, colorResource(R.color.contrast_colorOutline), shape),
        shape = shape,
        containerColor = colorResource(R.color.music_menu),
        shadowElevation = 18.dp,
        content = content
    )
}

@Composable
internal fun MenuPreview(art: Any?, label: String, subtitle: String?) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Artwork(art, Modifier.size(43.dp).clip(RoundedCornerShape(5.dp)))
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(label, style = musicTypography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) Text(subtitle, style = musicTypography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    HorizontalDivider(thickness = 6.dp, color = colorResource(R.color.contrast_colorOutline))
}

@Composable
internal fun MenuAction(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    enabled: Boolean = true,
    @DrawableRes icon: Int? = null,
    checked: Boolean? = null
) {
    Row(Modifier.fillMaxWidth().semantics { if (checked != null) selected = checked }
        .musicTap(enabled, scale = .984f, onClick = onClick)
        .heightIn(min = 44.dp).padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically) {
        if (checked != null) Box(Modifier.width(27.dp)) {
            if (checked) Icon(painterResource(R.drawable.ic_check_mark), null,
                Modifier.size(19.dp), MaterialTheme.colorScheme.onSurface)
        }
        Box(Modifier.weight(1f)) { ProvideTextStyle(musicTypography.bodyLarge) { text() } }
        if (icon != null) Icon(painterResource(icon), null, Modifier.padding(start = 12.dp).size(22.dp),
            tint = MaterialTheme.colorScheme.onSurface)
    }
    HorizontalDivider(thickness = .5.dp, color = colorResource(R.color.music_separator))
}
