package com.vidalwannabe.cicada.logic.utils

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteStatement
import org.json.JSONArray
import org.json.JSONException
import java.io.Closeable
import java.io.File

/** Disposable, private index. Full comments (including lyrics) are read only for details. */
internal class FlacCache(context: Context) : Closeable {
    var hits = 0
        private set
    var misses = 0
        private set
    var fileNanos = 0L
        private set

    private val indexKeys = setOf(
        "TITLE", "ALBUM", "ALBUMARTIST", "ALBUM ARTIST", "ARTIST", "GENRE", "DATE", "YEAR",
        "COMPOSER", "WRITER", "TRACKNUMBER", "DISCNUMBER", "COMPILATION", "LABEL", "ORGANIZATION", "PUBLISHER"
    ) + FlacTags.typeKeys + FlacTags.discoveryKeys
    private val file = File(context.cacheDir, "flac-index-v1.db")
    private var database: SQLiteDatabase? = null
    private var lookup: SQLiteStatement? = null

    private fun open(): SQLiteDatabase {
        database?.let { return it }
        return SQLiteDatabase.openOrCreateDatabase(file, null).also {
            database = it
            it.execSQL("CREATE TABLE IF NOT EXISTS tags(path TEXT PRIMARY KEY, stamp TEXT, fields TEXT)")
            it.beginTransactionNonExclusive()
        }
    }

    fun read(audio: File, generation: Long, modified: Long, size: Long, mp3: Boolean): FlacTags {
        val stamp = "4:$generation:$modified:$size"
        val cached = try {
            // Reuse one compiled lookup. A cursor and window per song dominate warm scans.
            val query = lookup ?: open().compileStatement(
                "SELECT COALESCE((SELECT fields FROM tags WHERE path=? AND stamp=?),'')"
            ).also { lookup = it }
            query.bindString(1, audio.path)
            query.bindString(2, stamp)
            query.simpleQueryForString()?.takeIf { it.isNotEmpty() }
        } catch (_: SQLiteException) {
            null
        }
        if (cached != null) {
            hits++
            if (cached == "[]") return FlacTags.EMPTY
            try {
                val fields = JSONArray(cached)
                return FlacTags(List(fields.length()) { fields.getString(it) })
            } catch (_: JSONException) {
                // Replace an unreadable cache entry from the original file below.
            }
        }
        misses++
        val start = System.nanoTime()
        return try {
            readFile(audio, mp3, stamp)
        } finally {
            fileNanos += System.nanoTime() - start
        }
    }

    private fun readFile(audio: File, mp3: Boolean, stamp: String): FlacTags {
        val fields = if (mp3) {
            Id3Tags.read(audio) ?: return FlacTags.EMPTY
        } else {
            val info = FlacReader.read(audio) ?: return FlacTags.EMPTY
            info.tags.comments.filter { it.substringBefore('=').uppercase() in indexKeys } +
                Note.entries.mapNotNull { note -> info.tags.text(note)?.let { "${note.flag}=1" } }
        }
        val encoded = JSONArray(fields).toString()
        if (encoded.length < 128 * 1024) {
            try {
                open().execSQL("INSERT OR REPLACE INTO tags VALUES (?, ?, ?)", arrayOf(audio.path, stamp, encoded))
            } catch (_: SQLiteException) {
                // A full cache must not prevent playback.
            }
        }
        return if (fields.isEmpty()) FlacTags.EMPTY else FlacTags(fields)
    }

    override fun close() {
        try {
            database?.use { db ->
                lookup?.close()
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
