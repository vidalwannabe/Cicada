package org.akanework.gramophone.logic.utils

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import org.json.JSONArray
import org.json.JSONException
import java.io.Closeable
import java.io.File

/** Disposable, private index. Full comments (including lyrics) are read only for details. */
internal class FlacCache(context: Context, private val cacheOnly: Boolean) : Closeable {
    var needsIndexing = false
        private set

    private val indexKeys = setOf(
        "TITLE", "ALBUM", "ALBUMARTIST", "ALBUM ARTIST", "ARTIST", "GENRE", "DATE", "YEAR",
        "COMPOSER", "WRITER", "TRACKNUMBER", "DISCNUMBER"
    )
    private val file = File(context.cacheDir, "flac-index-v1.db")
    private val hasCache = !cacheOnly || file.exists()
    private var database: SQLiteDatabase? = null

    private fun open(): SQLiteDatabase {
        database?.let { return it }
        return SQLiteDatabase.openOrCreateDatabase(file, null).also {
            database = it
            it.execSQL("CREATE TABLE IF NOT EXISTS tags(path TEXT PRIMARY KEY, stamp TEXT, fields TEXT)")
            if (!cacheOnly) it.beginTransactionNonExclusive()
        }
    }

    fun read(audio: File, generation: Long, modified: Long, size: Long): FlacTags {
        if (!hasCache) {
            needsIndexing = true
            return FlacTags.EMPTY
        }
        val stamp = "$generation:$modified:$size"
        val cached = try {
            open().rawQuery("SELECT fields FROM tags WHERE path=? AND stamp=?", arrayOf(audio.path, stamp)).use {
                if (it.moveToFirst()) it.getString(0) else null
            }
        } catch (_: SQLiteException) {
            null
        }
        if (cached != null) {
            try {
                val fields = JSONArray(cached)
                return FlacTags(List(fields.length()) { fields.getString(it) })
            } catch (_: JSONException) {
                // Replace an unreadable cache entry from the original file below.
            }
        }
        if (cacheOnly) {
            needsIndexing = true
            return FlacTags.EMPTY
        }
        val info = FlacReader.read(audio) ?: return FlacTags.EMPTY
        val fields = info.tags.comments.filter { it.substringBefore('=').uppercase() in indexKeys }
        val encoded = JSONArray(fields).toString()
        if (encoded.length < 128 * 1024) {
            try {
                open().execSQL("INSERT OR REPLACE INTO tags VALUES (?, ?, ?)", arrayOf(audio.path, stamp, encoded))
            } catch (_: SQLiteException) {
                // A full cache must not prevent playback.
            }
        }
        return FlacTags(fields)
    }

    override fun close() {
        try {
            database?.use { db ->
                if (db.inTransaction()) {
                    db.setTransactionSuccessful()
                    db.endTransaction()
                }
            }
        } catch (_: SQLiteException) {
            // The library is already in memory even if the cache could not be committed.
        }
    }
}
