package com.vidalwannabe.cicada.core.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class AutoQueueTest {
    @Test fun skipsRecentAndDuplicateCandidates() {
        assertEquals(listOf("c", "d"), continuation(listOf("a","c","c","d","e"), listOf("a","b"), 2) { it })
    }

    @Test fun recyclesLeastRecentlyHeardWithoutRepeatingCurrentTrack() {
        assertEquals(listOf("b","a"), continuation(listOf("a","b","c"), listOf("a","b","a","c"), 10) { it })
        assertEquals(emptyList<String>(), continuation(listOf("c"), listOf("c"), 10) { it })
    }
}
