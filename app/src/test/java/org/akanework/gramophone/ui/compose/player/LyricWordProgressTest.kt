package org.akanework.gramophone.ui.compose.player

import org.junit.Assert.assertEquals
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
}
