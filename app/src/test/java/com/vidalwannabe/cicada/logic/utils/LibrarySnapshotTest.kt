package com.vidalwannabe.cicada.logic.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class LibrarySnapshotTest {
    private fun key(vararg paths: String, recursive: Boolean = true, duration: Int = 30, images: Boolean = true) =
        snapshotKey(listOf(paths.toSet(), emptySet(), emptySet(), emptySet()), recursive, duration, images)

    @Test fun setOrderDoesNotInvalidateSnapshot() {
        assertEquals(key("A", "B"), key("B", "A"))
    }

    @Test fun pathsAndTagSeparatorsHaveUnambiguousBoundaries() {
        assertNotEquals(key("A", "B"), key("A, B"))
        assertNotEquals(key(""), key())
        assertNotEquals(key("x"), snapshotKey(listOf(emptySet(), setOf("x"), emptySet(), emptySet()), true, 30, true))
    }

    @Test fun changedLibraryOptionsRequireNewScan() {
        assertNotEquals(key(), key(recursive = false))
        assertNotEquals(key(), key(duration = 0))
        assertNotEquals(key(), key(images = false))
    }

    @Test fun negativeCoverResultsRequireAnUnchangedReadableFolder() {
        val empty = FolderCover(15L, null)
        assertEquals(true, empty.validAt(15L))
        assertEquals(false, empty.validAt(16L))
        assertEquals(false, FolderCover(0L, "cover.jpg").validAt(0L))
    }

    @Test fun folderArtKeepsItsOriginalPriority() {
        fun pick(vararg names: String) = bestCover(names.map { java.io.File(it) }.toTypedArray())?.name
        assertEquals("albumart.png", pick("cover.jpg", "albumart.png", "track.mp3"))
        assertEquals("cover.webp", pick("cover.webp", "other.jpg"))
        assertEquals(null, pick("other.webp", "other.jpeg", "a.mp3"))
    }
}
