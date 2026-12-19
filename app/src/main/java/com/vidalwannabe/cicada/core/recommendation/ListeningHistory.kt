package com.vidalwannabe.cicada.core.recommendation

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.util.Log
import androidx.media3.common.MediaItem
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Process-local writer and snapshots shared by the playback service and UI.
 * History and derived audio features are device-local, excluded from Android backup. */
internal class ListeningHistory private constructor(private val app: Context) {
    private val storage = Dispatchers.IO.limitedParallelism(1)
    private val scope = CoroutineScope(SupervisorJob() + storage)
    private val changes = MutableStateFlow(0L)
    val revision: StateFlow<Long> = changes
    private val analysis = Mutex()
    private var profile: ListeningProfile? = null
    private var last: Listen? = null
    private var start = 0 to 0
    private var features: Map<String, Acoustics>? = null

    private val db by lazy {
        SQLiteDatabase.openOrCreateDatabase(File(app.noBackupFilesDir, "listening.db"), null).apply {
            execSQL("""CREATE TABLE IF NOT EXISTS listens(
                session INTEGER PRIMARY KEY, track TEXT NOT NULL, started INTEGER NOT NULL,
                day INTEGER NOT NULL, hour INTEGER NOT NULL, millis INTEGER NOT NULL,
                qualified INTEGER NOT NULL, skipped INTEGER NOT NULL)""")
            execSQL("""CREATE TABLE IF NOT EXISTS audio(
                track TEXT PRIMARY KEY, stamp INTEGER NOT NULL, bpm INTEGER NOT NULL, energy REAL NOT NULL)""")
        }
    }

    fun record(listen: Listen) {
        scope.launch {
            try {
                val previous = last?.takeIf { it.session == listen.session }
                if (previous == null) start = listen.localStart()
                db.execSQL("INSERT OR REPLACE INTO listens VALUES(?,?,?,?,?,?,?,?)", arrayOf<Any>(
                    listen.session, listen.track, listen.started, start.first, start.second,
                    listen.millis, if (listen.qualified) 1 else 0, if (listen.skipped) 1 else 0
                ))
                last = listen
                profile?.checkpoint(listen, previous, start.first, start.second)
                if (listen.qualified || listen.skipped) changes.update { it + 1 }
            } catch (error: SQLiteException) {
                Log.w(TAG, "Could not checkpoint listening history", error)
            }
        }
    }

    suspend fun importEvents(events: List<Listen>) = withContext(storage) {
        if (events.isEmpty()) return@withContext
        db.beginTransaction()
        try {
            db.compileStatement("INSERT OR IGNORE INTO listens VALUES(?,?,?,?,?,?,?,?)").use { insert ->
                for (event in events) {
                    val (day, hour) = event.localStart()
                    insert.bindLong(1, event.session)
                    insert.bindString(2, event.track)
                    insert.bindLong(3, event.started)
                    insert.bindLong(4, day.toLong())
                    insert.bindLong(5, hour.toLong())
                    insert.bindLong(6, event.millis)
                    insert.bindLong(7, if (event.qualified) 1L else 0L)
                    insert.bindLong(8, if (event.skipped) 1L else 0L)
                    insert.executeInsert()
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        profile = null
        changes.update { it + 1 }
    }

    suspend fun snapshot(): Profile = withContext(storage) {
        try {
            val index = profile ?: loadProfile().also { profile = it }
            index.snapshot()
        } catch (error: SQLiteException) {
            Log.w(TAG, "Could not read listening history", error)
            Profile()
        }
    }

    private fun loadProfile(): ListeningProfile {
        val result = ListeningProfile()
        db.rawQuery("""SELECT track, day, MAX(CASE WHEN qualified=1 THEN started ELSE 0 END),
            SUM(qualified), SUM(skipped), SUM(millis),
            SUM(CASE WHEN hour BETWEEN 5 AND 10 THEN qualified ELSE 0 END),
            SUM(CASE WHEN hour>=22 OR hour<5 THEN qualified ELSE 0 END)
            FROM listens GROUP BY track, day""", null).use { rows ->
            while (rows.moveToNext()) {
                result.add(rows.getString(0), rows.getInt(1), rows.getLong(2),
                    rows.getInt(3), rows.getInt(4), rows.getLong(5), rows.getInt(6), rows.getInt(7))
            }
        }
        return result
    }

    suspend fun acoustics(): Map<String, Acoustics> = withContext(storage) {
        features ?: try {
            val result = HashMap<String, Acoustics>()
            db.rawQuery("SELECT track, stamp, bpm, energy FROM audio", null).use { rows ->
                while (rows.moveToNext()) {
                    result[rows.getString(0)] = Acoustics(rows.getLong(1), rows.getInt(2), rows.getFloat(3))
                }
            }
            result.also { features = it }
        } catch (error: SQLiteException) {
            Log.w(TAG, "Could not read local audio features", error)
            emptyMap()
        }
    }

    /** Explicitly opted in by the user. One decoder at a time, never the active player. */
    suspend fun analyze(tracks: List<MediaItem>, onProgress: (Int) -> Unit = {}) = analysis.withLock {
        val known = acoustics()
        var progress = -1
        var dirty = false
        try {
            withContext(Dispatchers.IO) {
                for ((i, track) in tracks.withIndex()) {
                    currentCoroutineContext().ensureActive()
                    val stamp = track.audioStamp()
                    if (known[track.mediaId]?.stamp != stamp) {
                        val result = analyzeAudio(app, track, stamp)
                        if (result != null) {
                            withContext(storage) {
                                db.execSQL("INSERT OR REPLACE INTO audio VALUES(?,?,?,?)",
                                    arrayOf<Any>(track.mediaId, stamp, result.bpm, result.energy))
                                features = null
                                dirty = true
                            }
                        }
                    }
                    val percent = (i + 1) * 100 / tracks.size
                    if (progress != percent) {
                        progress = percent
                        onProgress(progress)
                    }
                }
            }
        } catch (error: SQLiteException) {
            Log.w(TAG, "Local audio analysis paused", error)
        } finally {
            if (dirty) changes.update { it + 1 }
        }
    }

    companion object {
        private const val TAG = "ListeningHistory"
        @Volatile private var instance: ListeningHistory? = null
        fun get(context: Context): ListeningHistory = instance ?: synchronized(this) {
            instance ?: ListeningHistory(context.applicationContext).also { instance = it }
        }
    }
}

internal fun MediaItem.audioStamp(): Long {
    val extras = mediaMetadata.extras
    val version = extras?.getLong("ArtworkVersion") ?: 0L
    val modified = extras?.getLong("ModifiedDate") ?: 0L
    return 31L * version + modified
}
