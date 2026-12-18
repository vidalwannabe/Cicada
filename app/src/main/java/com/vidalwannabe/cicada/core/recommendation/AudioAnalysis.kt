package com.vidalwannabe.cicada.core.recommendation

import android.content.Context
import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.os.SystemClock
import androidx.media3.common.MediaItem
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal data class Acoustics(val stamp: Long, val bpm: Int, val energy: Float)

/** Downsample to a 100 Hz onset envelope without retaining PCM. No tempo guess for silence
 * or signals without a convincing recurring beat. Energy is a heuristic, not a genre label. */
internal class RhythmProbe(sampleRate: Int) {
    private val samplesPerFrame = (sampleRate / 100).coerceAtLeast(1)
    private val onsets = FloatArray(1_800)
    private var samples = 0
    private var frames = 0
    private var previous = 0f
    private var power = 0f
    private var brightness = 0f
    private var total = 0f
    private var previousLevel = 0f
    val done get() = frames == onsets.size

    fun sample(value: Float) {
        if (done) return
        val delta = value - previous
        previous = value
        brightness += delta * delta
        power += value * value
        if (++samples < samplesPerFrame) return
        val level = ln(1f + (power + 2 * brightness) * 10000f / samples)
        onsets[frames++] = (level - previousLevel).coerceAtLeast(0f)
        previousLevel = level
        total += power / samples
        samples = 0
        power = 0f
        brightness = 0f
    }

    fun result(stamp: Long): Acoustics? {
        if (frames < 300 || !total.isFinite() || total / frames < 1e-8f) return null
        var best = .20f
        var lag = 0
        // 60..200 bpm. Prefer the first peak when the track also matches a half-time pulse.
        for (distance in 30..100) {
            var dot = 0f
            var a = 0f
            var b = 0f
            for (i in distance + 1 until frames) {
                val left = onsets[i - distance]
                val right = onsets[i]
                dot += left * right
                a += left * left
                b += right * right
            }
            val match = dot / sqrt(a * b + 1e-6f)
            if (match > best + .02f) {
                best = match
                lag = distance
            }
        }
        val bpm = if (lag == 0) 0 else (6000f / lag).roundToInt()
        val loudness = (sqrt(total / frames) / .24f).coerceAtMost(1f)
        val rhythm = (onsets.sum() / frames / .22f).coerceAtMost(1f)
        return Acoustics(stamp, bpm, loudness * .65f + rhythm * .35f)
    }
}

private fun MediaFormat.intOr(key: String, default: Int) = if (containsKey(key)) getInteger(key) else default

private fun RhythmProbe.read(pcm: ByteBuffer, format: MediaFormat) {
    val channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
    val bytes = when (format.intOr(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)) {
        AudioFormat.ENCODING_PCM_16BIT -> 2
        AudioFormat.ENCODING_PCM_FLOAT -> 4
        else -> throw IllegalArgumentException("Unsupported PCM encoding")
    }
    pcm.order(ByteOrder.nativeOrder())
    val frame = bytes * channels
    while (!done && pcm.remaining() >= frame) {
        // Sample one channel to avoid phase cancellation in a stereo mix.
        val next = pcm.position() + frame
        sample(if (bytes == 2) pcm.short / 32768f else pcm.float)
        pcm.position(next)
    }
}

internal suspend fun analyzeAudio(context: Context, item: MediaItem, stamp: Long): Acoustics? {
    val uri = item.localConfiguration?.uri ?: return null
    if (uri.scheme != "file" && uri.scheme != "content") return null
    val source = MediaExtractor()
    try {
        source.setDataSource(context, uri, null)
        val index = (0 until source.trackCount).firstOrNull {
            source.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
        } ?: return null
        val input = source.getTrackFormat(index)
        val mime = input.getString(MediaFormat.KEY_MIME) ?: return null
        source.selectTrack(index)
        if (input.containsKey(MediaFormat.KEY_DURATION)) {
            val duration = input.getLong(MediaFormat.KEY_DURATION)
            if (duration > 24_000_000) source.seekTo(duration / 4, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
        }
        val probe = RhythmProbe(input.getInteger(MediaFormat.KEY_SAMPLE_RATE))
        val deadline = SystemClock.elapsedRealtime() + 8_000L
        if (mime == MediaFormat.MIMETYPE_AUDIO_RAW) {
            val buffer = ByteBuffer.allocateDirect(256 * 1024)
            while (!probe.done && SystemClock.elapsedRealtime() < deadline) {
                currentCoroutineContext().ensureActive()
                buffer.clear()
                val size = source.readSampleData(buffer, 0)
                if (size <= 0) break
                buffer.position(0).limit(size)
                probe.read(buffer, input)
                if (!source.advance()) break
            }
        } else {
            val decoder = MediaCodec.createDecoderByType(mime)
            try {
                decoder.configure(input, null, null, 0)
                decoder.start()
                var output = input
                var eof = false
                val info = MediaCodec.BufferInfo()
                while (!probe.done && SystemClock.elapsedRealtime() < deadline) {
                    currentCoroutineContext().ensureActive()
                    if (!eof) {
                        val slot = decoder.dequeueInputBuffer(2_000L)
                        if (slot >= 0) {
                            val buffer = decoder.getInputBuffer(slot) ?: return null
                            val size = source.readSampleData(buffer, 0)
                            eof = size < 0
                            decoder.queueInputBuffer(slot, 0, size.coerceAtLeast(0), source.sampleTime.coerceAtLeast(0),
                                if (eof) MediaCodec.BUFFER_FLAG_END_OF_STREAM else 0)
                            if (!eof) source.advance()
                        }
                    }
                    val slot = decoder.dequeueOutputBuffer(info, 2_000L)
                    if (slot == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) output = decoder.outputFormat
                    if (slot >= 0) {
                        try {
                            if (info.size > 0) decoder.getOutputBuffer(slot)?.let { probe.read(it, output) }
                        } finally {
                            decoder.releaseOutputBuffer(slot, false)
                        }
                        if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break
                    }
                }
            } finally {
                decoder.release()
            }
        }
        return probe.result(stamp)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: IOException) {
        return null
    } catch (_: RuntimeException) {
        // Unavailable file, inaccessible storage or unsupported platform decoder.
        return null
    } finally {
        source.release()
    }
}
