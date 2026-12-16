package org.akanework.gramophone.ui.adapters

import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryOrderTest {
    private val rows = listOf("B", "*Recent", "C", "*Favorites", "A")

    private fun ordered(type: Sorter.Type, comparator: Comparator<String>?) =
        rows.toMutableList().apply {
            orderForLibrary(type, comparator) { it.startsWith("*") }
        }

    @Test fun nativeModesNeverMovePinnedRowsIndependently() {
        assertEquals(rows, ordered(Sorter.Type.NativeOrder, null))
        assertEquals(rows.reversed(), ordered(Sorter.Type.NativeOrderDescending, null))
    }

    @Test fun descendingOnlyReversesItemsWithinEachGroup() {
        assertEquals(
            listOf("*Recent", "*Favorites", "C", "B", "A"),
            ordered(Sorter.Type.ByTitleDescending, reverseOrder())
        )
    }

    @Test fun ascendingPlacesVirtualItemsFirst() {
        assertEquals(
            listOf("*Favorites", "*Recent", "A", "B", "C"),
            ordered(Sorter.Type.ByTitleAscending, naturalOrder())
        )
    }

    @Test fun tiesRetainSourceOrderWithinEachGroup() {
        assertEquals(
            listOf("*Recent", "*Favorites", "B", "C", "A"),
            ordered(Sorter.Type.None, Comparator { _, _ -> 0 })
        )
    }
}
