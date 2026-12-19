package com.vidalwannabe.cicada.designsystem.components.inputs

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.ControlMotion

@Composable
internal fun SegmentedPicker(labels: List<String>, selected: Int, select: (Int) -> Unit) {
    if (labels.isEmpty()) return
    val style = musicTypography.labelMedium
    val measurer = rememberTextMeasurer()
    val widest = remember(labels, style, measurer) {
        labels.maxOf { measurer.measure(it, style, softWrap = false).size.width }
    }
    val control = CicadaColors.control
    BoxWithConstraints(Modifier.fillMaxWidth().padding(vertical = 6.dp).selectableGroup()) {
        val cell = with(LocalDensity.current) { widest.toDp() } + 10.dp
        val columns = segmentColumns(labels.size, cell, maxWidth)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            labels.indices.chunked(columns).forEach { indices ->
                Row(Modifier.fillMaxWidth().background(control, RoundedCornerShape(10.dp)).padding(3.dp)) {
                    indices.forEach { i ->
                        val active = selected == i
                        val shape = RoundedCornerShape(8.dp)
                        val fill = animateColorAsState(if (active) MaterialTheme.colorScheme.surface else control,
                            ControlMotion.selectionTint, label = "Segment")
                        Box(Modifier.weight(1f).clip(shape)
                            .background(fill.value)
                            .selectable(active, role = Role.Tab) { select(i) }
                            .heightIn(min = 36.dp).padding(horizontal = 2.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center) {
                            Text(labels[i], style = style, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

internal fun segmentColumns(count: Int, cell: Dp, width: Dp): Int = when {
    count <= 1 -> 1
    cell * count <= width -> count
    cell * 2 <= width -> 2
    else -> 1
}
