package com.vidalwannabe.cicada.logic.utils

import android.content.Context
import android.net.Uri
import android.net.TrafficStats
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

internal data class BrainzTrack(val artist: String, val title: String, val album: String = "",
    val listenedAtMillis: Long = 0L)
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
                tracks.forEach { put(JSONArray().put(it.artist).put(it.title).put(it.album).put(it.listenedAtMillis)) }
            })
        }
    }.toString()

    private fun decode(data: String): Map<String, List<BrainzTrack>> {
        val json = JSONObject(data)
        return json.keys().asSequence().associateWith { key ->
            val items = json.getJSONArray(key)
            List(items.length()) { i ->
                val row = items.getJSONArray(i)
                BrainzTrack(row.getString(0), row.getString(1), row.getString(2), row.optLong(3, 0L))
            }
        }
    }

    private class Missing : IOException()
    private class Verification : IOException()

    private suspend fun get(path: String): JSONObject {
        currentCoroutineContext().ensureActive()
        val connection = URL("https://api.listenbrainz.org/1/$path").openConnection() as HttpURLConnection
        val previousTag = TrafficStats.getThreadStatsTag()
        TrafficStats.setThreadStatsTag(0x4C42)
        try {
            connection.connectTimeout = 8000
            connection.readTimeout = 12000
            connection.setRequestProperty("User-Agent", "Cicada/1.0 (Android music player)")
            connection.setRequestProperty("Accept", "application/json")
            when (connection.responseCode) {
                204 -> return JSONObject()
                404 -> throw Missing()
                200 -> Unit
                else -> throw IOException()
            }
            if (connection.contentType?.contains("text/html") == true) throw Verification()
            return JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        } finally {
            try { connection.disconnect() } finally { TrafficStats.setThreadStatsTag(previousTag) }
        }
    }

    private suspend fun download(user: String, previous: Map<String, List<BrainzTrack>>):
        Pair<Map<String, List<BrainzTrack>>, Boolean> {
        val rows = mutableMapOf<String, List<BrainzTrack>>()
        val recent = get("user/$user/listens?count=100").getJSONObject("payload")
        rows["recent"] = recent.items("listens").mapNotNull { listen ->
            val track = listen.optJSONObject("track_metadata") ?: return@mapNotNull null
            BrainzTrack(track.text("artist_name"), track.text("track_name"), track.text("release_name"),
                listen.optLong("listened_at", 0L) * 1000L)
        }
        var partial = false
        suspend fun section(key: String, load: suspend () -> List<BrainzTrack>) {
            delay(300)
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
                    ?.items(kind).orEmpty().map {
                        BrainzTrack(it.text("artist_name"), it.text("track_name"), it.text("release_name"))
                    }
            }
        }
        section("recommendations") {
            val ids = get("cf/recommendation/user/$user/recording?count=200")
                .optJSONObject("payload")?.items("mbids").orEmpty()
                .mapNotNull { it.text("recording_mbid").takeIf { id -> uuid.matches(id) } }
            ids.chunked(50).flatMap { batch ->
                delay(300)
                val metadata = get("metadata/recording/?recording_mbids=" + batch.joinToString(",") +
                    "&inc=recording+artist+release")
                batch.mapNotNull { id -> metadata.optJSONObject(id)?.let {
                    BrainzTrack(it.optJSONObject("artist")?.text("name").orEmpty(),
                        it.optJSONObject("recording")?.text("name").orEmpty(),
                        it.optJSONObject("release")?.text("name").orEmpty())
                } }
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
                if (!uuid.matches(id)) continue
                section(type) {
                    get("playlist/$id").getJSONObject("playlist").items("track").map {
                        BrainzTrack(it.text("creator"), it.text("title"), it.text("album"))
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
        private val uuid = Regex("[0-9a-fA-F-]{36}")
        private var instance: ListenBrainz? = null
        @Synchronized fun get(context: Context) = instance ?: ListenBrainz(context.applicationContext)
            .also { instance = it }
    }
}
