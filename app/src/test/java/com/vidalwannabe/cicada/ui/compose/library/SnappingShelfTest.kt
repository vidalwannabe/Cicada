package com.vidalwannabe.cicada.ui.compose.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.vidalwannabe.cicada.designsystem.layouts.ShelfLayout
import com.vidalwannabe.cicada.designsystem.layouts.shelfLayout

class SnappingShelfTest {
    @Test fun phoneRowsLeaveTheSamePreviewRegardlessOfItemCount() {
        // 384 dp at the emulator's density, rounded to actual device pixels.
        val layout = shelfLayout(width = 1080, gap = 28, inset = 56, columns = 2)
        assertEquals(ShelfLayout(card = 432, start = 56, end = 132), layout)
        assertEquals(104, 1080 - layout.start - 2 * (layout.card + 28))
    }

    @Test fun lastPageSnapsToTheLeadingMarginAcrossScreenSizes() {
        for (width in listOf(320, 360, 384, 412, 600, 768, 1024)) {
            val columns = maxOf(2, width / 185)
            val layout = shelfLayout(width, gap = 10, inset = 20, columns = columns)
            assertEquals(20, layout.start)
            assertEquals(width, layout.start + columns * layout.card + (columns - 1) * 10 + layout.end)
            assertTrue(layout.end > 10)
            for (items in columns..columns + 5) {
                val extent = layout.start + items * layout.card + (items - 1) * 10 + layout.end
                assertEquals((items - columns) * (layout.card + 10), extent - width)
            }
        }
    }

    @Test fun featuredBannersAndSongColumnsKeepTheirOwnWidths() {
        assertEquals(ShelfLayout(344, 20, 20), shelfLayout(384, 12, 20, 2, fixed = 344))
        assertEquals(ShelfLayout(336, 0, 48), shelfLayout(384, 0, 0, 2, fixed = 336))
    }
}
