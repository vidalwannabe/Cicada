package org.akanework.gramophone.ui.compose.library

import org.akanework.gramophone.R
import org.junit.Assert.assertEquals
import org.junit.Test

class PersonalMixesTest {
    @Test fun localMixesRemainWhenListenBrainzHasNoMatches() {
        val songs = listOf("song")
        val mixes = personalMixes(songs, songs, songs, emptyMap(), emptyList())
        assertEquals(listOf(R.string.mix_rotation, R.string.mix_favorites, R.string.mix_new),
            mixes.map { it.title })
    }

    @Test fun remoteMixesFollowAvailableLocalMixes() {
        val mixes = personalMixes(listOf("local"), emptyList(), listOf("new"),
            mapOf("daily-jams" to listOf("daily"), "weekly-jams" to emptyList()), listOf("pick"))
        assertEquals(listOf("local", "new", "daily", "pick"), mixes.flatMap { it.tracks })
    }
}
