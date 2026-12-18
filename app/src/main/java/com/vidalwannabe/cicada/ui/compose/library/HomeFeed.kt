package com.vidalwannabe.cicada.ui.compose.library

import android.content.SharedPreferences
import androidx.compose.runtime.LaunchedEffect
import com.vidalwannabe.cicada.core.catalog.BRAINZ_METADATA
import com.vidalwannabe.cicada.core.catalog.BrainzCatalog
import com.vidalwannabe.cicada.core.recommendation.ListeningHistory
import com.vidalwannabe.cicada.core.recommendation.Recommendations
import com.vidalwannabe.cicada.logic.appPreferences
import com.vidalwannabe.cicada.ui.compose.preferenceValue
import androidx.compose.runtime.key
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.vidalwannabe.cicada.logic.utils.ListenBrainz
import com.vidalwannabe.cicada.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import androidx.media3.common.MediaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.logic.utils.PlayCounts
import com.vidalwannabe.cicada.ui.compose.observeValue
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.concurrent.TimeUnit
import kotlin.random.Random

internal const val AUDIO_ANALYSIS = "audio_analysis"
private const val SHELF_LIMIT = 24
private const val HOUR_MS = 3_600_000L

internal fun suggestionHour(now: Long) = now / HOUR_MS

internal fun <T> mergedHistory(local: List<Pair<T, Long>>, remote: List<Pair<T, Long>>,
                               id: (T) -> String): List<T> =
    (local + remote).sortedByDescending { it.second }.distinctBy { id(it.first) }
        .take(SHELF_LIMIT).map { it.first }

internal data class HomeFeed(
    val recentlyAdded: List<Store.Album>,
    val newFaces: List<Store.Artist>,
    val newReleases: List<Store.Album>,
    val albumsYouLove: List<Store.Album>,
    val heavyRotation: List<MediaItem>,
    val spotlight: List<Store.Artist>,
    val favorites: List<MediaItem>,
    val suggestions: List<MediaItem>,
    val recentlyPlayed: List<MediaItem>,
    val whereYouveBeen: List<Store.Album>,
    val unfinished: List<Store.Album>,
    val rediscover: List<Store.Album>,
    val favoriteIds: Set<String>,
    val remote: BrainzShelves?,
    val profileNotice: Int?,
    val recommendations: Recommendations,
    val isReady: Boolean
)

@Composable
internal fun LibraryData.homeFeed(): HomeFeed {
    val albumSnapshot = library.albumItemList.observeValue()
    val artistSnapshot = library.artistItemList.observeValue()
    val albums = albumSnapshot.orEmpty()
    val artists = artistSnapshot.orEmpty()
    val snapshot = library.mediaItemList.observeValue()
    val tracks = snapshot.orEmpty()
    val preferences = remember(activity) { activity.appPreferences() }
    val enrich by preferenceValue(preferences, BRAINZ_METADATA) { preferences.getBoolean(BRAINZ_METADATA, false) }
    val analyze by preferenceValue(preferences, AUDIO_ANALYSIS) { preferences.getBoolean(AUDIO_ANALYSIS, false) }
    val brainz = remember(activity) { BrainzCatalog.get(activity) }
    val entries by brainz.entries.collectAsStateWithLifecycle()
    val sessions = remember(activity) { ListeningHistory.get(activity) }
    val revision by sessions.revision.collectAsStateWithLifecycle()
    LaunchedEffect(snapshot, enrich) {
        if (snapshot != null) activity.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            brainz.update(tracks, enrich)
        }
    }
    LaunchedEffect(tracks, analyze) {
        if (analyze && tracks.isNotEmpty()) activity.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            try {
                sessions.analyze(tracks) { library.analysisProgress.postValue(it) }
            } finally {
                library.analysisProgress.postValue(null)
            }
        }
    }
    val favoriteTracks = favoriteTracks()
    val favoriteAlbums = favoriteAlbums()
    val favoriteIds = remember(favoriteTracks) { favoriteTracks.mapTo(HashSet()) { it.mediaId } }
    val playCounts = observeHomePlayCounts()
    val suggestionSeed by produceState(suggestionHour(System.currentTimeMillis()), activity) {
        activity.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val now = System.currentTimeMillis()
                value = suggestionHour(now)
                delay(HOUR_MS - now % HOUR_MS)
            }
        }
    }

    val catalog by produceState<HomeCatalog?>(null, albumSnapshot, artistSnapshot) {
        // A missing snapshot is still loading. Publishing an empty ranking here
        // lets later shelves become the initial scroll anchor on a cold start.
        if (albumSnapshot == null || artistSnapshot == null) return@produceState
        value = withContext(Dispatchers.Default) { rankCatalog(albums, artists) }
    }
    val service = remember(activity) { ListenBrainz.get(activity) }
    val profile by service.profile.collectAsStateWithLifecycle()
    LifecycleResumeEffect(service) {
        service.refresh()
        onPauseOrDispose { }
    }
    val remote = if (profile.enabled) key(profile.user) {
        val shelves by produceState(BrainzShelves(), profile.rows, tracks, albums, artists, entries) {
            value = withContext(Dispatchers.Default) { matchProfile(profile.rows, tracks, albums, artists, entries) }
        }
        shelves
    } else null
    val listening by produceState<HomeListening?>(
        null, snapshot, artistSnapshot, favoriteTracks, favoriteAlbums, playCounts, suggestionSeed
    ) {
        if (snapshot == null || artistSnapshot == null) return@produceState
        val counts = playCounts ?: return@produceState
        value = withContext(Dispatchers.Default) {
            rankListening(tracks, artists, favoriteTracks, favoriteAlbums, counts, suggestionSeed, favoriteIds)
        }
    }
    val history by produceState<HomeHistory?>(null, snapshot, albumSnapshot, playCounts) {
        if (snapshot == null || albumSnapshot == null) return@produceState
        val counts = playCounts ?: return@produceState
        value = withContext(Dispatchers.Default) { rankHistory(tracks, albums, counts) }
    }
    val recommendations by produceState(Recommendations.Empty, snapshot, favoriteIds, remote?.picks, entries, revision, suggestionSeed) {
        if (snapshot != null) value = Recommendations.build(activity.applicationContext, tracks,
            favoriteIds, remote?.picks.orEmpty(), entries, library.index.tracks, playCounts)
    }
    val currentCatalog = catalog
    val currentListening = listening
    val currentHistory = history
    return HomeFeed(
        recentlyAdded = currentCatalog?.recentlyAdded.orEmpty(),
        newFaces = currentCatalog?.newFaces.orEmpty(),
        newReleases = currentCatalog?.newReleases.orEmpty(),
        remote = remote,
        profileNotice = when {
            remote == null || remote.picks.isNotEmpty() || remote.mixes.isNotEmpty() -> null
            profile.busy -> R.string.lb_loading
            profile.error != null -> R.string.lb_partial
            (ListenBrainz.mixKeys + "recommendations").any { profile.rows[it].orEmpty().isNotEmpty() } ->
                R.string.lb_nomatch
            else -> R.string.lb_waiting
        },
        albumsYouLove = favoriteAlbums,
        heavyRotation = currentListening?.heavyRotation.orEmpty(),
        spotlight = currentListening?.spotlight.orEmpty(),
        favorites = currentListening?.favorites.orEmpty(),
        suggestions = recommendations.suggestions.ifEmpty { currentListening?.suggestions.orEmpty() },
        recentlyPlayed = remember(currentHistory, remote) {
            mergedHistory(currentHistory?.recentlyPlayed.orEmpty(), remote?.recent.orEmpty()) { it.mediaId }
        },
        whereYouveBeen = currentHistory?.whereYouveBeen.orEmpty() + remote?.recentAlbums.orEmpty(),
        unfinished = currentHistory?.unfinished.orEmpty(),
        rediscover = currentHistory?.rediscover.orEmpty(),
        favoriteIds = favoriteIds,
        recommendations = recommendations,
        isReady = snapshot != null && currentCatalog != null
    )
}

@Composable
private fun LibraryData.observeHomePlayCounts(): Map<String, *>? {
    val preferences = remember(activity) { PlayCounts.preferences(activity) }
    var revision by remember(preferences) { mutableIntStateOf(0) }
    DisposableEffect(preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> revision++ }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        revision++
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val counts by produceState<Map<String, *>?>(null, preferences, revision) {
        value = withContext(Dispatchers.IO) { preferences.all }
    }
    return counts
}

private data class HomeCatalog(
    val recentlyAdded: List<Store.Album>,
    val newFaces: List<Store.Artist>,
    val newReleases: List<Store.Album>
)

private data class HomeListening(
    val heavyRotation: List<MediaItem>,
    val spotlight: List<Store.Artist>,
    val favorites: List<MediaItem>,
    val suggestions: List<MediaItem>
)

private data class HomeHistory(
    val recentlyPlayed: List<Pair<MediaItem, Long>>,
    val whereYouveBeen: List<Store.Album>,
    val unfinished: List<Store.Album>,
    val rediscover: List<Store.Album>
)

private data class AlbumListen(val album: Store.Album, val lastPlayedAt: Long, val hasUnplayedTracks: Boolean)

private fun rankHistory(
    tracks: List<MediaItem>,
    albums: List<Store.Album>,
    counts: Map<String, *>
): HomeHistory {
    val recentlyPlayed = tracks.mapNotNull { track ->
        val lastPlayedAt = PlayCounts.lastPlayedAt(counts, track.mediaId)
        if (lastPlayedAt > 0) track to lastPlayedAt else null
    }.sortedWith(compareByDescending<Pair<MediaItem, Long>> { it.second }.thenBy { it.first.mediaId })
        .distinctBy { it.first.mediaId }
    val lastPlayedAtById = recentlyPlayed.associate { it.first.mediaId to it.second }
    val albumHistory = albums.mapNotNull { album ->
        val lastPlayedAt = album.songList.maxOfOrNull { lastPlayedAtById[it.mediaId] ?: 0L } ?: 0L
        if (lastPlayedAt == 0L) return@mapNotNull null
        AlbumListen(album, lastPlayedAt, album.songList.any { it.isUnplayed(counts) })
    }.sortedWith(compareByDescending<AlbumListen> { it.lastPlayedAt }
        .thenBy { it.album.title.orEmpty().lowercase() }.thenBy { it.album.id })
    val rediscoverBefore = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(30)
    return HomeHistory(
        recentlyPlayed = recentlyPlayed.take(SHELF_LIMIT),
        whereYouveBeen = albumHistory.take(SHELF_LIMIT).map { it.album },
        unfinished = albumHistory.asSequence().filter { it.hasUnplayedTracks }.take(SHELF_LIMIT).map { it.album }.toList(),
        rediscover = albumHistory.asReversed().asSequence().filter { it.lastPlayedAt <= rediscoverBefore }
            .take(SHELF_LIMIT).map { it.album }.toList()
    )
}

private fun MediaItem.isUnplayed(counts: Map<String, *>): Boolean =
    (counts[mediaId] as? Int ?: 0) <= 0

internal fun LibraryActions.resumeAlbum(album: Store.Album) {
    if (album.songList.isEmpty()) return
    activity.lifecycleScope.launch {
        val (tracks, index) = withContext(Dispatchers.IO) {
            val counts = PlayCounts.preferences(activity).all
            val ordered = orderAlbumTracks(album.songList)
            val lastHeard = ordered.indices.filterNot { ordered[it].isUnplayed(counts) }
                .maxByOrNull { PlayCounts.lastPlayedAt(counts, ordered[it].mediaId) }
                ?.takeIf { PlayCounts.lastPlayedAt(counts, ordered[it].mediaId) > 0 } ?: -1
            val unplayed = ordered.indices.filter { ordered[it].isUnplayed(counts) }
            val nextTrack = unplayed.firstOrNull { it > lastHeard } ?: unplayed.firstOrNull() ?: 0
            ordered to nextTrack
        }
        activity.playbackSession.value?.shuffleModeEnabled = false
        playback.playFrom(tracks, index)
    }
}

private val MediaItem.addDate: Long
    get() = mediaMetadata.extras?.getLong("AddDate") ?: 0L

private fun Store.Item.hasName(): Boolean =
    title?.let { it.isNotBlank() && !it.equals("<unknown>", ignoreCase = true) } == true

private fun rankCatalog(albums: List<Store.Album>, artists: List<Store.Artist>): HomeCatalog {
    val today = LocalDate.now()
    val recent = today.minusMonths(3)..today
    return HomeCatalog(
        recentlyAdded = recentlyAddedAlbums(albums),
        newFaces = artists.filter { it.hasName() }.latestBy { artist ->
            artist.songList.asSequence().map { it.addDate }.filter { it > 0 }.minOrNull()
        },
        newReleases = albums.latestBy { album -> album.releaseDate()?.takeIf { it in recent }?.toEpochDay() }
    )
}

internal fun recentlyAddedAlbums(albums: List<Store.Album>): List<Store.Album> =
    albums.latestBy { album -> album.songList.maxOfOrNull { it.addDate }?.takeIf { it > 0 } }

private fun <T : Store.Item> List<T>.latestBy(date: (T) -> Long?): List<T> =
    mapNotNull { item -> date(item)?.let { item to it } }
        .sortedWith(compareByDescending<Pair<T, Long>> { it.second }
            .thenBy { it.first.title.orEmpty().lowercase() }.thenBy { it.first.id })
        .take(SHELF_LIMIT)
        .map { it.first }

private fun Store.Album.releaseDate(): LocalDate? =
    songList.asSequence()
        .mapNotNull { it.mediaMetadata.extras?.getString("ReleaseDate") }
        .distinct()
        .mapNotNull { it.toReleaseDate() }
        .maxOrNull()
        ?: albumYear?.takeIf { it in 1..9999 }?.let { LocalDate.of(it, 1, 1) }

private fun String.toReleaseDate(): LocalDate? {
    val date = when (length) {
        4 -> "$this-01-01"
        7 -> "$this-01"
        10 -> this
        else -> return null
    }
    return try {
        LocalDate.parse(date).takeIf { it.year > 0 }
    } catch (_: DateTimeParseException) {
        null
    }
}

private fun rankListening(
    tracks: List<MediaItem>,
    artists: List<Store.Artist>,
    favoriteTracks: List<MediaItem>,
    favoriteAlbums: List<Store.Album>,
    playCounts: Map<String, *>,
    suggestionSeed: Long,
    favoriteIds: Set<String>
): HomeListening {
    val favoriteAlbumTrackIds = favoriteAlbums.asSequence().flatMap { it.songList.asSequence() }
        .map { it.mediaId }.toHashSet()
    fun MediaItem.plays() = (playCounts[mediaId] as? Int ?: 0).coerceAtLeast(0)
    fun Store.Item.listeningScore() = songList.sumOf {
        val favoriteWeight = when (it.mediaId) {
            in favoriteIds -> 5L
            in favoriteAlbumTrackIds -> 2L
            else -> 0L
        }
        it.plays().toLong() + favoriteWeight
    }

    val rankedArtists = artists.filter { it.hasName() }.map { it to it.listeningScore() }
    val shuffled = shuffledFavorites(favoriteTracks, suggestionSeed) { it.mediaId }
    return HomeListening(
        heavyRotation = tracks.filter { it.plays() > 0 }
            .sortedWith(compareByDescending<MediaItem> { it.plays() }.thenBy { it.mediaId })
            .take(SHELF_LIMIT),
        spotlight = rankedArtists.sortedWith(compareByDescending<Pair<Store.Artist, Long>> { it.second }
            .thenByDescending { it.first.songList.size }.thenBy { it.first.title.orEmpty().lowercase() })
            .take(SHELF_LIMIT).map { it.first },
        suggestions = shuffled.take(SHELF_LIMIT),
        favorites = shuffledFavorites(favoriteTracks, LocalDate.now().toEpochDay()) { it.mediaId }
    )
}

internal fun <T> shuffledFavorites(favorites: List<T>, seed: Long, id: (T) -> String): List<T> =
    favorites.distinctBy(id)
        // Per-track shuffle keys preserve the order of existing favorites when another is added.
        .map { item -> item to Random(seed xor id(item).hashCode().toLong()).nextLong() }
        .sortedWith(compareBy<Pair<T, Long>> { it.second }.thenBy { id(it.first) })
        .map { it.first }
