package com.vidalwannabe.cicada.ui.compose.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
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
import kotlinx.coroutines.delay
import com.vidalwannabe.cicada.designsystem.interaction.HapticCue
import com.vidalwannabe.cicada.designsystem.interaction.rememberHaptic
import com.vidalwannabe.cicada.designsystem.effects.lyricFade
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.LyricsMotion
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.player.PlayerLayout
import com.vidalwannabe.cicada.designsystem.components.player.playerPrimary
import com.vidalwannabe.cicada.designsystem.components.player.playerSecondary

@Composable
internal fun Lyrics(
    player: MediaController, lyrics: List<Lyric>, playing: Boolean, revealControls: () -> Boolean
) {
    val reveal by rememberUpdatedState(revealControls)
    val track = player.currentMediaItem?.mediaId
    if (lyrics.isEmpty()) {
        var show by remember(track) { mutableStateOf(false) }
        LaunchedEffect(track) { delay(450); show = true }
        AnimatedVisibility(show, enter = fadeIn(LyricsMotion.empty)) {
            Column(Modifier.fillMaxSize().padding(horizontal = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(painterResource(R.drawable.ic_nowplaying_lyrics), null, Modifier.size(42.dp), playerSecondary)
                Text(stringResource(R.string.no_lyric_found), Modifier.padding(top = 12.dp), playerPrimary,
                    style = musicTypography.titleLarge, textAlign = TextAlign.Center)
            }
        }
        return
    }
    val duration = player.duration.takeIf { it > 0 }
    key(track, lyrics, duration) {
        val lines = remember { presentedLyrics(lyrics, duration) }
        val timeline = remember { LyricTimeline(lines) }
        val feedback = rememberHaptic(HapticCue.Action)
        val density = LocalDensity.current.density
        val motion = remember(density) { VerseMotion(density) }
        val timed = remember { lines.any { it.startTimestamp != null } }
        val duet = remember { lines.any(Lyric::otherSpeaker) }
        var touching by remember { mutableStateOf(false) }
        var browsing by remember { mutableStateOf(false) }
        var generation by remember { mutableIntStateOf(0) }
        var requestedLine by remember { mutableIntStateOf(-1) }
        val position = remember(player) { mutableLongStateOf(player.currentPosition) }
        val interval by remember(position) { derivedStateOf { timeline.interval(position.longValue) } }
        val active = remember(interval) { timeline.visible(interval) }
        val target = remember(interval, requestedLine) {
            if (timed) timeline.scrollTarget(interval, active, requestedLine) else null
        }
        val list = rememberLazyListState(target ?: 0)
        val dragging by list.interactionSource.collectIsDraggedAsState()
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
        LaunchedEffect(interval, requestedLine) {
            if (requestedLine >= 0 && requestedLine !in active) requestedLine = -1
        }
        // A backing vocal can start or finish while the lead is still moving.
        // Only a new destination or a user gesture should interrupt that scroll.
        LaunchedEffect(target, touching, browsing, generation, motion) {
            if (target == null || touching || browsing) return@LaunchedEffect
            motion.follow(list, target, immediate = requestedLine >= 0 && target != motion.focus)
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // The controls animate the viewport height. Keep the singing line
            // anchored when they disappear or return.
            val inset = if (!timed) 26.dp else minOf(maxWidth * .18f, 76.dp, maxHeight * .28f)
            val margin = PlayerLayout.inset(maxWidth < 360.dp)
            LazyColumn(
                Modifier.fillMaxSize().lyricFade().pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        // The first tap reveals hidden controls without seeking to this verse.
                        if (reveal()) down.consume()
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
                            feedback()
                            browsing = false
                            requestedLine = row
                            player.seekTo(start)
                            if (!player.isPlaying && player.isCommandAvailable(Player.COMMAND_PLAY_PAUSE)) player.play()
                        } else Modifier
                    if (line.content.isBlank() && start != null) {
                        // A future instrumental break must not leave an empty verse
                        // between lyrics. Keep the outgoing slot until scrolling settles.
                        AnimatedVisibility(selected,
                            enter = expandVertically(LyricsMotion.breakIn, expandFrom = Alignment.Top) + fadeIn(LyricsMotion.breakTint),
                            exit = shrinkVertically(LyricsMotion.breakOut,
                                shrinkTowards = Alignment.Top)) {
                            Box(Modifier.fillMaxWidth().padding(horizontal = margin, vertical = 10.dp)) {
                                Instrumental(line, position)
                            }
                        }
                        return@items
                    }
                    Column(Modifier.fillMaxWidth().then(seek)
                        .verseMotion(row, motion, selected, browsing, playing, alignEnd)
                        .padding(start = if (alignEnd && duet) margin * 2 else margin,
                            end = if (!alignEnd && duet) margin * 2 else margin,
                            top = if (background) 0.dp else 10.dp, bottom = 11.dp),
                        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
                        Verse(line, alignEnd, selected, position)
                    }
                }
            }
        }
    }
}

private fun Lyric.otherSpeaker() = label == Label.Voice2 || label == Label.Female
