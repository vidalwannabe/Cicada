package com.vidalwannabe.cicada.core.recommendation

import java.time.Instant
import java.time.ZoneId

/** A playback attempt can be paused many times. Each checkpoint replaces its own row. */
internal data class Listen(
    val session: Long,
    val track: String,
    val started: Long,
    val millis: Long,
    val qualified: Boolean,
    val skipped: Boolean
) {
    companion object {
        fun threshold(duration: Long): Long =
            if (duration > 0) (duration / 2).coerceIn(1L, 30_000L) else 30_000L
    }
}

internal data class Usage(
    val plays: Int = 0,
    val skips: Int = 0,
    val morning: Int = 0,
    val night: Int = 0,
    val latest: Long = 0L
)

internal data class Period(
    val year: Int,
    val month: Int?,
    val plays: Int,
    val millis: Long,
    val top: Map<String, Int>,
    val activeDays: Int
)

internal data class Profile(
    val usage: Map<String, Usage> = emptyMap(),
    val periods: List<Period> = emptyList()
)

/** Confined to the history writer. Rebuild once on cold start, then apply only the new time
 * and counters from each checkpoint. Preserve the original local day when the user travels. */
internal class ListeningProfile {
    private class Totals {
        var millis = 0L
        var plays = 0
        val tracks = HashMap<String, Int>()
        val days = HashSet<Int>()
        var cached: Period? = null

        fun snapshot(key: Int) = cached ?: Period(
            key / 100, (key % 100).takeIf { it != 0 }, plays, millis, tracks.toMap(), days.size
        ).also { cached = it }
    }

    private val periods = HashMap<Int, Totals>()
    private val usage = HashMap<String, Usage>()
    private var cached: Profile? = null

    fun add(track: String, day: Int, latest: Long, plays: Int, skips: Int, millis: Long, morning: Int, night: Int) {
        if (plays == 0 && skips == 0 && millis == 0L) return
        cached = null
        if (plays > 0 || skips > 0) {
            val old = usage[track] ?: Usage()
            usage[track] = Usage(old.plays + plays, old.skips + skips, old.morning + morning,
                old.night + night, maxOf(old.latest, latest))
        }
        if (plays == 0 && millis == 0L) return
        val month = day / 100
        val year = month / 100 * 100
        addPeriod(year, track, day, plays, millis)
        addPeriod(month, track, day, plays, millis)
    }

    private fun addPeriod(key: Int, id: String, day: Int, count: Int, listened: Long) {
        val period = periods.getOrPut(key) { Totals() }
        period.cached = null
        period.millis += listened
        if (count > 0) {
            period.plays += count
            period.tracks[id] = (period.tracks[id] ?: 0) + count
            period.days.add(day)
        }
    }

    fun checkpoint(listen: Listen, previous: Listen?, day: Int, hour: Int) {
        val play = if (listen.qualified && previous?.qualified != true) 1 else 0
        val skip = if (listen.skipped && previous?.skipped != true) 1 else 0
        add(listen.track, day, if (play > 0) listen.started else 0L, play, skip,
            listen.millis - (previous?.millis ?: 0L),
            if (hour in 5..10) play else 0, if (hour >= 22 || hour < 5) play else 0)
    }

    fun snapshot() = cached ?: Profile(
        usage.toMap(),
        periods.mapNotNull { (key, totals) -> totals.takeIf { it.plays > 0 }?.snapshot(key) }
            .sortedWith(compareByDescending<Period> { it.year }.thenByDescending { it.month ?: 13 })
    ).also { cached = it }
}

internal fun Listen.localStart(zone: ZoneId = ZoneId.systemDefault()): Pair<Int, Int> {
    val start = Instant.ofEpochMilli(started).atZone(zone)
    return start.year * 10000 + start.monthValue * 100 + start.dayOfMonth to start.hour
}
