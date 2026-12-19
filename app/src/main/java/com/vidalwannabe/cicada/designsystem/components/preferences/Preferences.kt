package com.vidalwannabe.cicada.designsystem.components.preferences

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicSwitch
import com.vidalwannabe.cicada.designsystem.components.rows.Disclosure
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.layouts.PageMargin
import com.vidalwannabe.cicada.designsystem.motion.MusicEase
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import kotlin.math.roundToInt

@Composable
internal fun PreferenceRow(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    icon: Int? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        Modifier.fillMaxWidth().then(if (icon == null) Modifier.padding(horizontal = PageMargin - 4.dp)
            .clip(RoundedCornerShape(12.dp)) else Modifier)
            .background(CicadaColors.card).then(modifier)
            .then(if (onClick == null) Modifier else Modifier.musicTap(scale = .984f, onLongClick = onLongClick, onClick = onClick))
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            val tint = when (icon) {
                R.drawable.ic_palette -> Color(0xFF5856D6)
                R.drawable.ic_manufacturing -> Color(0xFF007AFF)
                R.drawable.ic_genres -> Color(0xFFFF9500)
                R.drawable.ic_headphones -> MaterialTheme.colorScheme.primary
                R.drawable.ic_library_link_icon_artists -> Color(0xFF24836D)
                else -> Color(0xFF73737B)
            }
            Icon(painterResource(icon), null, Modifier.padding(end = 12.dp).size(32.dp)
                .background(tint, RoundedCornerShape(8.dp)).padding(5.dp), tint = Color.White)
        }
        Column(Modifier.weight(1f).animateContentSize(tween(190, easing = MusicEase))) {
            Text(title, style = musicTypography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            if (summary != null) {
                Text(summary, Modifier.padding(top = 2.dp), fontSize = 14.sp, lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (onClick != null) {
            Spacer(Modifier.width(8.dp))
            Disclosure()
        }
        trailing()
    }
}

@Composable
internal fun SwitchRow(title: Int, summary: Int?, checked: Boolean, change: (Boolean) -> Unit) {
    PreferenceRow(
        title = stringResource(title),
        summary = summary?.let { stringResource(it) },
        modifier = Modifier.toggleable(checked, role = Role.Switch, onValueChange = change)
    ) {
        MusicSwitch(checked)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PreferenceSlider(label: String, changing: Float, maximum: Float,
                              change: (Float) -> Unit, finish: () -> Unit) {
    Column(Modifier.padding(horizontal = PageMargin - 4.dp)
        .background(CicadaColors.card, RoundedCornerShape(12.dp))
        .padding(top = 14.dp, bottom = 4.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, Modifier.weight(1f),
                style = musicTypography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(changing.roundToInt().toString(), Modifier.padding(start = 16.dp),
                style = musicTypography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Slider(
            value = changing,
            onValueChange = change,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).semantics { contentDescription = label },
            thumb = {
                Box(Modifier.size(28.dp).graphicsLayer { shadowElevation = 4.dp.toPx(); shape = androidx.compose.foundation.shape.CircleShape }
                    .background(Color.White, androidx.compose.foundation.shape.CircleShape))
            },
            track = { state ->
                val active = MaterialTheme.colorScheme.primary
                val rest = MaterialTheme.colorScheme.onSurface.copy(.16f)
                Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(rest)) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(state.value / maximum).background(active))
                }
            },
            valueRange = 0f..maximum,
            onValueChangeFinished = finish
        )
    }
}

@Composable
internal fun PreferenceGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(CicadaColors.card,
        RoundedCornerShape(14.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content)
}
