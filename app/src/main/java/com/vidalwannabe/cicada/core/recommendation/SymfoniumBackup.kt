package com.vidalwannabe.cicada.core.recommendation

import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.text.Normalizer
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.zip.ZipException
import java.util.zip.ZipInputStream

internal enum class ImportPart { SONGS, ALBUMS, ARTISTS, PLAYS, SKIPS, HISTORY, RESUME }

internal data class ImportedTrack(
    val plays: Int, val skips: Int, val lastPlayed: Long, val lastSkipped: Long, val resumeSeconds: Int
)

internal data class SymfoniumBackup(
    val songs: Map<Long, String>, val albums: Map<String, String>, val artists: Map<String, String>,
    val tracks: Map<String, ImportedTrack>, val history: List<Listen>,
    val missing: Map<ImportPart, Int>
) {
    fun size(part: ImportPart) = when (part) {
        ImportPart.SONGS -> songs.size.toLong()
        ImportPart.ALBUMS -> albums.size.toLong()
        ImportPart.ARTISTS -> artists.size.toLong()
        ImportPart.PLAYS -> tracks.values.sumOf { it.plays.toLong() }
        ImportPart.SKIPS -> tracks.values.sumOf { it.skips.toLong() }
        ImportPart.RESUME -> tracks.values.count { it.resumeSeconds > 0 }.toLong()
        ImportPart.HISTORY -> history.size.toLong()
    }
}

internal class ProtectedBackup : Exception()

// Stream only the public user data. Never extract archive paths or load settings/providers.
internal fun readSymfonium(input: InputStream): JSONArray {
    try {
        ZipInputStream(input.buffered()).use { zip ->
            val buffer = ByteArray(16384)
            var budget = 128 * 1024 * 1024
            repeat(1024) {
                val entry = zip.nextEntry ?: error("Missing user data")
                val data = if (entry.name == "user_data.json") ByteArrayOutputStream() else null
                if (entry.name == "user_data.enc") throw ProtectedBackup()
                while (true) {
                    val n = zip.read(buffer)
                    if (n < 0) break
                    budget -= n
                    require(budget >= 0)
                    if (data != null) {
                        require(data.size() + n <= 24 * 1024 * 1024)
                        data.write(buffer, 0, n)
                    }
                }
                if (data != null) return JSONArray(data.toString("UTF-8"))
            }
        }
    } catch (e: ZipException) {
        if (e.message.orEmpty().contains("encrypt", true)) throw ProtectedBackup()
        throw e
    }
    error("Too many entries")
}

private fun String.pathKey() = Normalizer.normalize(
    removePrefix("/storage/emulated/0/").removePrefix("/sdcard/").trimStart('/'), Normalizer.Form.NFC
).lowercase()

private fun String.artistKey() = Normalizer.normalize(lowercase(), Normalizer.Form.NFD)
    .filter { it.isLetterOrDigit() }

private fun String.albumKey() = Normalizer.normalize(trim(), Normalizer.Form.NFC).lowercase()

private fun JSONObject.time(field: String): Long {
    val date = optString(field)
    if (date.isBlank()) return 0
    return runCatching {
        LocalDateTime.parse(date.replace(' ', 'T')).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }.getOrDefault(0)
}

private inline fun JSONObject.rows(key: String, block: (JSONObject) -> Unit) {
    val rows = optJSONArray(key) ?: return
    for (i in 0 until rows.length()) block(rows.getJSONObject(i))
}

internal fun matchSymfonium(
    providers: JSONArray, files: List<Pair<String, String>>,
    albumKeys: List<Pair<String, String>>, artistNames: List<String>
): SymfoniumBackup {
    // Preserve ambiguity: no fuzzy title-only fallback for songs or duplicate album names.
    val paths = files.groupBy({ it.first.pathKey() }, { it.second })
    val titles = albumKeys.groupBy({ it.first.albumKey() }, { it.second })
    val names = artistNames.distinct().groupBy { it.artistKey() }
    val songs = mutableMapOf<Long, String>()
    val albums = mutableMapOf<String, String>()
    val artists = mutableMapOf<String, String>()
    val tracks = mutableMapOf<String, ImportedTrack>()
    val history = mutableMapOf<Long, Listen>()
    val missing = mutableMapOf<ImportPart, Int>()
    fun miss(part: ImportPart, n: Int = 1) { missing[part] = (missing[part] ?: 0) + n }
    var local = false
    for (i in 0 until providers.length()) {
        val provider = providers.getJSONObject(i)
        val rows = provider.optJSONArray("songs") ?: continue
        if ((0 until rows.length()).none {
                rows.getJSONObject(it).optString("externalId").startsWith("content://com.android.externalstorage.documents/")
            }) continue
        local = true
        val ids = mutableMapOf<String, String>()
        provider.rows("songs") { row ->
            val id = paths[row.getString("file").pathKey()]?.singleOrNull()
            val fav = row.optBoolean("isFavorite")
            val plays = row.optInt("playCount").coerceAtLeast(0)
            val skips = row.optInt("skipCount").coerceAtLeast(0)
            val resume = row.optInt("resumePoint").coerceAtLeast(0)
            if (id == null) {
                if (fav) miss(ImportPart.SONGS)
                if (resume > 0) miss(ImportPart.RESUME)
                miss(ImportPart.PLAYS, plays)
                miss(ImportPart.SKIPS, skips)
            } else {
                ids[row.getString("externalId")] = id
                if (fav) songs[id.toLong()] = row.optString("favDate")
                tracks[id] = ImportedTrack(plays, skips, row.time("lastPlayed"), row.time("lastSkipped"), resume)
            }
        }
        provider.rows("albums") { row ->
            if (row.optBoolean("isFavorite")) {
                val title = row.getString("externalId").substringBeforeLast('/').albumKey()
                val key = titles[title]?.singleOrNull()
                if (key == null) miss(ImportPart.ALBUMS) else albums[key] = row.optString("favDate")
            }
        }
        provider.rows("artists") { row ->
            if (row.optBoolean("isFavorite")) {
                val artist = row.getString("externalId").substringBeforeLast('/').artistKey()
                val name = names[artist]?.singleOrNull()
                if (artist.isEmpty() || name == null) miss(ImportPart.ARTISTS)
                else artists[name.lowercase()] = row.optString("favDate")
            }
        }
        provider.rows("history") { row ->
            val id = ids[row.getString("externalId")]
            val date = row.getLong("date")
            val played = row.optBoolean("played")
            val skipped = row.optBoolean("skipped")
            if (id == null || date !in 1..253402300799999L || played == skipped) {
                miss(ImportPart.HISTORY)
            } else {
                // Dates are epoch milliseconds; duration is in seconds. Stable across repeated exports.
                val session = java.util.UUID.nameUUIDFromBytes("symfonium:$date:$id".toByteArray()).leastSignificantBits
                history[session] = Listen(session, id, date, row.optInt("duration").coerceAtLeast(0) * 1000L, played, skipped)
            }
        }
    }
    require(local)
    return SymfoniumBackup(songs, albums, artists, tracks, history.values.toList(), missing)
}

internal const val UNLOGGED_SKIPS = "symfonium:unlogged_skips:"

// Only the increase since the last export is added to existing Cicada plays.
internal fun mergedPlays(current: Int, previous: Long, incoming: Int): Int =
    (current + (incoming - previous).coerceAtLeast(0)).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

internal fun SymfoniumBackup.events(parts: Set<ImportPart>): List<Listen> =
    if (ImportPart.HISTORY !in parts) emptyList() else history.filter {
        if (it.qualified) ImportPart.PLAYS in parts else ImportPart.SKIPS in parts
    }
