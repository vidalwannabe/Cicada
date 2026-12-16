package org.akanework.gramophone.core.playback

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QueueStartTest {
    @Test fun selectingATrackPreservesShuffleAndRepeat() {
        val plan = requireNotNull(QueueStart.selection(size = 5, index = 3))
        assertEquals(3, plan.index)
        assertNull(plan.shuffle)
        assertFalse(plan.resetRepeat)
    }

    @Test fun invalidatedAdapterPositionsDoNotStartPlayback() {
        assertNull(QueueStart.selection(size = 5, index = -1))
        assertNull(QueueStart.selection(size = 5, index = 5))
        assertNull(QueueStart.selection(size = 0, index = 0))
    }

    @Test fun playAllResetsModesAndStartsAtBeginning() {
        val plan = QueueStart.all(size = 3, shuffle = false)
        assertEquals(0, plan.index)
        assertEquals(false, plan.shuffle)
        assertTrue(plan.resetRepeat)
    }

    @Test fun shuffleKeepsRepeatAndSelectsAnExistingIndex() {
        val random = Random(37)
        val expected = Random(37)
        for (size in 1..30) {
            val plan = QueueStart.all(size, shuffle = true, random = random)
            assertEquals(true, plan.shuffle)
            assertFalse(plan.resetRepeat)
            assertEquals(expected.nextInt(size), plan.index)
        }
    }

    @Test fun emptyQueuesNeverSeekOrStart() {
        assertNull(QueueStart.all(size = 0, shuffle = true).index)
        assertNull(QueueStart.all(size = 0, shuffle = false).index)
    }
}
