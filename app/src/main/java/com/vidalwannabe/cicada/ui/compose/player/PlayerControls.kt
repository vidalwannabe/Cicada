package com.vidalwannabe.cicada.ui.compose.player

import com.vidalwannabe.cicada.core.playback.Quality
import com.vidalwannabe.cicada.core.playback.qualityOf
import com.vidalwannabe.cicada.core.playback.quality
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.text.style.TextOverflow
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
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.ui.compose.*
import com.vidalwannabe.cicada.ui.components.controls.PlaybackProgress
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
    val quality = remember(player, item, player.currentTracks) {
        player.currentTracks.groups.firstNotNullOfOrNull { group ->
            (0 until group.length).firstNotNullOfOrNull { index ->
                if (!group.isTrackSelected(index)) null
                else group.getTrackFormat(index).let { qualityOf(it.sampleMimeType, it.codecs) }
            }
        } ?: item.quality()
    }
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
                if (target != null && player.currentMediaItem?.mediaId == item.mediaId) player.seekTo(target.toLong())
                preview = null
                onScrub(false)
            }
        )
        val elapsed = remember(progress?.position?.div(1000)) { progress?.elapsed ?: "0:00" }
        val remaining = remember(progress?.let { (it.duration - it.position) / 1000 }) {
            progress?.remaining ?: "-0:00"
        }
        ProgressLabels(elapsed, remaining, quality, preview != null)
    }
}

@Composable
private fun ProgressLabels(elapsed: String, remaining: String, quality: Quality?, scrubbing: Boolean) {
    val color by animateColorAsState(if (scrubbing) primary else secondary, tween(130), label = "Time contrast")
    val style = remember { musicTypography.labelMedium.copy(fontSize = 12.sp, fontFeatureSettings = "tnum") }
    Row(Modifier.fillMaxWidth().heightIn(min = 17.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(elapsed, Modifier.weight(1f), color, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (quality != null) QualityBadge(quality, color)
        Text(remaining, Modifier.weight(1f), color, style = style, maxLines = 1,
            textAlign = androidx.compose.ui.text.style.TextAlign.End, overflow = TextOverflow.Ellipsis)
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
    val pressed by interactions.collectIsPressedAsState()
    val adjusting = dragging || pressed
    val opacity by animateFloatAsState(if (adjusting) 1f else .68f, tween(130), label = "Slider tint")
    val thickness by animateFloatAsState(if (adjusting) 12f else 6f, tween(140), label = "Track height")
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
            Canvas(Modifier.fillMaxWidth().height(12.dp)) {
                val height = thickness.dp.toPx()
                val top = (size.height - height) / 2f
                val fraction = (state.value / maximum).coerceIn(0f, 1f)
                val radius = CornerRadius(height / 2f)
                drawRoundRect(secondary.copy(alpha = .26f), Offset(0f, top), Size(size.width, height), radius)
                if (fraction > 0) {
                    val width = size.width * fraction
                    val left = if (layoutDirection == LayoutDirection.Ltr) 0f else size.width - width
                    drawRoundRect(primary.copy(alpha = opacity), topLeft = Offset(left, top),
                        size = Size(width, height), cornerRadius = radius)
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
        // The plain speaker fills more of its viewport than the horn in the three-wave icon.
        Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.ic_speaker_24dp), null, Modifier.size(12.5.dp), secondary)
        }
        Spacer(Modifier.width(10.dp))
        PlayerSlider(
            value = preview ?: animated,
            maximum = maximum.toFloat(),
            description = stringResource(R.string.player_volume),
            onChange = {
                preview = it
                val level = it.roundToInt()
                if (level != volume) {
                    try { audio.setStreamVolume(stream, level, 0) } catch (_: SecurityException) { preview = null }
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
