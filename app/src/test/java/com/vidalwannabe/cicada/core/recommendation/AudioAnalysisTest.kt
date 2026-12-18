package com.vidalwannabe.cicada.core.recommendation

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import org.junit.Assert.*
import org.junit.Test

class AudioAnalysisTest {
    @Test fun rejectsShortSamplesSilenceAndNonRhythmicTones() {
        val probe = RhythmProbe(8_000)
        repeat(8_000) { probe.sample(.2f) }
        assertNull(probe.result(0))
        val silent = RhythmProbe(8_000)
        repeat(8_000 * 5) { silent.sample(0f) }
        assertNull(silent.result(0))
        val tone = RhythmProbe(8_000)
        repeat(8_000 * 5) { tone.sample((.25 * sin(2 * PI * 400 * it / 8_000)).toFloat()) }
        assertEquals(0, tone.result(0)?.bpm)
    }

    @Test fun tempoAndPowerAreDerivedFromPcm() {
        fun rhythm(bpm: Int, level: Float): Acoustics {
            val sampleRate = 44_100
            val probe = RhythmProbe(sampleRate)
            val pulse = sampleRate * 60 / bpm
            repeat(10 * sampleRate) { i ->
                val value = if (i % pulse < sampleRate / 12) level else .01f
                probe.sample((sin(2 * PI * 440 * i / sampleRate) * value).toFloat())
            }
            return checkNotNull(probe.result(45))
        }
        val loud = rhythm(120, .96f)
        val soft = rhythm(75, .15f)
        assertEquals(45L, loud.stamp)
        assertTrue(abs(loud.bpm - 120) <= 2)
        assertTrue(abs(soft.bpm - 75) <= 2)
        assertTrue(loud.energy > soft.energy)
        assertTrue(loud.energy in 0f..1f)
    }

    @Test fun moodComesFromWholeTagsOrJointPowerAndTempo() {
        fun classify(energy: Float, bpm: Int) = Mood.classify(
            emptyList(), emptyList(), null, 0f, Acoustics(1, bpm, energy))
        val high = classify(.8f, 140)
        assertTrue(high and Mood.ENERGY.bit != 0)
        assertTrue(high and Mood.WORKOUT.bit != 0)
        assertTrue(classify(.1f, 85) and Mood.RELAX.bit != 0)
        assertEquals(0, classify(.1f, 0))
        val tagged = Mood.classify(listOf("Ambient"), listOf("Love", "unhappy"), "Soft; Dreamy", 130f, null)
        assertTrue(tagged and Mood.FOCUS.bit != 0)
        assertTrue(tagged and Mood.RELAX.bit != 0)
        assertTrue(tagged and Mood.ROMANCE.bit != 0)
        assertTrue(tagged and Mood.LATE_NIGHT.bit != 0)
        assertEquals(0, tagged and (Mood.HAPPY.bit or Mood.ENERGY.bit))
    }
}
