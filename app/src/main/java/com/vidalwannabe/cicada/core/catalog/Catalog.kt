package com.vidalwannabe.cicada.core.catalog

import java.net.URI
import java.net.URLEncoder
import java.text.Normalizer
import java.util.Locale
import org.json.JSONObject

internal const val ONLINE_METADATA = "catalog_metadata"

internal fun encode(s: String) = URLEncoder.encode(s, "UTF-8").replace("+", "%20")

internal data class CatalogKey(val artist: String, val album: String? = null, val song: String? = null) {
    val isArtist get() = album == null && song == null
    val deezer get() = "https://api.deezer.com/search" + when {
        song != null -> "?q=" + encode("$artist $song")
        album != null -> "/album?q=" + encode("$artist $album")
        else -> "/artist?q=" + encode(artist)
    } + "&limit=8"
    val audioDb get() = "https://www.theaudiodb.com/api/v1/json/123/" + when {
        song != null -> "searchtrack.php?s=" + encode(artist) + "&t=" + encode(song)
        album != null -> "searchalbum.php?s=" + encode(artist) + "&a=" + encode(album)
        else -> "search.php?s=" + encode(artist)
    }
}

internal data class CatalogInfo(
    val description: String? = null,
    val genre: String? = null,
    val year: Int? = null,
    val country: String? = null,
    val label: String? = null,
    val album: String? = null,
    val disc: Int? = null,
    val number: Int? = null,
    val duration: Long? = null,
    val image: String? = null,
    val mood: String? = null
)

internal fun CharSequence?.tag(): String? = this?.toString()?.trim()?.takeUnless {
    it.isEmpty() || it.equals("<unknown>", true) || it.equals("null", true)
}

private val punctuation = Regex("[^\\p{L}\\p{N}]+")
internal fun String.canonical() = Normalizer.normalize(lowercase(Locale.ROOT), Normalizer.Form.NFC)
    .replace(punctuation, " ").trim()

internal fun JSONObject.field(name: String) = optString(name).tag()
internal fun JSONObject.matches(name: String, expected: String) =
    expected.canonical().let { it.isNotEmpty() && it == field(name)?.canonical() }

internal fun JSONObject.entries(key: String) = sequence {
    val list = optJSONArray(key) ?: return@sequence
    for (index in 0 until list.length()) list.optJSONObject(index)?.let { yield(it) }
}

// Do not borrow the first search hit from a tribute act or a different release.
internal fun CatalogKey.deezerMatch(response: JSONObject): JSONObject? =
    response.entries("data").firstOrNull { row ->
        when {
            isArtist -> row.matches("name", artist)
            row.optJSONObject("artist")?.matches("name", artist) != true -> false
            song != null -> row.matches("title", song) &&
                (album == null || row.optJSONObject("album")?.matches("title", album) == true)
            else -> row.matches("title", requireNotNull(album))
        }
    }

internal fun CatalogKey.deezerArt(response: JSONObject): String? {
    val row = deezerMatch(response) ?: return null
    val record = if (song != null) row.optJSONObject("album") ?: return null else row
    val field = if (isArtist) "picture" else "cover"
    return listOf("xl", "big", "medium").firstNotNullOfOrNull {
        record.field("${field}_$it")?.takeIf(::trustedImage)
    }
}

internal fun CatalogKey.audioInfo(response: JSONObject, language: String): CatalogInfo? {
    val key = when { song != null -> "track"; album != null -> "album"; else -> "artists" }
    val row = response.entries(key).firstOrNull {
        it.matches("strArtist", artist) && (album == null || it.matches("strAlbum", album)) &&
            (song == null || it.matches("strTrack", song))
    } ?: return null
    val stem = if (isArtist) "strBiography" else "strDescription"
    val text = listOf(language.uppercase(Locale.ROOT), "EN", "").firstNotNullOfOrNull { row.field(stem + it) }
    val thumb = when { isArtist -> "strArtistThumb"; song != null -> "strTrackThumb"; else -> "strAlbumThumb" }
    return CatalogInfo(
        description = text?.replace("\r\n", "\n"),
        genre = row.field("strGenre") ?: row.field("strStyle"),
        year = row.optInt(if (isArtist) "intFormedYear" else "intYearReleased").takeIf { it in 1..9999 },
        country = row.field("strCountry"),
        label = row.field("strLabel"),
        album = row.field("strAlbum"),
        disc = row.optInt("intCD").takeIf { it > 0 },
        number = row.optInt("intTrackNumber").takeIf { it > 0 },
        duration = row.optLong("intDuration").takeIf { it > 0L },
        image = row.field(thumb)?.takeIf(::trustedImage),
        mood = row.field("strMood")
    )
}

internal fun trustedImage(url: String): Boolean {
    val uri = runCatching { URI(url) }.getOrNull() ?: return false
    return uri.scheme == "https" && uri.userInfo == null && uri.port == -1 &&
        uri.host in setOf("cdn-images.dzcdn.net", "cdn-images.deezer.com", "r2.theaudiodb.com",
            "www.theaudiodb.com", "theaudiodb.com") && !url.contains("/00000000000000000000000000000000/")
}
