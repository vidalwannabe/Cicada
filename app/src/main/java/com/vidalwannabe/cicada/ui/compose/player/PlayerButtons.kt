package com.vidalwannabe.cicada.ui.compose.player

import android.content.ActivityNotFoundException
import android.content.Intent
import android.media.MediaRouter2
import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.ui.MainActivity
import com.vidalwannabe.cicada.ui.compose.musicTap

internal val primary = Color.White
internal val secondary = Color.White.copy(alpha = .76f)

@Composable
internal fun PlayerButton(
    icon: Int, description: Int, iconSize: Dp,
    modifier: Modifier = Modifier, tint: Color = primary,
    checked: Boolean? = null, enabled: Boolean = true,
    circle: Boolean = false, highlight: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val view = LocalView.current
    val buttonColor by animateColorAsState(when {
        highlight -> Color.White.copy(.76f)
        circle -> Color.White.copy(.135f)
        else -> Color.Transparent
    }, tween(185), label = "Player button")
    val glyphColor by animateColorAsState(if (highlight) Color(0xFF38363A) else tint,
        tween(180), label = "Player symbol")
    Box(modifier.size(48.dp)
        .semantics { if (checked != null) selected = checked }
        .musicTap(enabled, scale = .82f, onLongClick = onLongClick) {
            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            onClick()
        }, Alignment.Center) {
        Box(Modifier.size(if (circle) 29.dp else maxOf(iconSize, 32.dp))
            .background(buttonColor, if (circle) CircleShape else RoundedCornerShape(7.dp)), Alignment.Center) {
            Crossfade(icon, animationSpec = tween(155), label = "Player icon") { glyph ->
                Icon(painterResource(glyph), stringResource(description), Modifier.size(iconSize), glyphColor)
            }
        }
    }
}

@Composable
internal fun PlayerControls(
    activity: MainActivity, player: MediaController, playing: Boolean,
    compact: Boolean, panel: Panel, setPanel: (Panel) -> Unit, timer: () -> Unit
) {
    val transport = if (compact) 66.dp else 92.dp
    val glyph = if (compact) 40.dp else 46.dp
    Row(Modifier.fillMaxWidth().height(transport).padding(horizontal = if (compact) 10.dp else 22.dp),
        Arrangement.SpaceBetween, Alignment.CenterVertically) {
        val button = Modifier.size(if (compact) 60.dp else 72.dp)
        PlayerButton(R.drawable.ic_apple_previous, R.string.player_previous, glyph, button,
            onClick = player::seekToPrevious)
        PlayerButton(if (playing) R.drawable.ic_apple_pause else R.drawable.ic_apple_play,
            if (playing) R.string.player_pause else R.string.player_play, glyph, button,
            onClick = activity.playback::togglePlayback)
        PlayerButton(R.drawable.ic_apple_next, R.string.player_next, glyph, button,
            onClick = activity.playback::next)
    }
    if (!compact) Spacer(Modifier.height(19.dp))
    Volume()
    Spacer(Modifier.height(if (compact) 1.dp else 5.dp))
    Row(Modifier.fillMaxWidth().padding(horizontal = if (compact) 16.dp else 23.dp),
        Arrangement.SpaceBetween, Alignment.CenterVertically) {
        val lyrics = panel == Panel.Lyrics
        val queue = panel == Panel.Queue
        PlayerButton(if (lyrics) R.drawable.ic_nowplaying_lyricson else R.drawable.ic_nowplaying_lyrics,
            R.string.dialog_lyrics, 26.dp, tint = secondary, checked = lyrics, highlight = lyrics
        ) { setPanel(if (lyrics) Panel.Album else Panel.Lyrics) }
        PlayerButton(R.drawable.ic_audio_output, R.string.player_output, 25.dp,
            tint = secondary, onLongClick = timer) { activity.showAudioOutput() }
        Box {
            PlayerButton(R.drawable.ic_nowplaying_queue, R.string.player_queue, 26.dp,
                tint = secondary, checked = queue, highlight = queue, onLongClick = timer
            ) { setPanel(if (queue) Panel.Album else Panel.Queue) }
            ModeBadge(player, activity.playerSessionListener.timer > 0,
                Modifier.align(Alignment.TopEnd).offset(4.dp, (-2).dp))
        }
    }
    if (!compact) Spacer(Modifier.height(10.dp))
}

@Composable
private fun ModeBadge(player: MediaController, timerOn: Boolean, modifier: Modifier) {
    fun mode() = when {
        timerOn -> R.drawable.ic_timer_24dp
        player.repeatMode == Player.REPEAT_MODE_ONE -> R.drawable.ic_repeat_one
        player.repeatMode == Player.REPEAT_MODE_ALL -> R.drawable.ic_repeat
        player.shuffleModeEnabled -> R.drawable.ic_shuffle
        else -> null
    }
    var symbol by remember(player, timerOn) { mutableStateOf(mode()) }
    DisposableEffect(player, timerOn) {
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) { symbol = mode() }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }
    Crossfade(symbol, modifier.size(20.dp), tween(160), label = "Playback mode") { icon ->
        if (icon != null) Icon(painterResource(icon), null, Modifier.fillMaxSize()
            .background(Color.Black.copy(.24f), CircleShape).padding(3.dp), primary)
    }
}

private fun MainActivity.showAudioOutput() {
    if (Build.VERSION.SDK_INT >= 34 && runCatching {
            MediaRouter2.getInstance(this).showSystemOutputSwitcher()
        }.getOrDefault(false)) return
    try {
        startActivity(Intent(Settings.Panel.ACTION_VOLUME))
    } catch (_: ActivityNotFoundException) {
        startActivity(Intent(Settings.ACTION_SOUND_SETTINGS))
    }
}
