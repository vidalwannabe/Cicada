package org.akanework.gramophone.ui.components.lyrics

import org.akanework.gramophone.logic.utils.MediaStoreUtils.Lyric
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LyricsSynchronizerTest {
    @Test fun inclusiveOverlapsAndGaps() {
        val lines = listOf(Lyric(10, 20), Lyric(20, 30), Lyric(40, 50))
        assertEquals(listOf(0), LyricsSynchronizer.activeLines(lines, 10))
        assertEquals(listOf(0, 1), LyricsSynchronizer.activeLines(lines, 20))
        assertEquals(listOf(1), LyricsSynchronizer.activeLines(lines, 21))
        assertEquals(emptyList<Int>(), LyricsSynchronizer.activeLines(lines, 35))
        assertEquals(listOf(2), LyricsSynchronizer.activeLines(lines, 50))
    }

    @Test fun scrollAcrossInstrumentalBreaksWithoutHighlightingTheNextVerse() {
        val lines = listOf(Lyric(10, 20, "First"), Lyric(21, 35), Lyric(40, 50, "Last"))
        fun target(time: Long) = LyricsSynchronizer.scrollTarget(
            lines, LyricsSynchronizer.activeLines(lines, time), time, -1)
        assertEquals(0, target(0))
        assertEquals(0, target(20))
        assertEquals(2, target(24))
        assertEquals(2, target(39))
        assertEquals(2, target(90))
        assertEquals(emptyList<Int>(), LyricsSynchronizer.activeLines(lines, 39))
    }

    @Test fun tappedDuetDoesNotHideEarlierLinesAfterSeekingBack() {
        val lines = listOf(Lyric(0, 50, "First"), Lyric(25, 80, "Second"))
        assertEquals(1, LyricsSynchronizer.scrollTarget(lines, listOf(0, 1), 30, 1))
        assertEquals(0, LyricsSynchronizer.scrollTarget(lines, listOf(0), 10, 1))
        assertNull(LyricsSynchronizer.scrollTarget(emptyList(), emptyList(), 10, -1))
    }

    @Test fun duplicateLinesKeepTheirOwnIndices() {
        val line = Lyric(100, 200, "Chorus")
        assertEquals(listOf(0, 1), LyricsSynchronizer.activeLines(listOf(line, line), 150))
    }

    @Test fun tappingDuringDuetDoesNotRewindFocus() {
        assertEquals(4, LyricsSynchronizer.focus(listOf(3, 4, 5), 4))
        assertNull(LyricsSynchronizer.focus(listOf(3, 4), 5))
        assertEquals(2, LyricsSynchronizer.focus(listOf(2), 4))
        assertNull(LyricsSynchronizer.focus(emptyList(), -1))
    }
}
