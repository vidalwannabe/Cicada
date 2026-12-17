package org.akanework.gramophone.ui.compose.player

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.delay
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.GramophonePlaybackService
import org.akanework.gramophone.logic.utils.LrcUtils.Label
import org.akanework.gramophone.logic.utils.MediaStoreUtils.Lyric
import org.akanework.gramophone.ui.components.lyrics.LyricsSynchronizer

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
internal fun Lyrics(player: MediaController, lyrics: List<Lyric>, playing: Boolean) {
    if (lyrics.isEmpty()) {
        var show by remember(player.currentMediaItem?.mediaId) { mutableStateOf(false) }
        LaunchedEffect(player.currentMediaItem?.mediaId) { delay(450); show = true }
        if (show) Column(Modifier.fillMaxSize().padding(horizontal = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(painterResource(R.drawable.ic_nowplaying_lyrics), null, Modifier.size(42.dp), secondary)
            Text(stringResource(R.string.no_lyric_found), Modifier.padding(top = 12.dp), primary, 19.sp,
                fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        }
        return
    }
    val position = playbackPosition(player, playing) {
        // The remote Media3 controller can report the wrong position at the end of a track.
        GramophonePlaybackService.instanceForWidgetAndLyricsOnly?.endedWorkaroundPlayer?.currentPosition
            ?: player.currentPosition
    }

    val view = LocalView.current
    key(lyrics) {
        val list = rememberLazyListState()
        var touching by remember { mutableStateOf(false) }
        val dragging by list.interactionSource.collectIsDraggedAsState()
        var browsing by remember { mutableStateOf(false) }
        LaunchedEffect(dragging, touching) {
            if (dragging) browsing = true
            if (!dragging && !touching && browsing) {
                delay(3500)
                browsing = false
            }
        }
        var requestedLine by remember { mutableIntStateOf(-1) }
        var focusedLine by remember { mutableIntStateOf(-1) }
        var seekGeneration by remember { mutableIntStateOf(0) }
        DisposableEffect(player) {
            val listener = object : Player.Listener {
                override fun onPositionDiscontinuity(oldPosition: Player.PositionInfo,
                    newPosition: Player.PositionInfo, reason: Int) {
                    if (reason == Player.DISCONTINUITY_REASON_SEEK) {
                        browsing = false
                        seekGeneration++
                    }
                }
            }
            player.addListener(listener)
            onDispose { player.removeListener(listener) }
        }
        val active by remember { derivedStateOf { LyricsSynchronizer.activeLines(lyrics, position.value) } }
        val mask = colorResource(R.color.contrast_lyric_defaultColor)
        val highlight = colorResource(R.color.contrast_lyric_highlightColor)
        val translationHighlight = colorResource(R.color.contrast_lyric_highlightTranslationColor)
        val short = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 500
        val inset = if (short) 32.dp else 58.dp
        val leadInset = with(LocalDensity.current) { inset.roundToPx() }
        val duet = remember { lyrics.any(Lyric::otherSpeaker) }
        val timed = remember { lyrics.any { it.startTimestamp != null } }
        LaunchedEffect(active, touching, browsing, requestedLine, seekGeneration) {
            if (!timed || touching || browsing) return@LaunchedEffect
            if (requestedLine !in active && requestedLine >= 0) {
                requestedLine = -1
                return@LaunchedEffect
            }
            val target = LyricsSynchronizer.scrollTarget(lyrics, active, position.value, requestedLine)
                ?: return@LaunchedEffect
            val slot = list.layoutInfo.visibleItemsInfo.firstOrNull { it.index == target }
            if (focusedLine == target && slot != null && kotlin.math.abs(slot.offset + leadInset) < 2) {
                return@LaunchedEffect
            }
            if (focusedLine < 0 || requestedLine >= 0) list.scrollToItem(target, -leadInset)
            else list.animateScrollToItem(target, -leadInset)
            focusedLine = target
        }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            LazyColumn(
                Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        val fade = minOf(28.dp.toPx(), size.height / 3f)
                        if (fade > 0f) {
                            drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black), endY = fade),
                                size = androidx.compose.ui.geometry.Size(size.width, fade), blendMode = BlendMode.DstIn)
                            drawRect(Brush.verticalGradient(listOf(Color.Black, Color.Transparent),
                                startY = size.height - fade, endY = size.height),
                                topLeft = Offset(0f, size.height - fade),
                                size = androidx.compose.ui.geometry.Size(size.width, fade), blendMode = BlendMode.DstIn)
                        }
                    }.pointerInput(Unit) {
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
                contentPadding = PaddingValues(
                    top = if (timed) inset else 16.dp,
                    bottom = if (timed) (maxHeight - 110.dp).coerceAtLeast(28.dp) else 24.dp
                )
            ) {
                items(lyrics.size) { row ->
                    val line = lyrics[row]
                    val alignEnd = line.otherSpeaker() ||
                        (line.label == Label.Background && lyrics.getOrNull(row - 1)?.otherSpeaker() == true)
                    val synced = line.startTimestamp != null
                    val selected = row in active && synced
                    val ink by animateColorAsState(
                        if (selected || !synced) highlight else if (browsing) secondary else mask,
                        tween(200), label = "Lyric highlight")
                    val seek = Modifier.clickable(enabled = synced &&
                        player.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM)) {
                        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                        browsing = false
                        requestedLine = row
                        player.seekTo(line.startTimestamp ?: return@clickable)
                        if (!player.isPlaying && player.isCommandAvailable(Player.COMMAND_PLAY_PAUSE)) player.play()
                    }
                    Column(Modifier.fillMaxWidth().then(if (synced) seek else Modifier)
                        .padding(
                            start = if (alignEnd && duet) 76.dp else 32.dp,
                            end = if (!alignEnd && duet) 76.dp else 32.dp,
                            top = if (line.label == Label.Background) 0.dp else 8.dp,
                            bottom = 8.dp
                        )
                    ) {
                        if (line.content.isEmpty()) Spacer(Modifier.height(18.dp))
                        else LyricText(line, alignEnd, ink, mask, selected, position)
                        if (line.translationContent.isNotEmpty()) {
                            Text(line.translationContent, Modifier.fillMaxWidth(),
                                if (selected || !synced) translationHighlight else mask,
                                18.sp, fontWeight = FontWeight.Medium,
                                textAlign = if (alignEnd) TextAlign.End else TextAlign.Start)
                        }
                    }
                }
            }
        }
    }
}

private fun Lyric.otherSpeaker() = label == Label.Voice2 || label == Label.Female

@Composable
private fun LyricText(
    line: Lyric, alignEnd: Boolean, color: Color, dim: Color, selected: Boolean, position: State<Long>
) {
    val annotated = if (selected && line.wordTimestamps.isNotEmpty()) {
        buildAnnotatedString {
            val positionMs = position.value
            var start = 0
            for ((boundary, beginMs, endMs) in line.wordTimestamps) {
                val end = boundary.coerceIn(start, line.content.length)
                withStyle(SpanStyle(color = lerp(dim, color, lyricWordProgress(positionMs, beginMs, endMs)))) {
                    append(line.content.substring(start, end))
                }
                start = end
            }
            append(line.content.substring(start))
        }
    } else remember(line.content) { buildAnnotatedString { append(line.content) } }
    val size = when {
        line.startTimestamp == null -> 21.sp
        line.label == Label.Background -> 22.sp
        androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 500 -> 26.sp
        else -> 31.sp
    }
    Text(annotated, Modifier.fillMaxWidth(), color, size, fontWeight = FontWeight.Bold,
        textAlign = if (alignEnd) TextAlign.End else TextAlign.Start, lineHeight = size * 1.14f)
}
