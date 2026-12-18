package com.vidalwannabe.cicada.core.catalog

import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

internal const val BRAINZ_METADATA = "brainz_metadata"

internal data class BrainzEntry(
    val recordingId: String? = null,
    val artistId: String? = null,
    val tags: List<String> = emptyList(),
    val relatedArtists: List<String> = emptyList(),
    val relatedRecordings: List<String> = emptyList(),
    val genres: List<String> = emptyList()
)

internal data class BrainzRadio(
    val artistIds: List<String> = emptyList(),
    val recordingIds: List<String> = emptyList()
)

private val uuid = Regex("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}")
internal fun String?.mbid(): String? = this?.trim()?.lowercase()?.takeIf {
    it.length == 36 && uuid.matches(it) && it != "00000000-0000-0000-0000-000000000000"
}

internal fun CatalogKey.searchPath(): String? {
    if (artist.tag() == null || artist.length + album.orEmpty().length + song.orEmpty().length > 380) return null
    if (song == null && album == null) return null
    fun quote(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
    val entity = if (song == null) "release" else "recording"
    val query = (song.tag()?.let { "recording:" + quote(it) + " AND " } ?: "") + "artist:" + quote(artist) +
        (album.tag()?.let { " AND release:" + quote(it) } ?: "")
    return "$entity?fmt=json&limit=8&query=" + encode(query)
}

private fun JSONObject.creditMatches(name: String, artistId: String?) = entries("artist-credit").any { credit ->
    val person = credit.optJSONObject("artist")
    if (artistId != null) person?.field("id").mbid() == artistId
    else credit.matches("name", name) || person?.matches("name", name) == true
}

internal fun CatalogKey.identifyRelease(response: JSONObject): String? {
    if (album == null) return null
    val candidates = response.entries("releases").filter {
        it.matches("title", album) && it.creditMatches(artist, null) && it.field("id").mbid() != null
    }.distinctBy { it.optJSONObject("release-group")?.field("id").mbid() ?: it.field("id") }
    return candidates.singleOrNull()?.field("id").mbid()
}

/** Require all supplied credits and a unique recording, even for the first search hit. */
internal fun CatalogKey.identify(
    recordings: Sequence<JSONObject>, artistId: String?, durationMs: Long, inAlbum: Boolean = false
): JSONObject? =
    recordings.filter { row ->
        val duration = row.optLong("length", 0)
        val closeLength = duration <= 0 || durationMs <= 0 || kotlin.math.abs(durationMs - duration) <= 5000
        closeLength && row.field("id").mbid() != null && song != null && row.matches("title", song) &&
            row.creditMatches(artist, artistId) &&
            (inAlbum || album == null || row.entries("releases").any { it.matches("title", album) })
    }.distinctBy { it.field("id") }.singleOrNull()

internal fun JSONObject.communityTags(key: String = "tags"): List<String> = entries(key)
    .filter { it.optInt("count", 1) > 0 }
    .sortedByDescending { it.optInt("count", 1) }
    .mapNotNull { it.field("name")?.lowercase()?.takeIf { name -> name.length <= 64 } }
    .distinct().take(16).toList()

internal fun JSONObject.musicBrainzEntry(seed: BrainzEntry): BrainzEntry {
    val genres = communityTags("genres")
    val mainArtist = entries("artist-credit").firstOrNull()?.optJSONObject("artist")
    return seed.copy(
        recordingId = field("id").mbid() ?: seed.recordingId,
        artistId = seed.artistId ?: mainArtist?.field("id").mbid(),
        genres = genres.ifEmpty { seed.genres },
        tags = (communityTags() - genres.toSet()).ifEmpty { seed.tags }
    )
}

/** ListenBrainz mirrors MusicBrainz votes and genre IDs for a batch of recordings. */
internal fun JSONObject.listenBrainzEntry(seed: BrainzEntry): BrainzEntry {
    val primary = optJSONObject("artist")?.entries("artists")?.firstOrNull()
    val artist = seed.artistId ?: primary?.field("artist_mbid").mbid()
    val votes = optJSONObject("tag") ?: return seed.copy(artistId = artist)
    val genres = linkedSetOf<String>()
    val tags = linkedSetOf<String>()
    for (source in listOf("recording", "release_group", "artist")) {
        val useGenres = genres.isEmpty()
        val useTags = tags.isEmpty()
        if (!useTags && !useGenres) break
        for (row in votes.entries(source).sortedByDescending { it.optInt("count", 1) }) {
            if (row.optInt("count", 1) <= 0) continue
            val rowArtist = row.field("artist_mbid").mbid()
            if (rowArtist != null && artist != null && rowArtist != artist) continue
            val name = row.field("tag")?.lowercase()?.takeIf { it.length <= 64 } ?: continue
            if (row.field("genre_mbid").mbid() != null) {
                if (useGenres) genres.add(name)
            } else if (useTags) tags.add(name)
        }
    }
    return seed.copy(artistId = artist, genres = genres.take(12).ifEmpty { seed.genres },
        tags = (tags - genres).take(16).ifEmpty { seed.tags })
}

internal fun radioPath(artistId: String?, tags: List<String>): String? {
    val popularity = "pop_begin=0&pop_end=100"
    artistId.mbid()?.let {
        return "lb-radio/artist/$it?mode=easy&max_similar_artists=24&max_recordings_per_artist=16&$popularity"
    }
    val filtered = tags.asSequence().mapNotNull { it.tag()?.lowercase() }
        .filter { it.length <= 64 }.distinct().take(5).sorted().toList()
    if (filtered.isEmpty()) return null
    return "lb-radio/tags?operator=OR&count=300&$popularity&" + filtered.joinToString("&") { "tag=" + encode(it) }
}

/** Tag radio returns an array. Artist radio groups that same shape by artist MBID. */
internal fun radioResult(body: String): BrainzRadio {
    val artists = linkedSetOf<String>()
    val recordings = linkedSetOf<String>()
    fun collect(rows: JSONArray?) {
        if (rows == null) return
        for (i in 0 until rows.length()) {
            val row = rows.optJSONObject(i) ?: continue
            row.field("recording_mbid").mbid()?.let(recordings::add)
            row.field("similar_artist_mbid").mbid()?.let(artists::add)
        }
    }
    when (val result = JSONTokener(body).nextValue()) {
        is JSONArray -> collect(result)
        is JSONObject -> result.keys().forEach { key ->
            key.mbid()?.let(artists::add)
            collect(result.optJSONArray(key))
        }
    }
    return BrainzRadio(artists.take(48), recordings.take(512))
}
