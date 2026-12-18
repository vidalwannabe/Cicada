package com.vidalwannabe.cicada.core.recommendation

import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.*
import org.junit.Test

class ListeningProfileTest {
    @Test fun playThresholdIsHalfTheSongOrThirtySeconds() {
        assertEquals(1L, Listen.threshold(1))
        assertEquals(8_000L, Listen.threshold(16_000))
        assertEquals(30_000L, Listen.threshold(300_000))
        assertEquals(30_000L, Listen.threshold(-1))
    }

    @Test fun pauseResumeAndFinalCheckpointCountOnePlay() {
        val history = ListeningProfile()
        val first = Listen(1, "a", 100, 10_000, false, false)
        val qualified = first.copy(millis = 30_000, qualified = true)
        val done = qualified.copy(millis = 123_400)
        history.checkpoint(first, null, 20251105, 7)
        assertTrue(history.snapshot().periods.isEmpty())
        history.checkpoint(qualified, first, 20251105, 7)
        val before = history.snapshot()
        history.checkpoint(done, qualified, 20251105, 7)
        assertEquals(30_000L, before.periods.first().millis)
        val summary = history.snapshot()
        assertEquals(Usage(plays = 1, morning = 1, latest = 100), summary.usage["a"])
        assertEquals(listOf(null, 11), summary.periods.map { it.month })
        assertTrue(summary.periods.all {
            it.year == 2025 && it.millis == 123_400L && it.plays == 1 && it.top == mapOf("a" to 1)
        })
    }

    @Test fun skipsAndLocalDatesSurviveIncrementalUpdates() {
        val history = ListeningProfile()
        val time = Instant.parse("2026-01-01T01:00:00Z").toEpochMilli()
        val listen = Listen(1, "a", time, 40_000, true, false)
        assertEquals(20251231 to 22, listen.localStart(ZoneId.of("America/Sao_Paulo")))
        history.checkpoint(listen, null, 20251231, 22)
        history.checkpoint(listen.copy(session = 2, track = "b"), null, 20260101, 0)
        history.checkpoint(listen.copy(session = 3, track = "b", qualified = false,
            skipped = true, millis = 3000), null, 20260101, 1)
        val result = history.snapshot()
        assertEquals(listOf(2026, 2026, 2025, 2025), result.periods.map { it.year })
        assertEquals(1, result.periods.first().plays)
        assertEquals(43_000L, result.periods.first().millis)
        assertEquals(1, result.periods.first().activeDays)
        assertEquals(1, result.usage.getValue("b").skips)
        assertEquals(1, result.usage.getValue("b").night)
    }

    @Test fun coldStartAndIncrementalReplayHaveTheSameTotals() {
        val live = ListeningProfile()
        val restored = ListeningProfile()
        live.checkpoint(Listen(1, "a", 10, 60_000, true, false), null, 20260101, 5)
        live.checkpoint(Listen(2, "a", 20, 30_000, true, false), null, 20260101, 22)
        live.checkpoint(Listen(3, "a", 30, 40_000, true, false), null, 20260102, 12)
        restored.add("a", 20260101, 20, 2, 0, 90_000, 1, 1)
        restored.add("a", 20260102, 30, 1, 0, 40_000, 0, 0)
        assertEquals(restored.snapshot(), live.snapshot())
        assertEquals(2, live.snapshot().periods.first().activeDays)
    }
}
