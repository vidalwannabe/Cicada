package com.vidalwannabe.cicada.core.catalog

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class BrainzTest {
    private val recording = "e97f805a-ab48-4c52-855e-07049142113d"
    private val artist = "8f6bd1e4-fbe1-4f50-aa9b-94c450ec0f11"
    private val release = "76df3287-6cda-33eb-8e9a-044b5e15ffdd"
    private val genre = "45eb1d9c-588c-4dc8-9394-a14b7c8f02bc"

    @Test fun searchesEscapeNamesAndRejectMissingCredits() {
        val path = requireNotNull(CatalogKey("A & B", "A/B", "\"Soft\"").searchPath())
        assertTrue(path.startsWith("recording?fmt=json&limit=8&query="))
        assertTrue(path.contains("A%20%26%20B"))
        assertTrue(path.contains("A%2FB"))
        assertTrue(path.contains("%5C%22Soft%5C%22"))
        assertNull(CatalogKey("<unknown>", "Album", "Song").searchPath())
        assertNull(CatalogKey("Artist").searchPath())
        assertNull(CatalogKey("Artist", song = "x".repeat(400)).searchPath())
        assertNull("00000000-0000-0000-0000-000000000000".mbid())
        assertNull("../../../playlists/".mbid())
    }

    @Test fun recordingMatchesRequireAnUnambiguousArtistTitleAndDuration() {
        val key = CatalogKey("Portishead", "Dummy", "Roads")
        val match = JSONObject("""{"id":"$recording","title":"roads","length":300000,
            "artist-credit":[{"artist":{"id":"$artist","name":"Portishead"}}],
            "releases":[{"title":"Dummy"}]}""")
        assertEquals(match, key.identify(sequenceOf(match), null, 301000))
        assertNull(key.identify(sequenceOf(match), artist, 270000))
        assertNull(key.identify(sequenceOf(match), release, 300000))
        assertNull(key.copy(album = "Other").identify(sequenceOf(match), artist, 300000))
        assertNull(key.copy(artist = "Cover Band").identify(sequenceOf(match), null, 300000))
        val conflicting = JSONObject(match.toString()).put("id", release)
        assertNull(key.identify(sequenceOf(match, conflicting), null, 300000))
        val albumTrack = JSONObject(match.toString()).apply { remove("releases") }
        assertNull(key.identify(sequenceOf(albumTrack), null, 300000))
        assertEquals(albumTrack, key.identify(sequenceOf(albumTrack), artist, 300000, inAlbum = true))
    }

    @Test fun releaseLookupAcceptsOnlyOneReleaseGroup() {
        val key = CatalogKey("Portishead", "Dummy")
        fun row(id: String) = """{"id":"$id","title":"Dummy","artist-credit":[{"name":"Portishead"}]}"""
        val one = JSONObject("""{"releases":[${row(release)}]}""")
        val two = JSONObject("""{"releases":[${row(release)},${row(recording)}]}""")
        assertEquals(release, key.identifyRelease(one))
        assertNull(key.identifyRelease(two))
    }

    @Test fun musicBrainzSeparatesGenresAndDeduplicatesPositiveTags() {
        val row = JSONObject("""{"id":"$recording","artist-credit":[{"artist":{"id":"$artist"}}],
            "genres":[{"name":"trip hop","count":6}],
            "tags":[{"name":"Trip Hop","count":6},{"name":"soulful","count":1},
                    {"name":"dreamy","count":4},{"name":"ignored","count":-1},{"name":"DREAMY","count":2}]}""")
        val result = row.musicBrainzEntry(BrainzEntry())
        assertEquals(recording, result.recordingId)
        assertEquals(artist, result.artistId)
        assertEquals(listOf("trip hop"), result.genres)
        assertEquals(listOf("dreamy", "soulful"), result.tags)
    }

    @Test fun listenBrainzPrefersRecordingTagsAndUsesAlbumThenArtistAsFallback() {
        val row = JSONObject("""{"artist":{"artists":[{"artist_mbid":"$artist"}]},"tag":{
            "recording":[{"tag":"Dreamy","count":4}],
            "release_group":[{"tag":"trip hop","genre_mbid":"$genre","count":3},{"tag":"dark","count":7}],
            "artist":[{"tag":"rock","genre_mbid":"$genre","count":90}]}}""")
        val entry = row.listenBrainzEntry(BrainzEntry(recording))
        assertEquals(artist, entry.artistId)
        assertEquals(listOf("dreamy"), entry.tags)
        assertEquals(listOf("trip hop"), entry.genres)
        row.getJSONObject("tag").remove("release_group")
        assertEquals(listOf("rock"), row.listenBrainzEntry(BrainzEntry()).genres)
        assertEquals(artist, row.listenBrainzEntry(BrainzEntry(artistId = artist)).artistId)
    }

    @Test fun validatesAndNormalizesSeedsForBothRadioEndpoints() {
        val station = requireNotNull(radioPath(artist, emptyList()))
        assertTrue(station.startsWith("lb-radio/artist/$artist?mode="))
        assertTrue(station.contains("max_recordings_per_artist="))
        val tags = requireNotNull(radioPath(null, listOf("Trip Hop", "R&B", " trip hop ")))
        assertTrue(tags.endsWith("&tag=r%26b&tag=trip%20hop"))
        assertTrue(tags.contains("operator=OR&count=300"))
        listOf(tags, station).forEach { assertTrue(it.contains("pop_begin=0&pop_end=100")) }
        assertNull(radioPath("malformed", listOf("", "<unknown>")))
    }

    @Test fun acceptsBothRadioResponseShapesAndDropsInvalidIds() {
        val tagRows = """[{"recording_mbid":"$recording"},{"recording_mbid":"$recording"},{"recording_mbid":"bad"}]"""
        val artistRows = """{"$artist":[{"similar_artist_mbid":"$artist","recording_mbid":"$recording"}]}"""
        assertEquals(BrainzRadio(recordingIds = listOf(recording)), radioResult(tagRows))
        assertEquals(BrainzRadio(listOf(artist), listOf(recording)), radioResult(artistRows))
    }

    @Test fun cachedEntriesRoundTripIncludingMissesAndExpiredRows() {
        listOf(BrainzEntry(), BrainzEntry(recording, artist, listOf("calm"), genres = listOf("rock"))).forEach {
            assertEquals(it, unpackBrainz(it.pack()))
        }
        val row = CachedBrainz("sample", 1000)
        assertTrue(row.fresh(1000, DAY))
        assertFalse(row.fresh(999, DAY))
        assertFalse(row.fresh(1000 + DAY, DAY))
    }
}
