package com.vidalwannabe.cicada.core.recommendation

import android.content.Context
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.core.catalog.BrainzEntry
import com.vidalwannabe.cicada.core.catalog.BrainzRadio
import com.vidalwannabe.cicada.core.playback.Quality
import com.vidalwannabe.cicada.core.playback.quality
import com.vidalwannabe.cicada.logic.utils.PlayCounts
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

internal data class ReplayAlbum(val id: Long?, val title: String)

internal data class Replay(
    val year: Int,
    val month: Int?,
    val plays: Int,
    val millis: Long,
    val topTracks: List<MediaItem>,
    val topArtists: List<String>,
    val topAlbums: List<ReplayAlbum>,
    val topGenres: List<String>,
    val activeDays: Int
)

/** Project metadata once per library version, not once per listen or per screen. */
private class Catalog(
    val tracks: List<MediaItem>,
    val entries: Map<String, BrainzEntry>,
    val audio: Map<String, Acoustics>,
    val items: Map<String, MediaItem>,
    previous: Catalog?,
    checkActive: () -> Unit
) {
    val songs: Map<String, Song>

    init {
        val byId = HashMap<String, Song>(tracks.size)
        val labels = HashMap<String, String>()
        val reuse = previous?.takeIf { it.tracks === tracks }
        for ((i, item) in tracks.withIndex()) {
            if (i % 512 == 0) checkActive()
            val id = item.mediaId
            val old = reuse?.songs?.get(id)
            byId[id] = if (old != null && reuse.entries[id] == entries[id] && reuse.audio[id] == audio[id]) old
            else project(item, labels)
        }
        songs = byId
    }

    private fun project(item: MediaItem, labels: MutableMap<String, String>): Song {
        val metadata = item.mediaMetadata
        val extra = metadata.extras
        val mb = entries[item.mediaId] ?: noBrainz
        val artistId = extra?.getString("ArtistMbid") ?: mb.artistId
        val recordingId = extra?.getString("RecordingMbid") ?: mb.recordingId
        val brainz = if (mb.artistId == artistId && mb.recordingId == recordingId) mb
            else mb.copy(artistId = artistId, recordingId = recordingId)
        val raw = extra?.getStringArray("Genres")?.asList() ?: listOfNotNull(metadata.genre?.toString())
        val genres = raw.ifEmpty { brainz.genres }.mapNotNull { name ->
            val clean = name.trim().takeIf { it.isNotEmpty() && it != "<unknown>" } ?: return@mapNotNull null
            labels.getOrPut(clean.lowercase()) { clean }
        }.distinct()
        val year = extra?.getInt("OriginalYear")?.takeIf { it > 0 } ?: metadata.releaseYear ?: metadata.recordingYear ?: 0
        val acoustic = audio[item.mediaId]?.takeIf { it.stamp == item.audioStamp() }
        val moods = Mood.classify(genres, brainz.tags, extra?.getString("Mood"), extra?.getFloat("Bpm") ?: 0f, acoustic)
        return Song(
            item.mediaId, metadata.artist?.toString().orEmpty(), metadata.albumTitle?.toString().orEmpty(),
            genres, if (year in 1000..9999) year / 10 * 10 else 0, extra?.getLong("AddDate") ?: 0L,
            item.quality() == Quality.LOSSLESS, moods, brainz
        )
    }

    fun replay(period: Period): Replay {
        val artists = HashMap<String, Int>()
        val albums = HashMap<ReplayAlbum, Int>()
        val genres = HashMap<String, Int>()
        fun MutableMap<String, Int>.add(name: String, count: Int) {
            if (name.isNotBlank()) this[name] = (this[name] ?: 0) + count
        }
        for ((id, count) in period.top) {
            val song = songs[id] ?: continue
            val extra = items[id]?.mediaMetadata?.extras
            val credits = extra?.getStringArray("Artists")
            if (credits.isNullOrEmpty()) artists.add(song.artist, count)
            else credits.forEach { artists.add(it, count) }
            if (song.album.isNotBlank()) {
                val album = ReplayAlbum(extra?.takeIf { it.containsKey("AlbumId") }?.getLong("AlbumId"), song.album)
                albums[album] = (albums[album] ?: 0) + count
            }
            for (name in song.genres) genres.add(name, count)
        }
        fun Map<String, Int>.top(limit: Int) = entries.sortedWith(
            compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key }
        ).take(limit).map { it.key }
        return Replay(period.year, period.month, period.plays, period.millis,
            period.top.top(100).mapNotNull(items::get), artists.top(10),
            albums.entries.sortedWith(compareByDescending<Map.Entry<ReplayAlbum, Int>> { it.value }
                .thenBy { it.key.title }.thenBy { it.key.id }).take(10).map { it.key },
            genres.top(10), period.activeDays)
    }
}

internal class Recommendations private constructor(
    private val catalog: Catalog,
    private val selector: MusicSelector,
    feed: MusicSelector.Feed,
    val replays: List<Replay>
) {
    private fun List<Song>.media() = mapNotNull { catalog.items[it.id] }
    private fun <T> Map<T, List<Song>>.media() = mapValues { it.value.media() }

    val yours = feed.yours.media()
    val discovery = feed.discovery.media()
    val suggestions = discovery.take(24)
    val mixes = feed.mixes.media()
    val moods = feed.moods.media()
    val decades = feed.decades.media()
    val genres = feed.genres.media()
    val smart = feed.smart.media()

    fun playlist(filter: SmartPlaylist) = selector.playlist(filter).media()

    private fun List<MediaItem>.seeds() = mapNotNull { catalog.songs[it.mediaId] }

    fun related(seeds: List<MediaItem>) = selector.related(seeds.seeds()).media()

    fun station(seed: MediaItem, remote: BrainzRadio? = null, exclude: Set<String> = emptySet()) =
        station(listOf(seed), remote, exclude)

    fun station(seeds: List<MediaItem>, remote: BrainzRadio? = null, exclude: Set<String> = emptySet()) =
        selector.related(seeds.seeds(), remote, exclude, station = true).media()

    fun genre(name: String, remote: BrainzRadio? = null) =
        if (remote == null && name in genres) genres.getValue(name)
        else selector.related(emptyList(), remote, genre = name).media()

    companion object {
        val Empty = MusicSelector(emptyList(), emptyMap(), emptySet(), emptySet(), 0L, 0).let {
            Recommendations(Catalog(emptyList(), emptyMap(), emptyMap(), emptyMap(), null) {}, it, it.feed(), emptyList())
        }

        @Volatile var current = Empty
            private set

        suspend fun build(
            context: Context,
            tracks: List<MediaItem>,
            favoriteIds: Set<String>,
            remotePicks: List<MediaItem> = emptyList(),
            entries: Map<String, BrainzEntry> = emptyMap(),
            tracksById: Map<String, MediaItem>? = null,
            counts: Map<String, *>? = null
        ): Recommendations = withContext(Dispatchers.Default) {
            if (tracks.isEmpty()) {
                current = Empty
                return@withContext Empty
            }
            val history = ListeningHistory.get(context)
            val profile = history.snapshot()
            val audio = history.acoustics()
            val previous = current.catalog
            val job = currentCoroutineContext()
            val catalog = if (previous.tracks === tracks && previous.entries === entries && previous.audio === audio) previous
                else Catalog(tracks, entries, audio, tracksById ?: tracks.associateBy { it.mediaId }, previous) { job.ensureActive() }
            val preferences = counts ?: withContext(Dispatchers.IO) { PlayCounts.preferences(context).all }
            val stats = profile.usage.toMutableMap()
            // The legacy counters already include qualified events. Never double-count or invent dates for Replay.
            for ((id, plays) in preferences) {
                if (id.startsWith(UNLOGGED_SKIPS) && plays is Long && plays > 0) {
                    val track = id.removePrefix(UNLOGGED_SKIPS)
                    val usage = stats[track] ?: Usage()
                    stats[track] = usage.copy(skips = (usage.skips + plays).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
                    continue
                }
                if (plays !is Int || plays <= 0) continue
                val usage = stats[id] ?: Usage()
                if (plays > usage.plays) stats[id] = usage.copy(
                    plays = plays, latest = maxOf(usage.latest, PlayCounts.lastPlayedAt(preferences, id))
                )
            }
            val today = LocalDate.now()
            val month = profile.periods.find { it.year == today.year && it.month == today.monthValue }
            val selector = MusicSelector(catalog.songs.values, stats, favoriteIds,
                remotePicks.mapTo(HashSet()) { it.mediaId }, System.currentTimeMillis(),
                today.toEpochDay().toInt(), month?.top.orEmpty())
            val feed = selector.feed { job.ensureActive() }
            val replay = profile.periods.map { catalog.replay(it) }
            job.ensureActive()
            Recommendations(catalog, selector, feed, replay).also { current = it }
        }
    }
}
