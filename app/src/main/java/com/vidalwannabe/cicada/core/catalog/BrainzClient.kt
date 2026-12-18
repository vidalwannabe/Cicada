package com.vidalwannabe.cicada.core.catalog

import android.net.TrafficStats
import com.vidalwannabe.cicada.BuildConfig
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal fun quotaDelay(resetInSeconds: Long?, remaining: Int?): Long {
    if (resetInSeconds == null || remaining == null || remaining < 0) return 0L
    return resetInSeconds.coerceIn(0L, 86_400L) * 1000L / (remaining + 1L)
}

/** Both hosts receive read-only requests. Keep one budget per host across all screens. */
internal enum class BrainzClient(private val baseUrl: String) {
    Music("https://musicbrainz.org/ws/2/"),
    Listen("https://api.listenbrainz.org/1/");

    class Missing : IOException()
    class Verification : IOException()
    private val limit = CatalogRepository.Throttle(1100L)
    private val serial = Mutex()

    suspend fun get(path: String, allowed: () -> Boolean = { true }): String = serial.withLock {
        if (!limit.acquire()) throw IOException("Rate limited")
        currentCoroutineContext().ensureActive()
        if (!allowed()) throw IOException("Lookup disabled")
        val connection = URL(baseUrl + path).openConnection() as HttpURLConnection
        var cooldown = 0L
        var spacing = 0L
        try {
            suspendCancellableCoroutine { call ->
                call.invokeOnCancellation {
                    // A settings toggle or lifecycle stop can cancel a blocked read from the UI thread.
                    Dispatchers.IO.dispatch(call.context) { connection.disconnect() }
                }
                val previous = TrafficStats.getThreadStatsTag()
                TrafficStats.setThreadStatsTag(0x4C42)
                try {
                    call.context.ensureActive()
                    connection.instanceFollowRedirects = false
                    connection.connectTimeout = 5000
                    connection.readTimeout = 9000
                    connection.setRequestProperty("User-Agent",
                        "Cicada/${BuildConfig.VERSION_NAME} ( https://github.com/vidalwannabe/Cicada )")
                    connection.setRequestProperty("Accept", "application/json")
                    val status = connection.responseCode
                    val reset = connection.getHeaderField("X-RateLimit-Reset-In")?.toLongOrNull()
                    val remaining = connection.getHeaderField("X-RateLimit-Remaining")?.toIntOrNull()
                    spacing = quotaDelay(reset, remaining)
                    val response = when (status) {
                        200 -> {
                            if (connection.contentType?.contains("text/html") == true) throw Verification()
                            connection.inputStream.bufferedReader(Charsets.UTF_8).use { input ->
                                buildString {
                                    val buffer = CharArray(8192)
                                    while (true) {
                                        call.context.ensureActive()
                                        val n = input.read(buffer)
                                        if (n < 0) break
                                        if (length + n > 4 * 1024 * 1024) throw IOException("Oversized response")
                                        append(buffer, 0, n)
                                    }
                                }
                            }
                        }
                        204 -> "{}"
                        404 -> throw Missing()
                        429, 503 -> {
                            val retry = connection.getHeaderField("Retry-After")?.toLongOrNull() ?: 60L
                            cooldown = maxOf(retry, reset ?: 0L).coerceIn(60L, 86400L) * 1000L
                            throw IOException("Rate limited")
                        }
                        else -> throw IOException("Catalog HTTP $status")
                    }
                    call.resume(response)
                } catch (e: Exception) {
                    call.resumeWithException(e)
                } finally {
                    try { connection.disconnect() } finally { TrafficStats.setThreadStatsTag(previous) }
                }
            }
        } finally {
            if (cooldown > 0) limit.backOff(cooldown)
            else if (spacing > 0) limit.defer(spacing)
        }
    }
}
