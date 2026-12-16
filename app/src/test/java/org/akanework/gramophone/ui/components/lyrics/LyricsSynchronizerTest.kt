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
