package com.vidalwannabe.cicada.core.recommendation

import com.vidalwannabe.cicada.core.catalog.BrainzEntry
import com.vidalwannabe.cicada.core.catalog.BrainzRadio
import org.json.JSONArray
import org.junit.Assert.*
import org.junit.Test

class MusicSelectorTest {
    private val day = 86_400_000L
    private val now = 1000 * day
    private val old = Song("a", "A", genres = listOf("Jazz"), decade = 1980, added = 1)
    private val new = Song("b", "B", genres = listOf("Pop"), decade = 2020, added = 4, lossless = true)
    private val deep = Song("c", "A", genres = listOf("Jazz"), decade = 1990, added = 2, moods = Mood.CHILL.bit)
    private val other = Song("d", "D", genres = listOf("Ambient"), decade = 1990, added = 3,
        moods = Mood.FOCUS.bit or Mood.CHILL.bit, brainz = BrainzEntry("recording", "artist"))
    private val all = listOf(old, new, deep, other)
    private val stats = mapOf(old.id to Usage(30, latest = now - 100 * day),
        new.id to Usage(10, morning = 3, night = 2, latest = now - day))

    private fun selector(songs: List<Song> = all, seed: Int = 1) =
        MusicSelector(songs, stats, setOf(old.id), setOf(other.id), now, seed, mapOf(new.id to 5))

    @Test fun emptyAndTinyLibrariesRemainPlayableWithoutDuplicates() {
        val empty = selector(emptyList()).feed()
        assertTrue(empty.yours.isEmpty())
        assertTrue(empty.mixes.isEmpty())
        val tiny = selector(listOf(new)).feed()
        assertEquals(listOf(new), tiny.yours)
        assertEquals(listOf(new), tiny.discovery)
        val feed = selector().feed()
        assertEquals(all.size, feed.yours.size)
        assertEquals(all.toSet(), feed.yours.toSet())
    }

    @Test fun mixesUseTheMatchingListeningSignals() {
        val feed = selector().feed()
        assertEquals(new, feed.mixes.getValue(Mix.ROTATION).first())
        assertEquals(listOf(old), feed.mixes.getValue(Mix.FAVORITES))
        assertEquals(listOf(old), feed.mixes.getValue(Mix.THROWBACK))
        assertEquals(listOf(deep), feed.mixes.getValue(Mix.DEEP_CUTS))
        assertEquals(listOf(new), feed.mixes.getValue(Mix.MORNING))
        assertEquals(listOf(new), feed.mixes.getValue(Mix.LATE_NIGHT))
        assertEquals(setOf(deep, other), feed.discovery.toSet())
        assertEquals(setOf(deep, other), feed.moods.getValue(Mood.CHILL).toSet())
        assertEquals(listOf(other), feed.moods.getValue(Mood.FOCUS))
        assertEquals(setOf(old, deep), feed.genres.getValue("Jazz").toSet())
        assertEquals(setOf(deep, other), feed.decades.getValue(1990).toSet())
        assertEquals(listOf(old, new), feed.smart.getValue(SmartRule.MOST_PLAYED))
        assertEquals(listOf(new), feed.smart.getValue(SmartRule.LOSSLESS))
    }

    @Test fun radioUsesLocalMatchesAndNeverReinsertsExcludedQueueItems() {
        val engine = selector()
        assertEquals(listOf(deep), engine.related(listOf(old)))
        assertEquals(listOf(old, deep), engine.related(listOf(old), station = true))
        assertEquals(listOf(other), engine.related(listOf(old),
            BrainzRadio(artistIds = listOf("artist", "unavailable")), setOf(old.id, deep.id), station = true))
        assertEquals(setOf(other, new), engine.related(emptyList(),
            BrainzRadio(recordingIds = listOf("recording")), genre = "pop").toSet())
        assertTrue(engine.related(listOf(old), exclude = all.map { it.id }.toSet(), station = true).isEmpty())
    }

    @Test fun customRulesIntersectAllConstraintsAndRoundTrip() {
        val filter = SmartPlaylist(" My list ", SmartRule.NEVER_PLAYED, "jazz", Mood.CHILL, 1990, 4)
        assertEquals(listOf(deep), selector().playlist(filter))
        assertTrue(selector().playlist(filter.copy(decade = 1970)).isEmpty())
        assertEquals(listOf(new), selector().playlist(SmartPlaylist("New", SmartRule.RECENTLY_ADDED, limit = 1)))
        val saved = JSONArray().put(filter.toJson()).put(SmartPlaylist("Any").toJson()).toString()
        assertEquals(listOf(filter.normalized(), SmartPlaylist("Any")), SmartPlaylist.read(saved))
        assertTrue(SmartPlaylist.read("invalid").isEmpty())
        assertTrue(SmartPlaylist.read("""[{"name":"Unknown","rule":"FUTURE"}]""").isEmpty())
        assertEquals(500, filter.copy(limit = Int.MAX_VALUE).normalized().limit)
    }

    @Test fun largeLibraryIsBoundedAndOrderIsStableWithinADay() {
        val songs = List(12_000) { Song("track$it", "Band ${it % 10}", added = it.toLong()) }
        val first = selector(songs).feed()
        assertEquals(100, first.yours.size)
        assertEquals(100, first.discovery.distinct().size)
        assertTrue(first.discovery.zipWithNext().none { (a, b) -> a.artist == b.artist })
        assertTrue(first.mixes.values.all { it.size in 1..30 && it.distinct().size == it.size })
        assertEquals(first.yours, selector(songs.asReversed()).feed().yours)
        assertNotEquals(first.discovery, selector(songs, 2).feed().discovery)
        val smart = selector(songs).playlist(SmartPlaylist("rule", SmartRule.RECENTLY_ADDED, limit = 400))
        assertEquals(songs.takeLast(400).asReversed(), smart)
    }
}
