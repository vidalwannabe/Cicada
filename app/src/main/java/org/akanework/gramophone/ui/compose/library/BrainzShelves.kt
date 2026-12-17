package org.akanework.gramophone.ui.compose.library

import androidx.media3.common.MediaItem
import org.akanework.gramophone.logic.utils.BrainzTrack
import org.akanework.gramophone.logic.utils.ListenBrainz
import org.akanework.gramophone.logic.utils.MediaStoreUtils as Store
import java.text.Normalizer

internal data class BrainzShelves(
    val picks: List<MediaItem> = emptyList(),
    val recent: List<MediaItem> = emptyList(),
    val recentAlbums: List<Store.Album> = emptyList(),
    val top: List<MediaItem> = emptyList(),
    val albums: List<Store.Album> = emptyList(),
    val artists: List<Store.Artist> = emptyList(),
    val recommendedAlbums: List<Store.Album> = emptyList(),
    val mixes: Map<String, List<MediaItem>> = emptyMap()
)

private val spaces = Regex("\\s+")
internal fun String?.brainzName() = Normalizer.normalize(orEmpty(), Normalizer.Form.NFC)
    .trim().lowercase().replace('’', '\'').replace(spaces, " ")

internal fun <T> matchTracks(rows: List<BrainzTrack>, index: Map<Pair<String, String>, List<T>>,
                            album: (T) -> String?): List<T> =
    rows.mapNotNull { row ->
        val artist = row.artist.brainzName()
        val title = row.title.brainzName()
        if (artist.isEmpty() || title.isEmpty()) return@mapNotNull null
        val choices = index[artist to title] ?: return@mapNotNull null
        choices.firstOrNull { row.album.isNotBlank() && album(it).brainzName() == row.album.brainzName() }
            ?: choices.firstOrNull()
    }.distinct()

internal fun matchProfile(
    rows: Map<String, List<BrainzTrack>>, tracks: List<MediaItem>,
    albums: List<Store.Album>, artists: List<Store.Artist>
): BrainzShelves {
    if (rows.isEmpty()) return BrainzShelves()
    val songs = tracks.groupBy {
        it.mediaMetadata.artist?.toString().brainzName() to it.mediaMetadata.title?.toString().brainzName()
    }
    val albumByTrack = buildMap {
        albums.forEach { album -> album.songList.forEach { put(it.mediaId, album) } }
    }
    val albumIndex = albums.associateBy { it.artist.brainzName() to it.title.brainzName() }
    val artistIndex = artists.associateBy { it.title.brainzName() }
    fun match(key: String) = matchTracks(rows[key].orEmpty(), songs) { it.mediaMetadata.albumTitle?.toString() }
    fun albumsOf(items: List<MediaItem>) = items.mapNotNull { albumByTrack[it.mediaId] }.distinctBy { it.id }.take(24)
    val recent = match("recent")
    val mixes = ListenBrainz.mixKeys.associateWith { match(it) }.filterValues { it.isNotEmpty() }
    val picks = match("recommendations")
    return BrainzShelves(
        picks = picks.take(24), recent = recent.take(24), recentAlbums = albumsOf(recent),
        top = match("recordings").take(24),
        albums = rows["releases"].orEmpty().mapNotNull {
            albumIndex[it.artist.brainzName() to it.album.brainzName()]
        }.distinctBy { it.id }.take(24),
        artists = rows["artists"].orEmpty().mapNotNull { artistIndex[it.artist.brainzName()] }.take(24),
        recommendedAlbums = albumsOf(picks + mixes.values.flatten()), mixes = mixes
    )
}
