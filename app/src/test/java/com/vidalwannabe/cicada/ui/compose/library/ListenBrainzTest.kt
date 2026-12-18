package com.vidalwannabe.cicada.ui.compose.library

import com.vidalwannabe.cicada.logic.utils.BrainzTrack
import com.vidalwannabe.cicada.logic.utils.brainzTrack
import com.vidalwannabe.cicada.logic.utils.playlistRecordingId
import org.json.JSONObject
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

    @Test fun recordingIdsOverrideDisplayNamesButCannotMatchAConflict() {
        val recording = "e97f805a-ab48-4c52-855e-07049142113d"
        val track = BrainzTrack("Artist", "Song", recordingId = recording)
        val renamed = track.copy(artist = "Alias", title = "Localized")
        val byId = mapOf(recording to listOf("Original", "New Edition"))
        assertEquals("New Edition", matchTrack(renamed.copy(album = "new edition"), library, byId, { recording }) { it })
        assertEquals(null, matchTrack(track, library, emptyMap(), { "another" }) { it })
        assertEquals("Album", matchTrack(track, library, emptyMap(), { null }) { it })
    }

    @Test fun parsesRecordingIdsFromListensStatsAndJspf() {
        val recording = "e97f805a-ab48-4c52-855e-07049142113d"
        val artist = "8f6bd1e4-fbe1-4f50-aa9b-94c450ec0f11"
        val ids = """{"recording_mbid":"$recording","artist_mbids":["$artist"]}"""
        val listen = JSONObject("""{"artist_name":"A","track_name":"B","mbid_mapping":$ids}""")
        assertEquals(BrainzTrack("A", "B", listenedAtMillis = 1000, recordingId = recording, artistId = artist),
            listen.brainzTrack(1000))
        assertEquals(recording, JSONObject(ids).brainzTrack().recordingId)
        val track = JSONObject("""{"identifier":["https://musicbrainz.org/recording/$recording"]}""")
        assertEquals(recording, track.playlistRecordingId())
    }
}
