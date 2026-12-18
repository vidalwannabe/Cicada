package com.vidalwannabe.cicada.ui.compose.library

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeFeedTest {
    @Test fun localPicksOnlyUntilRemoteAlbumsAreAvailable() {
        val local = listOf("local")
        assertEquals(local, topPicks(null) { local })
        assertEquals(local, topPicks(emptyList()) { local })
        val remote = listOf("album")
        assertEquals(remote, topPicks(remote) { error("Do not mix local albums into remote picks") })
    }

    @Test fun emptyRankingsKeepTheirLocalTitleAndContent() {
        val local = listOf("local")
        assertEquals(1 to local, homeShelf(1, local, 2, null))
        assertEquals(1 to local, homeShelf(1, local, 2, emptyList()))
        assertEquals(2 to listOf("remote"), homeShelf(1, local, 2, listOf("remote")))
    }

    @Test fun historyKeepsNewestPlayAcrossSourcesAndHandlesOldCache() {
        val local = listOf("A" to 40L, "B" to 20L, "C" to 10L)
        val remote = listOf("B" to 50L, "D" to 30L, "A" to 15L, "old" to 0L)
        assertEquals(listOf("B", "A", "D", "C", "old"), mergedHistory(local, remote) { it })
        assertEquals(listOf("A", "B", "C"), mergedHistory(local, emptyList()) { it })
        assertEquals(listOf("B", "D", "A", "old"), mergedHistory(emptyList(), remote) { it })
    }

    @Test fun historyLimitsDistinctTracksAfterMerging() {
        val plays = (1..30).map { it.toString() to it.toLong() }
        assertEquals((30 downTo 7).map { it.toString() }, mergedHistory(plays, plays) { it })
    }

    @Test fun suggestionsChangeAtTheHourBoundary() {
        assertEquals(suggestionHour(3_600_000), suggestionHour(7_199_999))
        assertEquals(suggestionHour(7_199_999) + 1, suggestionHour(7_200_000))
    }
}
