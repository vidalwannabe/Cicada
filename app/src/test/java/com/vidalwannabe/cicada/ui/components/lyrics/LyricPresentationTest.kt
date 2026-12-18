package com.vidalwannabe.cicada.ui.components.lyrics

import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils.Lyric
import org.junit.Assert.*
import org.junit.Test

class LyricPresentationTest {
    @Test fun clockHonorsRatePauseAndSeek() {
        val clock = LyricClock()
        clock.sample(100, 10_000_000, 1.5f)
        assertEquals(250, clock.at(110_000_000))
        clock.sample(200, 110_000_000, 0f)
        assertEquals(200, clock.at(410_000_000))
        clock.sample(40, 410_000_000, 1f, seek = true)
        assertEquals(50, clock.at(420_000_000))
    }

    @Test fun intervalsMatchFullScanIncludingOverlapsEndAndRewind() {
        val lines = listOf(Lyric(100, 500), Lyric(200, 410), Lyric(500, Long.MAX_VALUE))
        val timeline = LyricTimeline(lines)
        for (time in listOf(0L, 100L, 450L, 500L, 501L, 10000L, 410L, 411L, 199L)) {
            assertEquals(LyricsSynchronizer.activeLines(lines, time), timeline.visible(timeline.interval(time)))
        }
    }

    @Test fun instrumentalDotsOnlyAppearInMeasuredSilence() {
        val lines = listOf(Lyric(3_000, 9_000, "First"), Lyric(4_000, 5_000, "Duet"),
            Lyric(10_000, 11_000, "Still singing"), Lyric(15_000, 19_000, "Last"))
        val cues = presentedLyrics(lines)
        assertEquals(listOf(Lyric(0, 2999), Lyric(11_000, 14999)), cues.filter { it.content.isBlank() })
        val untimed = listOf(Lyric(content = "Free text"))
        assertSame(untimed, presentedLyrics(untimed))
    }

    @Test fun outroRequiresKnownEndsAndEnoughSilence() {
        val lines = listOf(Lyric(0, 5000, "Last line"))
        assertEquals(lines, presentedLyrics(lines))
        assertEquals(lines, presentedLyrics(lines, 7399))
        assertEquals(lines + Lyric(5000, 7399), presentedLyrics(lines, 7400))
        for (end in listOf(null, Long.MAX_VALUE, 9000L)) {
            val incomplete = listOf(Lyric(0, end, "Last line"))
            assertEquals(incomplete, presentedLyrics(incomplete, 8000))
        }
    }
}
