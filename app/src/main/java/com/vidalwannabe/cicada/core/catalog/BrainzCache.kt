package com.vidalwannabe.cicada.core.catalog

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import androidx.media3.common.MediaItem
import java.io.File
import org.json.JSONArray
import org.json.JSONException

internal const val DAY = 86_400_000L
internal data class CachedBrainz<T>(val value: T, val time: Long) {
    fun fresh(now: Long, ttl: Long) = now - time in 0 until ttl
}

private fun JSONArray.strings(index: Int): List<String> {
    val values = getJSONArray(index)
    return List(values.length()) { values.getString(it) }
}

internal fun BrainzEntry.pack(): String = JSONArray().put(recordingId).put(artistId)
    .put(JSONArray(tags)).put(JSONArray(genres)).toString()

internal fun unpackBrainz(raw: String): BrainzEntry {
    val row = JSONArray(raw)
    return BrainzEntry(row.optString(0).mbid(), row.optString(1).mbid(), row.strings(2), genres = row.strings(3))
}

/** Cache files are local to the app, disposable, and excluded from Android backup.
 * Use MediaStore's per-file generation rather than storing file paths or search text. */
internal class BrainzCache(context: Context) {
    private val path = File(context.cacheDir, "brainz-v1.db")
    private val db by lazy {
        SQLiteDatabase.openOrCreateDatabase(path, null).also { database ->
            database.execSQL("CREATE TABLE IF NOT EXISTS tracks(id TEXT PRIMARY KEY, version INTEGER, saved INTEGER, data TEXT)")
            database.execSQL("CREATE TABLE IF NOT EXISTS radio(seed TEXT PRIMARY KEY, saved INTEGER, data TEXT)")
            val cutoff = System.currentTimeMillis() - 180 * DAY
            database.delete("tracks", "saved < ?", arrayOf(cutoff.toString()))
            database.delete("radio", "saved < ?", arrayOf(cutoff.toString()))
        }
    }

    private fun MediaItem.version() = mediaMetadata.extras?.getLong("ArtworkVersion") ?: 0L

    fun tracks(items: List<MediaItem>): Map<String, CachedBrainz<BrainzEntry>> = try {
        val current = items.associateBy { it.mediaId }
        buildMap {
            db.rawQuery("SELECT id,version,saved,data FROM tracks", null).use { cursor ->
                while (cursor.moveToNext()) {
                    val id = cursor.getString(0)
                    if (current[id]?.version() != cursor.getLong(1)) continue
                    try {
                        put(id, CachedBrainz(unpackBrainz(cursor.getString(3)), cursor.getLong(2)))
                    } catch (_: JSONException) {
                        // A single broken row should not invalidate all cached metadata.
                    }
                }
            }
        }
    } catch (_: SQLiteException) {
        emptyMap()
    }

    fun save(batch: Map<MediaItem, BrainzEntry>) {
        if (batch.isEmpty()) return
        try {
            val now = System.currentTimeMillis()
            db.beginTransactionNonExclusive()
            try {
                batch.forEach { (track, value) ->
                    db.execSQL("INSERT OR REPLACE INTO tracks VALUES (?,?,?,?)",
                        arrayOf(track.mediaId, track.version(), now, value.pack()))
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        } catch (_: SQLiteException) {
            // Keep the in-memory enrichment even if the disk cache is full.
        }
    }

    fun radios(): Map<String, CachedBrainz<BrainzRadio>> = try {
        buildMap {
            db.rawQuery("SELECT seed,saved,data FROM radio ORDER BY saved DESC LIMIT 128", null).use { cursor ->
                while (cursor.moveToNext()) {
                    try {
                        val row = JSONArray(cursor.getString(2))
                        put(cursor.getString(0), CachedBrainz(BrainzRadio(row.strings(0), row.strings(1)), cursor.getLong(1)))
                    } catch (_: JSONException) {
                        // Fetch the missing row on demand.
                    }
                }
            }
        }
    } catch (_: SQLiteException) {
        emptyMap()
    }

    fun save(seed: String, radio: BrainzRadio) {
        val data = JSONArray().put(JSONArray(radio.artistIds)).put(JSONArray(radio.recordingIds))
        try {
            db.execSQL("INSERT OR REPLACE INTO radio VALUES (?,?,?)", arrayOf(seed, System.currentTimeMillis(), data.toString()))
        } catch (_: SQLiteException) {
            // Radio also works with the in-memory response.
        }
    }
}
