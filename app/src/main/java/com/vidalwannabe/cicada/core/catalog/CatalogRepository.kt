package com.vidalwannabe.cicada.core.catalog

import android.app.Application
import android.content.Context
import android.net.TrafficStats
import android.os.SystemClock
import com.vidalwannabe.cicada.logic.appPreferences
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

/** Shared across the player and library. Only metadata for visible items is requested. */
internal class CatalogRepository private constructor(private val app: Application) {
    private val directory by lazy { File(app.cacheDir, "catalog") }
    private val locks = Array(64) { Mutex() }
    private val downloads = Semaphore(3)
    private val deezer = Throttle(180L)
    private val audioDb = Throttle(2050L)
    private val cleanup = Mutex()
    private var nextCleanup = 0L
    private val enabled get() = app.appPreferences().getBoolean(ONLINE_METADATA, true)

    suspend fun info(key: CatalogKey, language: String): CatalogInfo? =
        json(key.audioDb, audioDb)?.let { key.audioInfo(it, language) }

    suspend fun artwork(key: CatalogKey): File? {
        val primary = json(key.deezer, deezer)?.let(key::deezerArt)
        primary?.let { cached(it, null)?.let { file -> return file } }
        return info(key, "en")?.image?.let { cached(it, null) }
    }

    private suspend fun json(url: String, host: Throttle): JSONObject? = withContext(Dispatchers.IO) {
        val file = cached(url, host) ?: return@withContext null
        try {
            JSONObject(file.readText())
        } catch (_: IOException) {
            null
        } catch (_: JSONException) {
            file.delete()
            null
        }
    }

    private suspend fun cached(url: String, host: Throttle?): File? = withContext(Dispatchers.IO) {
        if (!enabled) return@withContext null
        val name = MessageDigest.getInstance("SHA-256").digest(url.toByteArray())
            .joinToString("") { (it.toInt() and 255).toString(16).padStart(2, '0') }
        val target = File(directory, name)
        locks[name.hashCode() and 63].withLock {
            val exists = target.isFile
            val now = System.currentTimeMillis()
            if (exists && now - target.lastModified() in 0 until TTL) return@withLock target
            if (host != null && !host.acquire()) return@withLock target.takeIf { exists }
            try {
                downloads.withPermit {
                    currentCoroutineContext().ensureActive()
                    if (!enabled) return@withPermit null
                    directory.mkdirs()
                    val tmp = File.createTempFile("pending", ".tmp", directory)
                    try {
                        download(url, tmp, host)
                        if (!tmp.renameTo(target)) throw IOException("Cannot store catalog response")
                    } finally {
                        tmp.delete()
                    }
                    trim(now)
                    target
                }
            } catch (_: IOException) {
                host?.backOff(5000L)
                target.takeIf { exists }
            } catch (_: JSONException) {
                target.takeIf { exists }
            }
        }
    }

    private suspend fun download(url: String, file: File, host: Throttle?) {
        val connection = URL(url).openConnection() as HttpURLConnection
        val previousTag = TrafficStats.getThreadStatsTag()
        TrafficStats.setThreadStatsTag(0x4341)
        try {
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 4500
            connection.readTimeout = 6500
            connection.setRequestProperty("User-Agent", "Cicada/1.0 (Android)")
            val status = connection.responseCode
            if (status == 429) host?.backOff(61_000L)
            if (status != 200) throw IOException("Catalog HTTP $status")
            val image = host == null
            if (image && connection.contentType?.startsWith("image/") != true) throw IOException("Expected image")
            val limit = if (image) 6 * 1024 * 1024 else 1024 * 1024
            connection.inputStream.use { input ->
                file.outputStream().buffered().use { output ->
                    val buffer = ByteArray(16384)
                    var total = 0
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        if (total > limit) throw IOException("Oversized response")
                        output.write(buffer, 0, count)
                    }
                    if (total == 0) throw IOException("Empty response")
                }
            }
            if (!image && JSONObject(file.readText()).has("error")) throw IOException("Catalog unavailable")
        } finally {
            try { connection.disconnect() } finally { TrafficStats.setThreadStatsTag(previousTag) }
        }
    }

    private suspend fun trim(now: Long) = cleanup.withLock {
        if (now < nextCleanup) return@withLock
        nextCleanup = now + 60_000
        val files = directory.listFiles()?.filter { !it.name.endsWith(".tmp") } ?: return@withLock
        var size = files.sumOf { it.length() }
        if (size > BUDGET) for (file in files.sortedBy(File::lastModified)) {
            if (size <= BUDGET) break
            val length = file.length()
            if (file.delete()) size -= length
        }
    }

    internal class Throttle(private val interval: Long) {
        private val lock = Mutex()
        private var next = 0L
        private var resume = 0L

        suspend fun acquire() = lock.withLock {
            if (SystemClock.elapsedRealtime() < resume) return@withLock false
            delay((next - SystemClock.elapsedRealtime()).coerceAtLeast(0L))
            next = SystemClock.elapsedRealtime() + interval
            true
        }

        suspend fun backOff(ms: Long) = lock.withLock {
            resume = maxOf(resume, SystemClock.elapsedRealtime() + ms)
        }

        suspend fun defer(ms: Long) = lock.withLock {
            next = maxOf(next, SystemClock.elapsedRealtime() + ms)
        }
    }

    companion object {
        private const val TTL = 7 * 24 * 60 * 60 * 1000L
        private const val BUDGET = 96L * 1024 * 1024
        @Volatile private var instance: CatalogRepository? = null
        fun get(context: Context) = instance ?: synchronized(this) {
            instance ?: CatalogRepository(context.applicationContext as Application).also { instance = it }
        }
    }
}
