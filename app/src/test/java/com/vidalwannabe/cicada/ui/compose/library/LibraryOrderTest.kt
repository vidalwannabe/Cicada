package com.vidalwannabe.cicada.ui.compose.library

import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryOrderTest {
    @Test fun restoresEveryShortcutInSavedOrder() {
        val order = libraryOrder(null)
        assertEquals(19, order.size)
        assertEquals(Page.FAVORITE_ALBUMS, order[order.indexOf(Page.FAVORITE_ARTISTS) + 1])
        val moved = order.reversed()
        assertEquals(moved, libraryOrder(moved.joinToString(",") { it.name }))
    }

    @Test fun ignoresUnknownAndDuplicateLinksAndAppendsMissingOnes() {
        val order = libraryOrder("DECADES,OLD,DECADES,ALBUMS")
        assertEquals(listOf(Page.DECADES, Page.ALBUMS), order.take(2))
        assertEquals(libraryOrder(null), order.sortedBy { libraryOrder(null).indexOf(it) })
    }
}
