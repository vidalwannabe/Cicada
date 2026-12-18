package com.vidalwannabe.cicada.ui.compose.library

import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.core.catalog.BrainzCatalog
import com.vidalwannabe.cicada.core.playback.RadioSession
import com.vidalwannabe.cicada.core.recommendation.Mood
import com.vidalwannabe.cicada.core.recommendation.Recommendations
import com.vidalwannabe.cicada.ui.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal val Mood.titleRes get() = when (this) {
    Mood.CHILL -> R.string.mood_chill
    Mood.ENERGY -> R.string.mood_energy
    Mood.FOCUS -> R.string.mood_focus
    Mood.SLEEP -> R.string.mood_sleep
    Mood.SAD -> R.string.mood_sad
    Mood.HAPPY -> R.string.mood_happy
    Mood.ROMANCE -> R.string.mood_romance
    Mood.LATE_NIGHT -> R.string.mood_late_night
    Mood.WORKOUT -> R.string.mood_workout
    Mood.RELAX -> R.string.mood_relax
}

/** Resolve locally before playback. A slow network lookup can influence only later refills. */
internal fun MainActivity.playStation(
    tracks: List<MediaItem>, related: Boolean = false, genre: String? = null, mood: Mood? = null
) {
    if (tracks.isEmpty() || playbackSession.value == null) return
    RadioSession.reset()
    val generation = RadioSession.generation
    lifecycleScope.launch {
        val engine = Recommendations.current
        val initial = if (related) withContext(Dispatchers.Default) {
            engine.station(tracks).ifEmpty { tracks.take(100) }
        } else tracks
        if (generation != RadioSession.generation || playbackSession.value == null) return@launch
        val brainz = BrainzCatalog.get(applicationContext)
        val artist = if (related) brainz.entries.value[tracks.first().mediaId]?.artistId
            ?: tracks.first().mediaMetadata.extras?.getString("ArtistMbid") else null
        val tags = mood?.tags?.toList() ?: listOfNotNull(genre)
        val enrich: (suspend () -> List<MediaItem>)? = if (brainz.enabled && (artist != null || tags.isNotEmpty())) {
            {
                val remote = brainz.radio(artist, tags)
                when {
                    genre != null -> engine.genre(genre, remote)
                    mood != null -> {
                        val matches = remote.recordingIds.toHashSet()
                        initial.sortedByDescending { brainz.entries.value[it.mediaId]?.recordingId in matches }
                    }
                    else -> engine.station(tracks, remote)
                }
            }
        } else null
        playback.playAll(initial.take(if (enrich == null) 12 else 4), shuffle = false)
        RadioSession.start(lifecycleScope, initial, enrich)
    }
}
