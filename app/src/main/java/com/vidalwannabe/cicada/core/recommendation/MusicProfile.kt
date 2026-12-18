package com.vidalwannabe.cicada.core.recommendation

import com.vidalwannabe.cicada.core.catalog.BrainzEntry

internal enum class Mix {
    ROTATION, FAVORITES, NEW_MUSIC, DISCOVERY, DEEP_CUTS, CHILL, ENERGY, THROWBACK, MORNING, LATE_NIGHT
}

/** Tags are matched as whole labels. One track may contribute to several stations. */
internal enum class Mood(vararg val tags: String) {
    CHILL("chill", "chillout", "chill out", "downtempo", "mellow", "ambient", "relaxing", "lo-fi"),
    FOCUS("focus", "instrumental", "minimal", "ambient", "neoclassical", "study"),
    ENERGY("energetic", "energy", "dance", "upbeat", "high energy", "drum and bass", "edm"),
    SLEEP("sleep", "drone", "ambient", "calm", "meditation"),
    SAD("sad", "melancholic", "melancholy", "heartbreak", "somber", "sombre"),
    HAPPY("happy", "uplifting", "cheerful", "feel good", "joyful"),
    ROMANCE("romance", "romantic", "love", "sensual"),
    LATE_NIGHT("late night", "atmospheric", "moody", "nocturnal", "dreamy"),
    WORKOUT("workout", "energetic", "aggressive", "dance", "high energy"),
    RELAX("relax", "acoustic", "soothing", "soft", "peaceful", "relaxing");

    val bit get() = 1 shl ordinal

    companion object {
        private val byTag = buildMap<String, Int> {
            for (mood in Mood.entries) for (tag in mood.tags) put(tag, (get(tag) ?: 0) or mood.bit)
        }

        fun classify(
            genres: List<String>, tags: List<String>, embedded: String?, bpm: Float, audio: Acoustics?
        ): Int {
            var result = 0
            fun add(name: String) { result = result or (byTag[name.trim().lowercase()] ?: 0) }
            genres.forEach(::add)
            tags.forEach(::add)
            embedded?.split(';', ',', '/', '|')?.forEach(::add)
            // Rhythm and power are useful together. Tempo alone says little about mood.
            if (audio != null) {
                val tempo = if (bpm in 30f..260f) bpm else audio.bpm.toFloat()
                if (audio.energy >= .65f && tempo >= 118f) result = result or ENERGY.bit or WORKOUT.bit
                if (audio.energy <= .38f && tempo in 40f..100f) result = result or CHILL.bit or RELAX.bit
            }
            return result
        }
    }
}

internal val noBrainz = BrainzEntry()

/** Immutable projection. Files, artwork and raw metadata never enter the scoring loop. */
internal data class Song(
    val id: String,
    val artist: String = "",
    val album: String = "",
    val genres: List<String> = emptyList(),
    val decade: Int = 0,
    val added: Long = 0L,
    val lossless: Boolean = false,
    val moods: Int = 0,
    val brainz: BrainzEntry = noBrainz
) {
    fun has(mood: Mood) = moods and mood.bit != 0
}
