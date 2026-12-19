package com.vidalwannabe.cicada.designsystem

import androidx.compose.ui.unit.dp
import com.vidalwannabe.cicada.designsystem.components.inputs.segmentColumns
import com.vidalwannabe.cicada.designsystem.components.sheets.SheetVariant
import com.vidalwannabe.cicada.designsystem.layouts.PortraitShelf
import com.vidalwannabe.cicada.designsystem.motion.PlayerMotion
import org.junit.Assert.*
import org.junit.Test

class DesignSystemTest {
    @Test fun pickerFitsLabelsWithoutHorizontalScroll() {
        assertEquals(4, segmentColumns(4, 80.dp, 320.dp))
        assertEquals(2, segmentColumns(4, 81.dp, 320.dp))
        assertEquals(1, segmentColumns(4, 161.dp, 320.dp))
    }

    @Test fun compactPanelIsFasterAndRequiresMoreTravel() {
        val compact = SheetVariant.Compact
        val expanded = SheetVariant.Expanded
        assertTrue(compact.enterMs < expanded.enterMs)
        assertTrue(compact.exitMs < expanded.exitMs)
        assertTrue(compact.threshold > expanded.threshold)
    }

    @Test fun sheetReleaseHonorsTravelAndFlingDirection() {
        SheetVariant.entries.forEach { sheet ->
            assertFalse(sheet.shouldDismiss(0f, 1500f, 950f))
            assertTrue(sheet.shouldDismiss(.1f, 1500f, 950f))
            assertFalse(sheet.shouldDismiss(.6f, -1500f, 950f))
            assertTrue(sheet.shouldDismiss(sheet.threshold, 0f, 950f))
            assertFalse(sheet.shouldDismiss(sheet.threshold - .01f, 0f, 950f))
        }
    }

    @Test fun playerSurfaceBecomesOpaqueBeforeExpansion() {
        assertEquals(0f, PlayerMotion.panelExpansion(PlayerMotion.OPAQUE_AT), 0f)
        assertEquals(1f, PlayerMotion.panelAlpha(PlayerMotion.OPAQUE_AT), 0f)
        assertEquals(1f, PlayerMotion.artworkTravel(1f), .0001f)
        assertEquals(0f, PlayerMotion.miniAlpha(1f), 0f)
    }

    @Test fun mixCardsRemainWiderThanTopPicks() {
        assertTrue(PortraitShelf.Mixes.fraction > PortraitShelf.TopPicks.fraction)
    }
}
