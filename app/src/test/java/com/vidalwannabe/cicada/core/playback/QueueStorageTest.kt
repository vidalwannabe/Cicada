package com.vidalwannabe.cicada.core.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class QueueStorageTest {
    @Test fun readsLegacyQueuesWithRepeats() {
        assertEquals(listOf("b","a","b"), QueueStorage.parse(setOf("a","b"), "98,97,98"))
    }

    @Test fun roundTripsEmptyAndLargeQueuesAndCollisions() {
        for (items in listOf(emptyList(), listOf("FB", "Ea", "FB"), List(50_000) { "song-$it" })) {
            val (values, order) = QueueStorage.dump(items)
            assertEquals(items, QueueStorage.parse(values.reversed().toSet(), order))
        }
    }
}
