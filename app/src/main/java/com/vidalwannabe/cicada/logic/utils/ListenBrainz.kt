package com.vidalwannabe.cicada.logic.utils

import android.content.Context
import android.net.Uri
import com.vidalwannabe.cicada.core.catalog.BrainzClient
import com.vidalwannabe.cicada.core.catalog.BrainzClient.Missing
import com.vidalwannabe.cicada.core.catalog.BrainzClient.Verification
import com.vidalwannabe.cicada.core.catalog.mbid
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

internal data class BrainzTrack(val artist: String, val title: String, val album: String = "",
    val listenedAtMillis: Long = 0L, val recordingId: String? = null, val artistId: String? = null,
    val releaseId: String? = null)
internal data class BrainzProfile(
    val user: String = "",
    val enabled: Boolean = false,
    val rows: Map<String, List<BrainzTrack>> = emptyMap(),
    val updated: Long = 0,
    val busy: Boolean = false,
    val error: Problem? = null
) {
    enum class Problem { MISSING, NETWORK, PARTIAL, VERIFICATION }
}

private fun JSONArray.objects() = (0 until length()).mapNotNull { optJSONObject(it) }
private fun JSONObject.items(key: String) = optJSONArray(key)?.objects().orEmpty()
private fun JSONObject.text(key: String) = if (isNull(key)) "" else optString(key).trim()

internal fun JSONObject.brainzTrack(listenedAtMillis: Long = 0L): BrainzTrack {
    val mapping = optJSONObject("mbid_mapping")
    val extra = optJSONObject("additional_info")
    fun identifier(key: String) = mapping?.text(key).mbid() ?: extra?.text(key).mbid() ?: text(key).mbid()
    val artists = mapping?.optJSONArray("artist_mbids") ?: extra?.optJSONArray("artist_mbids")
        ?: optJSONArray("artist_mbids")
    return BrainzTrack(text("artist_name"), text("track_name"), text("release_name"), listenedAtMillis,
        identifier("recording_mbid"), artists?.optString(0).mbid() ?: identifier("artist_mbid"),
        identifier("release_mbid"))
}

internal fun JSONObject.playlistRecordingId(): String? {
    val ids = optJSONArray("identifier")
    val id = ids?.optString(0) ?: text("identifier")
    return id.trimEnd('/').substringAfterLast('/').mbid()
}

/** Read only. Public usernames are sufficient. No local tracks or play events are uploaded. */
internal class ListenBrainz private constructor(context: Context) {
    private val prefs = context.getSharedPreferences("listenbrainz", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val state = MutableStateFlow(BrainzProfile(
        user = prefs.getString("user", "").orEmpty(), enabled = prefs.getBoolean("enabled", false)
    ))
    val profile = state.asStateFlow()
    private var request: Job? = null
    private var lastAttempt = 0L

    init {
        if (state.value.enabled) refresh()
    }

    fun disconnect() {
        request?.cancel()
        prefs.edit().clear().apply()
        state.value = BrainzProfile()
    }

    fun enable(on: Boolean) {
        request?.cancel()
        prefs.edit().putBoolean("enabled", on).apply()
        state.value = state.value.copy(enabled = on, busy = false, error = null)
        if (on) refresh(true)
    }

    fun refresh(force: Boolean = false, username: String = state.value.user) {
        val before = state.value
        val now = System.currentTimeMillis()
        if (username.isBlank() || before.busy || !force && (!before.enabled ||
            now - lastAttempt in 0..59_999 || now - before.updated in 0..899_999)) return
        lastAttempt = now
        state.value = before.copy(busy = true, error = null)
        request = scope.launch {
            try {
                if (username == before.user && before.updated == 0L) {
                    val cached = withContext(Dispatchers.IO) {
                        runCatching { decode(prefs.getString("snapshot", null) ?: "") }.getOrNull()
                    }
                    if (cached != null) state.value = state.value.copy(rows = cached,
                        updated = prefs.getLong("updated", 0))
                    if (!force && now - state.value.updated in 0..899_999) return@launch
                }
                val previous = state.value.rows.takeIf { username == before.user }.orEmpty()
                val result = withContext(Dispatchers.IO) { download(Uri.encode(username), previous) }
                val snapshot = withContext(Dispatchers.Default) { encode(result.first) }
                ensureActive()
                prefs.edit().putString("user", username).putBoolean("enabled", true)
                    .putString("snapshot", snapshot).putLong("updated", now).apply()
                state.value = BrainzProfile(username, true, result.first, now,
                    error = if (result.second) BrainzProfile.Problem.PARTIAL else null)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ensureActive()
                state.value = state.value.copy(error = when (e) {
                    is Missing -> BrainzProfile.Problem.MISSING
                    is Verification -> BrainzProfile.Problem.VERIFICATION
                    else -> BrainzProfile.Problem.NETWORK
                })
            } finally {
                if (isActive) state.value = state.value.copy(busy = false)
            }
        }
    }

    private fun encode(rows: Map<String, List<BrainzTrack>>) = JSONObject().apply {
        rows.forEach { (key, tracks) ->
            put(key, JSONArray().apply {
                tracks.forEach {
                    put(JSONArray().put(it.artist).put(it.title).put(it.album).put(it.listenedAtMillis)
                        .put(it.recordingId).put(it.artistId).put(it.releaseId))
                }
            })
        }
    }.toString()

    private fun decode(data: String): Map<String, List<BrainzTrack>> {
        val json = JSONObject(data)
        return json.keys().asSequence().associateWith { key ->
            val items = json.getJSONArray(key)
            List(items.length()) { i ->
                val row = items.getJSONArray(i)
                BrainzTrack(row.getString(0), row.getString(1), row.getString(2), row.optLong(3, 0L),
                    row.optString(4).mbid(), row.optString(5).mbid(), row.optString(6).mbid())
            }
        }
    }

    private suspend fun get(path: String) = JSONObject(BrainzClient.Listen.get(path))

    private suspend fun download(user: String, previous: Map<String, List<BrainzTrack>>):
        Pair<Map<String, List<BrainzTrack>>, Boolean> {
        val rows = mutableMapOf<String, List<BrainzTrack>>()
        val recent = get("user/$user/listens?count=100").getJSONObject("payload")
        rows["recent"] = recent.items("listens").mapNotNull { listen ->
            val track = listen.optJSONObject("track_metadata") ?: return@mapNotNull null
            track.brainzTrack(listen.optLong("listened_at", 0L) * 1000L)
        }
        var partial = false
        suspend fun section(key: String, load: suspend () -> List<BrainzTrack>) {
            rows[key] = try {
                load()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Missing) {
                emptyList()
            } catch (_: Exception) {
                partial = true
                previous[key].orEmpty()
            }
        }
        for (kind in listOf("recordings", "artists", "releases")) {
            section(kind) {
                get("stats/user/$user/$kind?range=all_time&count=100").optJSONObject("payload")
                    ?.items(kind).orEmpty().map { it.brainzTrack() }
            }
        }
        section("recommendations") {
            val ids = get("cf/recommendation/user/$user/recording?count=200")
                .optJSONObject("payload")?.items("mbids").orEmpty()
                .mapNotNull { it.text("recording_mbid").mbid() }
            ids.chunked(50).flatMap { batch ->
                val metadata = get("metadata/recording/?recording_mbids=" + batch.joinToString(",") +
                    "&inc=recording+artist+release")
                batch.map { id ->
                    val info = metadata.optJSONObject(id)
                    BrainzTrack(info?.optJSONObject("artist")?.text("name").orEmpty(),
                        info?.optJSONObject("recording")?.text("name").orEmpty(),
                        info?.optJSONObject("release")?.text("name").orEmpty(), recordingId = id)
                }
            }
        }
        section("playlists") {
            val lists = get("user/$user/playlists/createdfor?count=25").items("playlists")
                .mapNotNull { it.optJSONObject("playlist") }
            for (playlist in lists) {
                val type = playlist.optJSONObject("extension")
                    ?.optJSONObject("https://musicbrainz.org/doc/jspf#playlist")
                    ?.optJSONObject("additional_metadata")?.optJSONObject("algorithm_metadata")
                    ?.text("source_patch") ?: continue
                if (type !in mixKeys || type in rows) continue
                val id = playlist.text("identifier").trimEnd('/').substringAfterLast('/')
                if (id.mbid() == null) continue
                section(type) {
                    get("playlist/$id").getJSONObject("playlist").items("track").map {
                        BrainzTrack(it.text("creator"), it.text("title"), it.text("album"),
                            recordingId = it.playlistRecordingId())
                    }
                }
            }
            emptyList()
        }
        rows.remove("playlists")
        return rows to partial
    }

    companion object {
        val mixKeys = listOf("daily-jams", "weekly-jams", "weekly-exploration")
        private var instance: ListenBrainz? = null
        @Synchronized fun get(context: Context) = instance ?: ListenBrainz(context.applicationContext)
            .also { instance = it }
    }
}
