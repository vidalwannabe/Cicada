package com.vidalwannabe.cicada.ui.compose.player

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.LrcUtils.Label
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils.Lyric
import com.vidalwannabe.cicada.ui.components.lyrics.*
import com.vidalwannabe.cicada.ui.compose.musicTap
import com.vidalwannabe.cicada.ui.compose.musicTypography
import kotlinx.coroutines.delay

@Composable
internal fun Lyrics(player: MediaController, lyrics: List<Lyric>, playing: Boolean) {
    val track = player.currentMediaItem?.mediaId
    if (lyrics.isEmpty()) {
        var show by remember(track) { mutableStateOf(false) }
        LaunchedEffect(track) { delay(450); show = true }
        AnimatedVisibility(show, enter = fadeIn(tween(220))) {
            Column(Modifier.fillMaxSize().padding(horizontal = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(painterResource(R.drawable.ic_nowplaying_lyrics), null, Modifier.size(42.dp), secondary)
                Text(stringResource(R.string.no_lyric_found), Modifier.padding(top = 12.dp), primary,
                    style = musicTypography.titleLarge, textAlign = TextAlign.Center)
            }
        }
        return
    }
    val duration = player.duration.takeIf { it > 0 }
    key(track, lyrics, duration) {
        val lines = remember { presentedLyrics(lyrics, duration) }
        val timeline = remember { LyricTimeline(lines) }
        val list = rememberLazyListState(remember {
            val now = player.currentPosition
            val cues = timeline.visible(timeline.interval(now))
            cues.firstOrNull { lines[it].content.isBlank() }
                ?: LyricsSynchronizer.scrollTarget(lines, cues, now, -1) ?: 0
        })
        val view = LocalView.current
        val density = LocalDensity.current.density
        val motion = remember(density) { VerseMotion(density) }
        val timed = remember { lines.any { it.startTimestamp != null } }
        val duet = remember { lines.any(Lyric::otherSpeaker) }
        var touching by remember { mutableStateOf(false) }
        val dragging by list.interactionSource.collectIsDraggedAsState()
        var browsing by remember { mutableStateOf(false) }
        var generation by remember { mutableIntStateOf(0) }
        var requestedLine by remember { mutableIntStateOf(-1) }
        val position = remember(player) { mutableLongStateOf(player.currentPosition) }
        val interval by remember(position) { derivedStateOf { timeline.interval(position.longValue) } }
        val active = remember(interval) { timeline.visible(interval) }
        val sweeping = active.any { lines[it].content.isBlank() || lines[it].wordTimestamps.isNotEmpty() }
        SyncLyricPosition(player, playing && timed, position, timeline.nextChange(interval), sweeping) {
            browsing = false
            generation++
        }
        LaunchedEffect(dragging, touching) {
            if (dragging) browsing = true
            if (!dragging && !touching && browsing) {
                delay(3_500)
                browsing = false
            }
        }
        LaunchedEffect(interval, touching, browsing, requestedLine, generation, motion) {
            if (!timed || touching || browsing) return@LaunchedEffect
            if (requestedLine >= 0 && requestedLine !in active) {
                requestedLine = -1
                return@LaunchedEffect
            }
            val pause = active.firstOrNull { lines[it].content.isBlank() }
            val target = pause ?: LyricsSynchronizer.scrollTarget(lines, active, position.value, requestedLine)
                ?: return@LaunchedEffect
            motion.follow(list, target, immediate = requestedLine >= 0 && target != motion.focus)
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val inset = if (!timed) 26.dp else (maxHeight * .16f).coerceIn(24.dp, 84.dp)
            val margin = if (maxWidth < 360.dp) 24.dp else 32.dp
            LazyColumn(
                Modifier.fillMaxSize().lyricFade().pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        touching = true
                        try {
                            do {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                            } while (event.changes.any { it.pressed })
                        } finally {
                            touching = false
                        }
                    }
                },
                state = list,
                contentPadding = PaddingValues(top = inset, bottom = if (timed)
                    (maxHeight - inset - 38.dp).coerceAtLeast(28.dp) else 28.dp)
            ) {
                items(lines.size) { row ->
                    val line = lines[row]
                    val background = line.label == Label.Background
                    val alignEnd = line.otherSpeaker() || (background && lines.getOrNull(row - 1)?.otherSpeaker() == true)
                    val start = line.startTimestamp
                    val selected = row in active || start == null
                    val seek = if (start != null && player.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM))
                        Modifier.musicTap(scale = .97f) {
                            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                            browsing = false
                            requestedLine = row
                            player.seekTo(start)
                            if (!player.isPlaying && player.isCommandAvailable(Player.COMMAND_PLAY_PAUSE)) player.play()
                        } else Modifier
                    Column(Modifier.fillMaxWidth().then(seek)
                        .verseMotion(row, motion, selected, browsing || !playing, alignEnd)
                        .padding(start = if (alignEnd && duet) margin * 2 else margin,
                            end = if (!alignEnd && duet) margin * 2 else margin,
                            top = if (background) 0.dp else 10.dp, bottom = 11.dp),
                        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
                        if (line.content.isBlank() && start != null) Instrumental(line, position, selected)
                        else Verse(line, alignEnd, selected, position)
                    }
                }
            }
        }
    }
}

private fun Lyric.otherSpeaker() = label == Label.Voice2 || label == Label.Female
