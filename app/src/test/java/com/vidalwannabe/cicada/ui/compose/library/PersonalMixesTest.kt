package com.vidalwannabe.cicada.ui.compose.library

import com.vidalwannabe.cicada.R
import org.junit.Assert.assertEquals
import org.junit.Test
import com.vidalwannabe.cicada.core.recommendation.Mix

class PersonalMixesTest {
    @Test fun newLibraryWithNoPlaysOrFavoritesHasOnlyOneNewMusicMix() {
        val mixes = personalMixes(emptyList(), emptyList(), listOf("new"), emptyMap())
        assertEquals(listOf(R.string.mix_new), mixes.map { it.title })
    }

    @Test fun localMixesRemainWhenListenBrainzHasNoMatches() {
        val songs = listOf("song")
        val mixes = personalMixes(songs, songs, songs, emptyMap())
        assertEquals(listOf(R.string.mix_rotation, R.string.mix_favorites, R.string.mix_new),
            mixes.map { it.title })
    }

    @Test fun remoteMixesFollowAvailableLocalMixes() {
        val mixes = personalMixes(listOf("local"), emptyList(), listOf("new"),
            mapOf("daily-jams" to listOf("daily"), "weekly-jams" to emptyList()))
        assertEquals(listOf("local", "new", "daily"), mixes.flatMap { it.tracks })
    }

    @Test fun themedMixesPreserveOrderAndOmitEmptySelections() {
        val tracks = listOf("a", "b")
        val mixes = personalMixes(emptyList(), emptyList(), emptyList(), emptyMap(),
            mapOf(Mix.ENERGY to tracks, Mix.MORNING to emptyList()))
        assertEquals(R.string.mix_energy, mixes.single().title)
        assertEquals(tracks, mixes.single().tracks)
    }
}
