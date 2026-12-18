package com.vidalwannabe.cicada.ui.components.lyrics

import com.vidalwannabe.cicada.logic.utils.LrcUtils.Label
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

    @Test fun idleClockWakesBeforeNextBoundaryAtVariablePlaybackSpeeds() {
        val timeline = LyricTimeline(listOf(Lyric(100, 200), Lyric(150, 300)))
        assertEquals(100L, timeline.nextChange(timeline.interval(99)))
        assertEquals(150L, timeline.nextChange(timeline.interval(100)))
        assertEquals(201L, timeline.nextChange(timeline.interval(199)))
        assertNull(timeline.nextChange(timeline.interval(301)))
        val clock = LyricClock()
        clock.sample(100, 0, 2f)
        assertEquals(9L, clock.idleMillis(150, 0))
        assertEquals(0L, clock.idleMillis(150, 24_000_000))
        assertEquals(LyricClock.SAMPLE_MS, clock.idleMillis(10_000, 0))
        clock.sample(200, 0, 0f)
        assertEquals(LyricClock.SAMPLE_MS, clock.idleMillis(null, 0))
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

    @Test fun scrollingKeepsTheLeadThroughBackingVocalsAndFollowsOnlyTheCurrentBreak() {
        val lines = presentedLyrics(listOf(Lyric(0, 3_000, "Lead"),
            Lyric(200, 850, "Echo", label = Label.Background), Lyric(6_000, 8_000, "Next")))
        val timeline = LyricTimeline(lines)
        fun target(ms: Long): Int? {
            val interval = timeline.interval(ms)
            return timeline.scrollTarget(interval, timeline.visible(interval), -1)
        }
        assertEquals(0, target(0))
        assertEquals(0, target(200))
        assertEquals(0, target(851))
        assertEquals(2, target(3_500))
        assertEquals(3, target(6_000))
        assertEquals(0, target(250))
    }
}
