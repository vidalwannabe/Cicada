package com.vidalwannabe.cicada.core.recommendation

import com.vidalwannabe.cicada.core.catalog.BrainzRadio
import java.util.PriorityQueue
import kotlin.math.ln

private const val DAY = 86_400_000L
private const val STATION = 100
private const val MIX = 30

/** Keep only the best candidates for each shelf, even in very large libraries. */
private class Selection(private val limit: Int = STATION) {
    private class Candidate(val song: Song, val score: Double) : Comparable<Candidate> {
        override fun compareTo(other: Candidate): Int =
            if (score == other.score) other.song.id.compareTo(song.id) else score.compareTo(other.score)
    }

    private val best = PriorityQueue<Candidate>()

    fun add(song: Song, score: Double) {
        if (best.size >= limit) {
            val last = best.peek() ?: return
            if (score < last.score || (score == last.score && song.id >= last.song.id)) return
            best.poll()
        }
        best.offer(Candidate(song, score))
    }

    fun ordered() = best.sortedDescending().map { it.song }
}

/** Respect ranking while spacing artists apart, including at refill boundaries. */
private fun List<Song>.spaced(limit: Int = STATION, previous: String? = null): List<Song> {
    if (size < 2 || all { it.artist == first().artist }) return take(limit)
    val pending = toMutableList()
    return buildList {
        var artist = previous
        while (pending.isNotEmpty() && size < limit) {
            val next = pending.indexOfFirst { it.artist != artist }
            if (next < 0) {
                // The tail is all one artist. Fill available gaps before repeating.
                var gap = size - 1
                for (song in pending) {
                    if (size == limit) break
                    while (gap >= 0 && (get(gap).artist == artist ||
                            (if (gap > 0) get(gap - 1).artist else previous) == artist)) gap--
                    if (gap < 0) add(song) else add(gap--, song)
                }
                break
            }
            val song = pending.removeAt(next)
            add(song)
            artist = song.artist
        }
    }
}

private val stationPattern = arrayOf(
    Mix.ROTATION, Mix.FAVORITES, Mix.DISCOVERY, Mix.ROTATION, Mix.THROWBACK,
    Mix.DEEP_CUTS, Mix.FAVORITES, Mix.ROTATION, Mix.DISCOVERY, Mix.NEW_MUSIC,
    Mix.ROTATION, Mix.DEEP_CUTS, Mix.THROWBACK, Mix.FAVORITES, Mix.DISCOVERY,
    Mix.ROTATION, Mix.DEEP_CUTS, Mix.FAVORITES, Mix.ROTATION, Mix.THROWBACK
)

private fun personalStation(mixes: Map<Mix, List<Song>>, fallback: List<Song>): List<Song> {
    val sources = mixes.mapValues { it.value.iterator() }
    val songs = LinkedHashMap<String, Song>()
    do {
        val before = songs.size
        for (kind in stationPattern) {
            val source = sources[kind] ?: continue
            while (source.hasNext()) {
                val track = source.next()
                if (songs.putIfAbsent(track.id, track) == null) break
            }
        }
    } while (songs.size > before && songs.size < STATION)
    for (track in fallback) songs.putIfAbsent(track.id, track)
    return songs.values.toList().spaced()
}

internal class MusicSelector(
    private val songs: Collection<Song>,
    private val stats: Map<String, Usage>,
    private val favorites: Set<String>,
    private val picks: Set<String>,
    private val now: Long,
    private val seed: Int,
    private val recentPlays: Map<String, Int> = emptyMap()
) {
    private val unheard = Usage()
    private val familiar = HashSet<String>()
    private val favoredGenres = HashSet<String>()

    init {
        for (song in songs) {
            if (song.id in favorites || (stats[song.id]?.plays ?: 0) >= 3) {
                if (song.artist.isNotEmpty()) familiar.add(song.artist)
                favoredGenres.addAll(song.genres)
            }
        }
    }

    /** Stable for the day, independent of scan order. */
    private fun jitter(song: Song): Double {
        var x = song.id.hashCode() xor seed
        x = (x xor (x ushr 16)) * -2048144789
        x = (x xor (x ushr 13)) * -1028477387
        return ((x xor (x ushr 16)) ushr 1) / 2147483648.0
    }

    private fun preference(song: Song, usage: Usage): Double {
        var score = jitter(song) * 4.0
        if (song.id in favorites) score += 2.0
        if (song.id in picks) score += 3.0
        if (song.artist in familiar) score += 1.5
        if (song.genres.any { it in favoredGenres }) score += .75
        if (usage.latest > now - DAY) score -= 5.0
        if (usage.skips > 0) score -= 6.0 * usage.skips / (usage.plays + usage.skips + 1)
        return score
    }

    private fun Selection.consider(rule: SmartRule?, song: Song, usage: Usage, score: Double) {
        when (rule) {
            null -> add(song, score)
            SmartRule.NEVER_PLAYED -> if (usage.plays == 0) add(song, score)
            SmartRule.MOST_PLAYED -> if (usage.plays > 0) add(song, usage.plays.toDouble())
            SmartRule.RECENTLY_ADDED -> if (song.added > 0) add(song, song.added.toDouble())
            SmartRule.REDISCOVER -> if (usage.latest in 1..(now - 30 * DAY)) add(song, -usage.latest.toDouble())
            SmartRule.FAVORITES -> if (song.id in favorites) add(song, jitter(song))
            SmartRule.LOSSLESS -> if (song.lossless) add(song, score)
        }
    }

    fun playlist(filter: SmartPlaylist): List<Song> {
        val result = Selection(filter.limit.coerceIn(1, 500))
        for (song in songs) {
            if (filter.genre != null && song.genres.none { it.equals(filter.genre, true) }) continue
            if (filter.mood != null && !song.has(filter.mood)) continue
            if (filter.decade != null && song.decade != filter.decade) continue
            val usage = stats[song.id] ?: unheard
            result.consider(filter.rule, song, usage, preference(song, usage))
        }
        return result.ordered()
    }

    internal data class Feed(
        val yours: List<Song>,
        val discovery: List<Song>,
        val mixes: Map<Mix, List<Song>>,
        val moods: Map<Mood, List<Song>>,
        val genres: Map<String, List<Song>>,
        val decades: Map<Int, List<Song>>,
        val smart: Map<SmartRule, List<Song>>
    )

    fun feed(checkActive: () -> Unit = {}): Feed {
        val smart = Array(SmartRule.entries.size) { Selection() }
        val mixes = Mix.entries.associateWith { Selection() }
        val moods = Mood.entries.associateWith { Selection() }
        val genres = HashMap<String, Selection>()
        val decades = HashMap<Int, Selection>()
        val fallback = Selection()
        var n = 0
        for (song in songs) {
            if (++n % 512 == 0) checkActive()
            val usage = stats[song.id] ?: unheard
            val score = preference(song, usage)
            val plays = usage.plays
            val favorite = song.id in favorites
            val recent = usage.latest > now - 7 * DAY
            fallback.add(song, score)
            for (name in song.genres) genres.getOrPut(name) { Selection() }.add(song, score)
            if (song.decade > 0) decades.getOrPut(song.decade) { Selection() }.add(song, score)
            var flags = song.moods
            while (flags != 0) {
                moods.getValue(Mood.entries[flags.countTrailingZeroBits()]).add(song, score)
                flags = flags and (flags - 1)
            }
            for (r in smart.indices) smart[r].consider(SmartRule.entries[r], song, usage, score)
            if (plays > 0) {
                val rotation = (recentPlays[song.id] ?: 0) * 2.0 + ln(1.0 + plays) + if (recent) 1.0 else 0.0
                mixes.getValue(Mix.ROTATION).add(song, rotation)
            }
            if (!recent && (plays <= 1 || song.id in picks)) {
                mixes.getValue(Mix.DISCOVERY).add(song, score - plays.coerceAtMost(3))
            }
            if (!recent && plays <= 1 && !favorite && song.artist in familiar) {
                mixes.getValue(Mix.DEEP_CUTS).add(song, score - plays)
            }
            if ((favorite || plays >= 2) && usage.latest in 1..(now - 30 * DAY)) {
                mixes.getValue(Mix.THROWBACK).add(song, score)
            }
            if (usage.morning > 0) mixes.getValue(Mix.MORNING).add(song, usage.morning * 2.0 + score)
            if (usage.night > 0 || song.has(Mood.LATE_NIGHT)) {
                mixes.getValue(Mix.LATE_NIGHT).add(song, usage.night * 2.0 + score)
            }
        }
        val playlists = SmartRule.entries.associateWith { smart[it.ordinal].ordered() }.filterValues { it.isNotEmpty() }
        val moodsResult = moods.mapValues { it.value.ordered().spaced() }.filterValues { it.isNotEmpty() }
        val all = fallback.ordered()
        val discovery = mixes.getValue(Mix.DISCOVERY).ordered().ifEmpty { all }.spaced()
        val mixResult = mixes.mapValues { (kind, result) ->
            when (kind) {
                Mix.FAVORITES -> playlists[SmartRule.FAVORITES].orEmpty().spaced(MIX)
                Mix.NEW_MUSIC -> playlists[SmartRule.RECENTLY_ADDED].orEmpty().spaced(MIX)
                Mix.CHILL -> moodsResult[Mood.CHILL].orEmpty().take(MIX)
                Mix.ENERGY -> moodsResult[Mood.ENERGY].orEmpty().take(MIX)
                Mix.DISCOVERY -> discovery.take(MIX)
                else -> result.ordered().spaced(MIX)
            }
        }.filterValues { it.isNotEmpty() }
        return Feed(
            personalStation(mixResult, all), discovery, mixResult, moodsResult,
            genres.toSortedMap(String.CASE_INSENSITIVE_ORDER).mapValues { it.value.ordered().spaced() },
            decades.toSortedMap(reverseOrder()).mapValues { it.value.ordered().spaced() }, playlists
        )
    }

    fun related(
        seeds: Collection<Song>, remote: BrainzRadio? = null, exclude: Set<String> = emptySet(),
        station: Boolean = false, genre: String? = null
    ): List<Song> {
        val seedIds = seeds.mapTo(HashSet()) { it.id }
        val artists = seeds.mapNotNullTo(HashSet()) { it.artist.ifEmpty { null } }
        val artistIds = seeds.mapNotNullTo(HashSet()) { it.brainz.artistId }
        val tags = seeds.flatMapTo(HashSet()) { it.brainz.tags }
        val genres = seeds.flatMapTo(HashSet()) { it.genres }
        val neighbors = seeds.flatMapTo(HashSet()) { it.brainz.relatedArtists }
        val recordings = seeds.flatMapTo(HashSet()) { it.brainz.relatedRecordings }
        remote?.let { neighbors.addAll(it.artistIds); recordings.addAll(it.recordingIds) }
        val candidates = Selection()
        val first = seeds.firstOrNull { it.id !in exclude }?.takeIf { station }
        for (song in songs) {
            if (song.id in exclude || song.id == first?.id) continue
            if (!station && song.id in seedIds) continue
            val relatedArtist = song.artist in artists || song.brainz.artistId in artistIds
            val similarity = when {
                song.brainz.recordingId in recordings -> 12.0
                genre != null -> if (song.genres.any { it.equals(genre, true) }) 10.0 else continue
                song.brainz.artistId in neighbors -> 10.0
                relatedArtist -> 8.0
                song.brainz.tags.any { it in tags } -> 5.0
                song.genres.any { it in genres } -> 4.0
                else -> continue
            }
            candidates.add(song, similarity + preference(song, stats[song.id] ?: unheard))
        }
        val result = candidates.ordered().spaced(if (first == null) STATION else STATION - 1, first?.artist)
        return if (first != null) listOf(first) + result else result
    }
}
