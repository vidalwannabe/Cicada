package com.vidalwannabe.cicada.ui.compose.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LyricWordProgressTest {
    @Test
    fun interpolatesBetweenWordBoundaries() {
        assertEquals(0f, lyricWordProgress(999, 1000, 1400), 0f)
        assertEquals(0f, lyricWordProgress(1000, 1000, 1400), 0f)
        assertEquals(.25f, lyricWordProgress(1100, 1000, 1400), 0f)
        assertEquals(1f, lyricWordProgress(1400, 1000, 1400), 0f)
        assertEquals(1f, lyricWordProgress(1500, 1000, 1400), 0f)
    }

    @Test
    fun zeroLengthWordLightsAtItsTimestamp() {
        assertEquals(0f, lyricWordProgress(999, 1000, 1000), 0f)
        assertEquals(1f, lyricWordProgress(1000, 1000, 1000), 0f)
    }

    @Test
    fun transitionStaggersTheRowsAndSettlesWithoutOvershoot() {
        assertTrue(verseProgress(.12f, 0) > verseProgress(.12f, 1))
        assertEquals(0f, verseProgress(.12f, 4), 0f)
        for (rank in 0..6) {
            var last = 0f
            for (frame in 0..100) {
                val t = frame / 100f
                val progress = verseProgress(t, rank)
                assertTrue(progress in last..1f)
                assertTrue(progress <= verseProgress(t, 0))
                last = progress
            }
            assertEquals(1f, last, 0f)
        }
    }
}
