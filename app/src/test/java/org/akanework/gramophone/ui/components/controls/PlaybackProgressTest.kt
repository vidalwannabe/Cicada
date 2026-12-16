package org.akanework.gramophone.ui.components.controls

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackProgressTest {
    @Test fun unknownDurationDoesNotResetTheSlider() {
        listOf(null, 0L, -1L).forEach { assertNull(PlaybackProgress.at(50, it)) }
    }

    @Test fun clampAroundTrackChanges() {
        assertEquals(0L, PlaybackProgress.at(-50, 1200)!!.position)
        assertEquals(1200L, PlaybackProgress.at(1300, 1200)!!.position)
    }

    @Test fun timeLabelsHaveIndependentBoundaries() {
        val first = PlaybackProgress.at(60000, 121500)!!
        val second = PlaybackProgress.at(60900, 121500)!!
        assertEquals("1:00", first.elapsed)
        assertEquals(first.elapsed, second.elapsed)
        assertEquals("-1:01", first.remaining)
        assertEquals("-1:00", second.remaining)
    }
}
