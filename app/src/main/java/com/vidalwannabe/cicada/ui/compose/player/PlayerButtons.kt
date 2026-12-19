package com.vidalwannabe.cicada.ui.compose.player

import android.content.ActivityNotFoundException
import android.content.Intent
import android.media.MediaRouter2
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.components.player.PlayerButton
import com.vidalwannabe.cicada.designsystem.components.player.PlayerLayout
import com.vidalwannabe.cicada.designsystem.components.player.playerPrimary
import com.vidalwannabe.cicada.designsystem.components.player.playerSecondary
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.PlayerMotion
import com.vidalwannabe.cicada.ui.MainActivity

@Composable
internal fun PlayerControls(
    activity: MainActivity, player: MediaController, playing: Boolean,
    compact: Boolean, panel: Panel, setPanel: (Panel) -> Unit, timer: () -> Unit
) {
    val transport = PlayerLayout.transportHeight(compact)
    val glyph = PlayerLayout.transportGlyph(compact)
    Row(Modifier.fillMaxWidth().height(transport).padding(horizontal = if (compact) 10.dp else 22.dp),
        Arrangement.SpaceBetween, Alignment.CenterVertically) {
        val button = Modifier.size(PlayerLayout.transportTarget(compact))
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
    Row(Modifier.fillMaxWidth().heightIn(min = if (compact) 48.dp else 58.dp)
        .padding(horizontal = if (compact) 16.dp else 23.dp),
        Arrangement.SpaceBetween, Alignment.Top) {
        val lyrics = panel == Panel.Lyrics
        val queue = panel == Panel.Queue
        PlayerButton(if (lyrics) R.drawable.ic_nowplaying_lyricson else R.drawable.ic_nowplaying_lyrics,
            R.string.dialog_lyrics, 26.dp, tint = playerSecondary, checked = lyrics, highlight = lyrics
        ) { setPanel(if (lyrics) Panel.Album else Panel.Lyrics) }
        Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
            val output = rememberAudioOutput()
            PlayerButton(output.icon, R.string.player_output, 25.dp,
                tint = playerSecondary, onLongClick = timer) { activity.showAudioOutput() }
            output.name?.let { name ->
                Text(name, Modifier.padding(top = 38.dp).padding(horizontal = 4.dp),
                    color = playerSecondary, style = musicTypography.labelSmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Box {
            PlayerButton(R.drawable.ic_nowplaying_queue, R.string.player_queue, 26.dp,
                tint = playerSecondary, checked = queue, highlight = queue, onLongClick = timer
            ) { setPanel(if (queue) Panel.Album else Panel.Queue) }
            ModeBadge(player, activity.playerSessionListener.timer > 0,
                Modifier.align(Alignment.TopEnd).offset(4.dp, (-2).dp))
        }
    }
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
    Crossfade(symbol, modifier.size(20.dp), PlayerMotion.mode, label = "Playback mode") { icon ->
        if (icon != null) Icon(painterResource(icon), null, Modifier.fillMaxSize()
            .background(Color.Black.copy(.24f), CircleShape).padding(3.dp), playerPrimary)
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
