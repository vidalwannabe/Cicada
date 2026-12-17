package org.akanework.gramophone.ui.compose.player

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import kotlinx.coroutines.delay
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.setTimer
import org.akanework.gramophone.ui.components.controls.PlaybackProgress
import kotlin.math.roundToInt

@Composable
internal fun playbackPosition(player: MediaController, playing: Boolean, position: () -> Long): State<Long> {
    val read by rememberUpdatedState(position)
    val state = remember(player) { mutableLongStateOf(position()) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                state.longValue = read()
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }
    LaunchedEffect(player, playing) {
        state.longValue = read()
        while (playing) {
            delay(100)
            state.longValue = read()
        }
    }
    return state
}

@Composable
internal fun Progress(player: MediaController, item: MediaItem, playing: Boolean, onScrub: (Boolean) -> Unit) {
    val position by playbackPosition(player, playing) { player.currentPosition }
    var preview by remember(player, item) { mutableStateOf<Float?>(null) }
    val duration = player.duration.takeIf { it > 0 }
        ?: item.mediaMetadata.extras?.getLong("Duration")?.takeIf { it > 0 }
    val progress = PlaybackProgress.at(preview?.toLong() ?: position, duration)
    val maximum = duration?.toFloat() ?: 1f
    Column(Modifier.fillMaxWidth()) {
        PlayerSlider(
            value = progress?.position?.toFloat() ?: 0f,
            maximum = maximum,
            description = stringResource(R.string.player_progress),
            enabled = duration != null && player.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM),
            onChange = {
                if (preview == null) onScrub(true)
                preview = it
            },
            onFinished = {
                val target = preview
                if (target != null && player.currentMediaItem == item) player.seekTo(target.toLong())
                preview = null
                onScrub(false)
            }
        )
        Box(Modifier.fillMaxWidth()) {
            val labelColor = colorResource(R.color.contrast_primaryOverlayColor)
            Text(progress?.elapsed ?: "0:00", Modifier.align(Alignment.CenterStart), labelColor, 12.sp)
            androidx.compose.animation.AnimatedVisibility(item.localConfiguration?.mimeType?.contains("flac", ignoreCase = true) == true,
                Modifier.align(Alignment.Center)
            ) {
                Row(Modifier.background(colorResource(R.color.contrast_tertiaryOverlayColor),
                    RoundedCornerShape(5.dp)).padding(horizontal = 7.5.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(painterResource(R.drawable.apple_lossless_seeklogo), null, Modifier.size(15.dp, 9.dp), labelColor)
                    Text(stringResource(R.string.lossless), color = labelColor, fontSize = 11.sp,
                        fontWeight = FontWeight.Medium)
                }
            }
            Text(progress?.remaining ?: "-0:00", Modifier.align(Alignment.CenterEnd), labelColor, 12.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayerSlider(
    value: Float, maximum: Float, description: String,
    onChange: (Float) -> Unit, onFinished: () -> Unit,
    modifier: Modifier = Modifier, enabled: Boolean = true
) {
    val interactions = remember { MutableInteractionSource() }
    val dragging by interactions.collectIsDraggedAsState()
    val thickness by animateDpAsState(if (dragging) 11.dp else 6.dp, tween(140), label = "Track height")
    Slider(
        interactionSource = interactions,
        value = value.coerceIn(0f, maximum),
        onValueChange = onChange,
        onValueChangeFinished = onFinished,
        modifier = modifier.fillMaxWidth().height(36.dp).semantics { contentDescription = description },
        enabled = enabled,
        valueRange = 0f..maximum,
        thumb = {},
        track = { state ->
            Canvas(Modifier.fillMaxWidth().height(thickness)) {
                val fraction = (state.value / maximum).coerceIn(0f, 1f)
                val radius = CornerRadius(size.height / 2f)
                drawRoundRect(secondary.copy(alpha = .26f), cornerRadius = radius)
                if (fraction > 0) {
                    val width = size.width * fraction
                    val left = if (layoutDirection == LayoutDirection.Ltr) 0f else size.width - width
                    drawRoundRect(primary, topLeft = androidx.compose.ui.geometry.Offset(left, 0f),
                        size = Size(width, size.height), cornerRadius = radius)
                }
            }
        }
    )
}

@Composable
internal fun Volume(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val audio = remember(context) { context.getSystemService(AudioManager::class.java) }
    val stream = AudioManager.STREAM_MUSIC
    val maximum = remember(audio) { audio.getStreamMaxVolume(stream).coerceAtLeast(1) }
    var volume by remember(audio) { mutableIntStateOf(audio.getStreamVolume(stream)) }
    var preview by remember(audio) { mutableStateOf<Float?>(null) }
    val animated by animateFloatAsState(volume.toFloat(), tween(100), label = "Volume")
    DisposableEffect(context, audio) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                volume = audio.getStreamVolume(stream)
            }
        }
        val filter = IntentFilter().apply {
            addAction("android.media.VOLUME_CHANGED_ACTION")
            addAction(Intent.ACTION_HEADSET_PLUG)
            addAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        volume = audio.getStreamVolume(stream)
        onDispose { context.unregisterReceiver(receiver) }
    }
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(R.drawable.ic_speaker_24dp), null, Modifier.size(20.dp), secondary)
        Spacer(Modifier.width(10.dp))
        PlayerSlider(
            value = preview ?: animated,
            maximum = maximum.toFloat(),
            description = stringResource(R.string.player_volume),
            onChange = {
                preview = it
                val level = it.roundToInt()
                if (level != volume) {
                    audio.setStreamVolume(stream, level, 0)
                    volume = audio.getStreamVolume(stream)
                }
            },
            onFinished = { preview = null },
            modifier = Modifier.weight(1f),
            enabled = !audio.isVolumeFixed
        )
        Spacer(Modifier.width(10.dp))
        Icon(painterResource(R.drawable.ic_speaker_wave_3_24dp), null, Modifier.size(20.dp), secondary)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TimerDialog(player: MediaController, duration: Int, dismiss: () -> Unit) {
    val minutes = if (duration == 0) 30 else ((duration + 59_999) / 60_000).coerceIn(1, 1439)
    val state = rememberTimePickerState(
        initialHour = minutes / 60,
        initialMinute = minutes % 60,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(stringResource(R.string.player_timer)) },
        containerColor = colorResource(R.color.contrast_cardBackground),
        shape = RoundedCornerShape(20.dp),
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                TimeInput(state)
                if (duration > 0) TextButton(onClick = { player.setTimer(0); dismiss() }) {
                    Text(stringResource(R.string.player_stop_timer))
                }
            }
        },
        confirmButton = {
            TextButton(enabled = state.hour + state.minute > 0, onClick = {
                player.setTimer((state.hour * 60 + state.minute) * 60_000)
                dismiss()
            }) { Text(stringResource(android.R.string.ok)) }
        },
        dismissButton = { TextButton(onClick = dismiss) { Text(stringResource(android.R.string.cancel)) } }
    )
}
