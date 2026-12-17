package org.akanework.gramophone.ui.compose.library

import org.akanework.gramophone.logic.utils.BrainzTrack
import org.junit.Assert.assertEquals
import org.junit.Test

class ListenBrainzTest {
    private val library = mapOf(
        ("artist" to "song") to listOf("Album", "Live"),
        ("b" to "another") to listOf("Record")
    )

    @Test fun preservesRemoteOrderAndDropsDuplicatesAndMissingFiles() {
        val rows = listOf(BrainzTrack("B", "another"), BrainzTrack("Other", "song"),
            BrainzTrack(" artist ", "SONG", "live"), BrainzTrack("b", "Another"))
        assertEquals(listOf("Record", "Live"), matchTracks(rows, library) { it })
    }

    @Test fun noLocalSubstitutionsWhenRecommendationsAreEmptyOrUnknown() {
        assertEquals(emptyList<String>(), matchTracks(emptyList(), library) { it })
        assertEquals(emptyList<String>(), matchTracks(listOf(BrainzTrack("", "song"),
            BrainzTrack("artist", "song (remix)")), library) { it })
    }

    @Test fun normalizesCommonUnicodeDifferences() {
        assertEquals("Água D’Água".brainzName(), "A\u0301GUA   D'Água".brainzName())
    }
}
