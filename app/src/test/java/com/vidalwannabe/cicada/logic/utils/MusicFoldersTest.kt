package com.vidalwannabe.cicada.logic.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicFoldersTest {
    private val roots = setOf("/storage/emulated/0/Music", "/storage/SD/Albums")

    @Test fun emptySelectionIncludesAllFolders() {
        assertTrue(MusicFolders.includes("/storage/SD/Other", emptySet(), false))
    }

    @Test fun recursiveSelectionRespectsDirectoryBoundaries() {
        assertTrue(MusicFolders.includes("/storage/SD/Albums/Artist/Disc", roots, true))
        assertTrue(MusicFolders.includes("/storage/emulated/0/Music", roots, true))
        assertFalse(MusicFolders.includes("/storage/emulated/0/Music2", roots, true))
        assertFalse(MusicFolders.includes("/storage/SD", roots, true))
    }

    @Test fun directSelectionAllowsExplicitSubfoldersOnly() {
        val sub = "/storage/SD/Albums/Artist"
        assertFalse(MusicFolders.includes(sub, roots, false))
        assertTrue(MusicFolders.includes(sub, roots + sub, false))
        assertTrue(MusicFolders.includes("/storage/SD/Albums", roots, false))
    }
}
