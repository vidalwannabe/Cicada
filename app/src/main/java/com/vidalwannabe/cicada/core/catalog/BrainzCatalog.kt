package com.vidalwannabe.cicada.core.catalog

import android.content.Context
import android.os.SystemClock
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.logic.appPreferences
import java.io.IOException
import java.lang.ref.WeakReference
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

/** Library-scoped enrichment. Playback never waits on this job, and radio is queried only on demand. */
internal class BrainzCatalog private constructor(context: Context) {
    private val prefs = context.appPreferences()
    val enabled get() = prefs.getBoolean(BRAINZ_METADATA, false)
    private val cache by lazy { BrainzCache(context) }
    private val radios by lazy { ConcurrentHashMap(cache.radios()) }
    private val refresh = Mutex()
    private val station = Mutex()
    private val state = MutableStateFlow<Map<String, BrainzEntry>>(emptyMap())
    val entries = state.asStateFlow()
    private var lastTracks = WeakReference<List<MediaItem>>(null)
    private var lastOnline = false
    private var lastUpdate = 0L

    private fun BrainzEntry.withRadio(): BrainzEntry {
        val id = artistId ?: return this
        val radio = radios[id]?.value ?: return this
        return copy(relatedArtists = radio.artistIds - id, relatedRecordings = radio.recordingIds)
    }

    suspend fun update(tracks: List<MediaItem>, enabled: Boolean) = withContext(Dispatchers.IO) {
        refresh.withLock {
            val now = System.currentTimeMillis()
            val online = enabled && this@BrainzCatalog.enabled
            if (tracks === lastTracks.get() && online == lastOnline && now - lastUpdate in 0 until 900_000) return@withLock
            val cached = if (online && tracks.isNotEmpty()) cache.tracks(tracks) else emptyMap()
            val pending = mutableListOf<Pending>()
            val snapshot = mutableMapOf<String, BrainzEntry>()
            tracks.forEach { track ->
                val extras = track.mediaMetadata.extras
                val recording = extras?.getString("RecordingMbid")
                val artist = extras?.getString("ArtistMbid")
                if (!online && artist == null && recording == null) return@forEach
                val row = cached[track.mediaId]
                val seed = row?.value ?: BrainzEntry(recording, artist)
                if (seed != EMPTY) snapshot[track.mediaId] = if (online) seed.withRadio() else seed
                if (online && row?.fresh(now, if (seed.recordingId == null) 7 * DAY else 30 * DAY) != true) {
                    pending.add(Pending(track, seed))
                }
            }
            currentCoroutineContext().ensureActive()
            state.value = snapshot
            if (pending.isNotEmpty()) {
                try {
                    enrich(pending)
                } catch (_: IOException) {
                    // Keep stale rows and retry on a future library refresh.
                } catch (_: JSONException) {
                    // An invalid provider response must not clear existing recommendations.
                } catch (_: SecurityException) {
                    // Network access is optional.
                }
            }
            lastOnline = online
            lastTracks = WeakReference(tracks)
            lastUpdate = now
        }
    }

    private data class Pending(val item: MediaItem, val seed: BrainzEntry) {
        val key get() = item.mediaMetadata.run {
            CatalogKey(extras?.getStringArray("Artists")?.firstOrNull() ?: artist.tag().orEmpty(),
                albumTitle.tag(), title.tag())
        }
        val duration get() = item.mediaMetadata.extras?.getLong("Duration") ?: 0L
        val releaseId get() = item.mediaMetadata.extras?.getString("AlbumMbid")
    }

    private suspend fun music(path: String?): JSONObject? {
        if (path == null) return null
        return try {
            JSONObject(BrainzClient.Music.get(path) { enabled })
        } catch (_: BrainzClient.Missing) {
            null
        }
    }

    /** One release lookup can identify an entire album. Require an exact credit, title
     * and compatible duration per recording, even when a local release MBID was present. */
    private suspend fun release(key: CatalogKey, group: List<Pending>): List<JSONObject> {
        val releaseId = group.first().releaseId ?: run {
            if (group.size < 4 || key.album == null) return emptyList()
            val search = music(key.searchPath()) ?: return emptyList()
            key.identifyRelease(search) ?: return emptyList()
        }
        val album = music("release/$releaseId?inc=recordings+artist-credits&fmt=json") ?: return emptyList()
        return album.entries("media").flatMap { it.entries("tracks") }
            .mapNotNull { it.optJSONObject("recording") }.toList()
    }

    private suspend fun enrich(pending: List<Pending>) {
        // Publishing a snapshot rebuilds the recommendation model. Persist every small
        // batch, but publish the first results immediately and coalesce the rest.
        val changed = mutableMapOf<String, BrainzEntry>()
        var nextPublication = 0L
        fun publish() {
            if (changed.isEmpty()) return
            state.update { previous ->
                previous.toMutableMap().apply {
                    changed.forEach { (id, entry) -> put(id, entry.withRadio()) }
                }
            }
            changed.clear()
            nextPublication = SystemClock.elapsedRealtime() + 15_000
        }
        try {
            batches(pending) { batch ->
                val results = resolve(batch)
                currentCoroutineContext().ensureActive()
                if (enabled) {
                    cache.save(results)
                    results.forEach { (item, entry) -> if (entry != EMPTY) changed[item.mediaId] = entry }
                    if (SystemClock.elapsedRealtime() >= nextPublication) publish()
                }
            }
        } finally {
            if (currentCoroutineContext().isActive && enabled) publish()
        }
    }

    private suspend fun batches(pending: List<Pending>, fill: suspend (List<Pending>) -> Unit) {
        val (known, unknown) = pending.partition { it.seed.recordingId != null }
        known.chunked(BATCH).forEach { fill(it) }
        val batch = ArrayList<Pending>(BATCH)
        val groups = unknown.groupBy {
            val artist = it.item.mediaMetadata.albumArtist.tag() ?: it.key.artist
            it.releaseId to CatalogKey(artist, it.key.album)
        }
        for ((album, tracks) in groups) {
            val songs = release(album.second, tracks)
            for (track in tracks) {
                currentCoroutineContext().ensureActive()
                if (!enabled) return
                val key = track.key
                val row = key.identify(songs.asSequence(), track.seed.artistId, track.duration, inAlbum = true)
                    ?: key.song?.let { music(key.searchPath()) }?.let {
                        key.identify(it.entries("recordings"), track.seed.artistId, track.duration)
                    }
                batch.add(if (row == null) track else track.copy(seed = row.musicBrainzEntry(track.seed)))
                // Commit progress frequently during slower, untagged searches.
                if (batch.size >= if (songs.isEmpty()) 8 else BATCH) {
                    fill(batch)
                    batch.clear()
                }
            }
        }
        if (batch.isNotEmpty()) fill(batch)
    }

    private suspend fun resolve(batch: List<Pending>): Map<MediaItem, BrainzEntry> {
        val ids = batch.mapNotNull { it.seed.recordingId }.distinct()
        val metadata = if (ids.isEmpty()) null else JSONObject(BrainzClient.Listen.get(
            "metadata/recording/?recording_mbids=" + ids.joinToString(",") + "&inc=tag+artist"
        ) { enabled })
        val updates = linkedMapOf<MediaItem, BrainzEntry>()
        for ((item, seed) in batch) {
            val id = seed.recordingId
            val row = id?.let { metadata?.optJSONObject(it) }
            val result = when {
                row != null -> row.listenBrainzEntry(seed)
                id != null -> music("recording/$id?inc=genres+tags+artist-credits&fmt=json")?.musicBrainzEntry(seed)
                else -> null
            }
            updates[item] = result ?: seed
        }
        return updates
    }

    suspend fun radio(artistId: String? = null, tags: List<String> = emptyList()): BrainzRadio = withContext(Dispatchers.IO) {
        val path = radioPath(artistId, tags) ?: return@withContext BrainzRadio()
        val artist = artistId.mbid()
        val key = artist ?: path
        station.withLock {
            if (!enabled) return@withLock BrainzRadio()
            val cached = radios[key]
            val now = System.currentTimeMillis()
            if (cached?.fresh(now, DAY) == true) return@withLock cached.value
            val result = try {
                radioResult(BrainzClient.Listen.get(path) { enabled })
            } catch (_: IOException) {
                null
            } catch (_: JSONException) {
                null
            } catch (_: SecurityException) {
                null
            }
            currentCoroutineContext().ensureActive()
            if (!enabled) return@withLock BrainzRadio()
            if (result == null) return@withLock cached?.value ?: BrainzRadio()
            radios[key] = CachedBrainz(result, now)
            cache.save(key, result)
            if (artist != null) state.update { map ->
                map.mapValues { (_, entry) -> if (entry.artistId == artist) entry.withRadio() else entry }
            }
            result
        }
    }

    companion object {
        private val EMPTY = BrainzEntry()
        private const val BATCH = 40
        @Volatile private var instance: BrainzCatalog? = null
        fun get(context: Context): BrainzCatalog = instance ?: synchronized(this) {
            instance ?: BrainzCatalog(context.applicationContext).also { instance = it }
        }
    }
}
