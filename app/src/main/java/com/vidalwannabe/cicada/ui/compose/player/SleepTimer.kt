package com.vidalwannabe.cicada.ui.compose.player

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.media3.session.MediaController
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.setTimer
import com.vidalwannabe.cicada.ui.compose.*
import kotlin.math.abs
import kotlinx.coroutines.launch
import com.vidalwannabe.cicada.designsystem.interaction.HapticCue
import com.vidalwannabe.cicada.designsystem.interaction.rememberHaptic
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.motion.PlayerMotion
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicTextButton

@Composable
internal fun TimerDialog(player: MediaController, duration: Int, dismiss: () -> Unit) {
    val minutes = if (duration == 0) 30 else ((duration + 59_999) / 60_000).coerceIn(1, 1439)
    val hour = rememberLazyListState(minutes / 60)
    val minute = rememberLazyListState(minutes % 60)
    val total by remember { derivedStateOf { hour.firstVisibleItemIndex * 60 + minute.firstVisibleItemIndex } }
    Dialog(dismiss) {
        val reveal = remember { Animatable(0f) }
        LaunchedEffect(Unit) { reveal.animateTo(1f, PlayerMotion.timer) }
        Surface(Modifier.graphicsLayer {
            scaleX = .94f + reveal.value * .06f
            scaleY = scaleX
            alpha = reveal.value
        }, shape = RoundedCornerShape(21.dp), color = CicadaColors.menu) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = 19.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.player_timer), style = musicTypography.titleMedium)
                Box(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), Alignment.Center) {
                    Box(Modifier.fillMaxWidth().height(37.dp).background(MaterialTheme.colorScheme.onSurface.copy(.075f),
                        RoundedCornerShape(9.dp)))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        TimerWheel(hour, 24, R.string.timer_hours)
                        TimerWheel(minute, 60, R.string.timer_minutes)
                    }
                }
                if (duration > 0) MusicTextButton(R.string.player_stop_timer) { player.setTimer(0); dismiss() }
                HorizontalDivider(color = CicadaColors.separator, thickness = .5.dp)
                Row(Modifier.fillMaxWidth().height(49.dp), verticalAlignment = Alignment.CenterVertically) {
                    MusicTextButton(android.R.string.cancel, Modifier.weight(1f), onClick = dismiss)
                    VerticalDivider(color = CicadaColors.separator, thickness = .5.dp)
                    Box(Modifier.weight(1f).fillMaxHeight()
                        .musicTap(total > 0 && !hour.isScrollInProgress && !minute.isScrollInProgress) {
                            player.setTimer(total * 60_000)
                            dismiss()
                        }, Alignment.Center) {
                        Text(stringResource(R.string.timer_start), color = MaterialTheme.colorScheme.primary,
                            style = musicTypography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun TimerWheel(list: LazyListState, count: Int, label: Int) {
    val feedback = rememberHaptic(HapticCue.Wheel)
    val scope = rememberCoroutineScope()
    val title = stringResource(label)
    LaunchedEffect(list) {
        snapshotFlow { list.firstVisibleItemIndex }.collect {
            if (list.isScrollInProgress) feedback()
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        LazyColumn(Modifier.size(48.dp, 114.dp).semantics {
            contentDescription = title
            stateDescription = list.firstVisibleItemIndex.toString()
            progressBarRangeInfo = ProgressBarRangeInfo(list.firstVisibleItemIndex.toFloat(), 0f..(count - 1f))
            setProgress { target ->
                scope.launch { list.scrollToItem(target.toInt().coerceIn(0, count - 1)) }
                true
            }
        }, state = list, contentPadding = PaddingValues(vertical = 38.dp),
            flingBehavior = rememberSnapFlingBehavior(list), horizontalAlignment = Alignment.CenterHorizontally) {
            items(count) { index ->
                Box(Modifier.fillMaxWidth().height(38.dp).graphicsLayer {
                    val distance = index - list.firstVisibleItemIndex - list.firstVisibleItemScrollOffset / size.height
                    alpha = (1f - abs(distance) * .6f).coerceIn(0f, 1f)
                    rotationX = -distance * 30f
                }.musicTap { scope.launch { list.animateScrollToItem(index) } }, Alignment.Center) {
                    Text(index.toString().padStart(2, '0'), style = musicTypography.titleLarge.copy(fontFeatureSettings = "tnum"))
                }
            }
        }
        Text(title, style = musicTypography.bodyMedium)
    }
}
