package com.vidalwannabe.cicada.ui.compose.player

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidalwannabe.cicada.logic.utils.LrcUtils.Label
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils.Lyric
import kotlin.math.sin
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.LyricsMotion
import com.vidalwannabe.cicada.designsystem.components.player.PlayerLayout
import com.vidalwannabe.cicada.designsystem.components.player.playerPrimary

/** A timed word can cross a line break. Measure the actual glyph extents once
 * per text layout instead of allocating styled strings at display frame rate. */
private data class WordRun(
    val left: Float, val top: Float, val right: Float, val bottom: Float,
    val rtl: Boolean, val start: Long, val end: Long
)

private fun TextLayoutResult.runs(lyric: Lyric) = buildList {
    var cursor = 0
    val length = layoutInput.text.length
    for ((boundary, start, end) in lyric.wordTimestamps) {
        val stop = boundary.coerceIn(cursor, length)
        val word = cursor
        while (cursor < stop) {
            val line = getLineForOffset(cursor)
            val rtl = getBidiRunDirection(cursor) == ResolvedTextDirection.Rtl
            val first = cursor
            val box = getBoundingBox(cursor++)
            var left = box.left
            var right = box.right
            while (cursor < stop && cursor < getLineEnd(line) &&
                (getBidiRunDirection(cursor) == ResolvedTextDirection.Rtl) == rtl) {
                val glyph = getBoundingBox(cursor++)
                left = minOf(left, glyph.left)
                right = maxOf(right, glyph.right)
            }
            fun time(index: Int) = start + (end - start) * (index - word) / (stop - word)
            if (right > left) add(WordRun(left, getLineTop(line), right, getLineBottom(line),
                rtl, time(first), time(cursor)))
        }
    }
}

private const val WAITING_INK = .53f

private fun Modifier.reveal(runs: List<WordRun>, clock: State<Long>, strength: State<Float>) =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithCache {
        val waiting = Color.White.copy(1f - WAITING_INK)
        val feather = 12.dp.toPx()
        // Translate a cached shader with the active word instead of allocating one per frame.
        val forward = Brush.horizontalGradient(listOf(Color.Transparent, waiting), -feather, feather)
        val reverse = Brush.horizontalGradient(listOf(waiting, Color.Transparent), -feather, feather)
        onDrawWithContent {
            drawContent()
            val ms = clock.value
            // Fade in the word mask with the line. Applying it in one frame
            // would darken the new line just before it lights up.
            val alpha = strength.value
            for (run in runs) {
                if (ms >= run.end) continue
                val origin = Offset(run.left, run.top)
                val area = Size(run.right - run.left, run.bottom - run.top)
                if (ms <= run.start) {
                    drawRect(waiting, origin, area, alpha = alpha, blendMode = BlendMode.DstOut)
                } else {
                    val part = lyricWordProgress(ms, run.start, run.end)
                    val advance = (area.width + feather * 2f) * part - feather
                    val edge = if (run.rtl) run.right - advance else run.left + advance
                    translate(left = edge) {
                        drawRect(if (run.rtl) reverse else forward, Offset(run.left - edge, run.top),
                            area, alpha = alpha, blendMode = BlendMode.DstOut)
                    }
                }
            }
        }
    }

@Composable
internal fun Verse(
    line: Lyric, alignEnd: Boolean, selected: Boolean, position: State<Long>
) {
    val screen = LocalConfiguration.current
    val font = PlayerLayout.verseSize(line.startTimestamp != null, line.label == Label.Background,
        screen.screenHeightDp, screen.screenWidthDp)
    var measured by remember(line) { mutableStateOf<TextLayoutResult?>(null) }
    val mask = if (line.wordTimestamps.isNotEmpty()) animateFloatAsState(
        if (selected) 1f else 0f, LyricsMotion.focus, label = "Word emphasis"
    ) else null
    val timed = selected && mask != null
    val parts = if (timed) remember(line, measured) { measured?.runs(line).orEmpty() } else emptyList()
    val alignment = if (alignEnd) TextAlign.End else TextAlign.Start
    Text(line.content, Modifier.fillMaxWidth().then(if (mask != null && parts.isNotEmpty())
        Modifier.reveal(parts, position, mask) else Modifier),
        color = if (timed && measured == null) playerPrimary.copy(WAITING_INK) else playerPrimary,
        fontSize = font, lineHeight = font * 1.21f, style = musicTypography.headlineLarge,
        letterSpacing = (-.52).sp, textAlign = alignment,
        onTextLayout = { if (line.wordTimestamps.isNotEmpty()) measured = it })
    if (line.translationContent.isNotBlank()) {
        Text(line.translationContent, Modifier.fillMaxWidth().padding(top = 5.dp),
            playerPrimary.copy(.79f), style = musicTypography.titleLarge, textAlign = alignment)
    }
}

@Composable
internal fun Instrumental(line: Lyric, position: State<Long>) {
    val start = line.startTimestamp ?: return
    val end = line.endTimestamp ?: return
    Canvas(Modifier.size(65.dp, 38.dp)) {
        val ms = position.value
        if (ms !in start..end) return@Canvas
        val progress = lyricWordProgress(ms, start, end)
        val fade = ((end - ms).toFloat() / 380f).coerceIn(0f, 1f)
        repeat(3) { index ->
            val phase = sin(((ms - start) / 260.0 - index * .63)).toFloat()
            val lit = (progress * 3 - index).coerceIn(0f, 1f)
            drawCircle(Color.White.copy((.36f + lit * .64f) * fade),
                (5.5f + phase * .85f).dp.toPx() * fade,
                Offset((8 + 20 * index).dp.toPx(), size.height * .5f + (phase * 1.5f).dp.toPx()))
        }
    }
}
