package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.ui.LibraryScan
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.*
import com.vidalwannabe.cicada.designsystem.layouts.PageMargin
import com.vidalwannabe.cicada.designsystem.layouts.Layout
import com.vidalwannabe.cicada.designsystem.layouts.CardShelf
import com.vidalwannabe.cicada.designsystem.layouts.HomePortraitShelf
import com.vidalwannabe.cicada.designsystem.layouts.PortraitShelf
import com.vidalwannabe.cicada.designsystem.navigation.LocalHeaderInset
import com.vidalwannabe.cicada.designsystem.components.indicators.MusicEmpty
import com.vidalwannabe.cicada.designsystem.components.rows.Section
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicTextButton

internal fun <T> homeShelf(localTitle: Int, local: List<T>, remoteTitle: Int, remote: List<T>?) =
    if (remote.isNullOrEmpty()) localTitle to local else remoteTitle to remote

internal fun <T> topPicks(remote: List<T>?, local: () -> List<T>): List<T> =
    if (remote.isNullOrEmpty()) local() else remote

@Composable
internal fun LibraryActions.Home(feed: HomeFeed) {
    val listState = rememberLazyListState()
    if (!feed.isReady) {
        val failed = library.scan.collectAsStateWithLifecycle().value == LibraryScan.Failed
        MusicEmpty(R.drawable.tab_library,
            stringResource(if (failed) R.string.library_scan_failed else R.string.library_preparing),
            Modifier.padding(bottom = LocalPlayerInset.current),
            if (failed) null else stringResource(R.string.library_preparing_message)) {
            if (failed) MusicTextButton(R.string.home_menu_refresh) { activity.updateLibrary() }
        }
        return
    }
    if (library.mediaItemList.observeValue()?.isEmpty() == true) {
        MusicEmpty(R.drawable.tab_library, stringResource(R.string.library_no_songs),
            Modifier.padding(bottom = LocalPlayerInset.current), stringResource(R.string.library_empty_message)) {
            MusicTextButton(R.string.home_menu_refresh) { activity.updateLibrary() }
        }
        return
    }
    LaunchedEffect(Unit) {
        withFrameNanos { android.util.Log.i("CicadaScan", "Home ready") }
    }
    val seed = feed.recentlyPlayed.firstOrNull()
    val related = relatedMusic(listOfNotNull(seed), feed.recommendations)
    val picks = remember(feed) {
        topPicks(feed.remote?.recommendedAlbums) {
            (feed.unfinished.take(1) + feed.albumsYouLove.take(2) + feed.rediscover.take(2) +
                feed.newReleases.take(2) + feed.recentlyAdded).distinctBy { it.id }.take(10)
        }
    }
    val savedArtists = savedArtists()
    val savedPlaylists = savedPlaylists()
    val mixes = remember(feed) { personalMixes(feed) }
    val (songsTitle, songs) = homeShelf(R.string.home_songs_you_might_like, feed.suggestions,
        R.string.lb_songs, feed.remote?.picks)
    val (topTitle, topTracks) = homeShelf(R.string.home_heavy_rotation, feed.heavyRotation,
        R.string.lb_top, feed.remote?.top)
    val (artistTitle, artists) = homeShelf(R.string.home_artist_spotlight, feed.spotlight,
        R.string.lb_artists, feed.remote?.artists)
    val (albumTitle, albums) = homeShelf(R.string.home_albums_you_love, feed.albumsYouLove,
        R.string.lb_albums, feed.remote?.albums)
    LazyColumn(Modifier.fillMaxSize(), state = listState,
        contentPadding = PaddingValues(top = LocalHeaderInset.current, bottom = LocalPlayerInset.current + 12.dp)) {
        // This first item stays in place as local and remote shelves arrive.
        // Its top padding is also the gap between the Home title and the feed.
        item(key = R.string.home_picks) {
            Column(Modifier.padding(top = 12.dp)) {
                feed.profileNotice?.let { message ->
                    Text(stringResource(message), Modifier.padding(horizontal = PageMargin).padding(bottom = 8.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                }
                if (picks.isNotEmpty()) {
                    Section(stringResource(R.string.home_picks), top = 0.dp)
                    HomePortraitShelf { width ->
                        itemsIndexed(picks) { index, album ->
                            val label = when {
                                album in feed.newReleases -> R.string.home_pick_release
                                index % 2 == 0 && album in feed.whereYouveBeen -> R.string.listen_again
                                else -> R.string.home_album_pick
                            }
                            PickCard(album, width, label)
                        }
                    }
                }
            }
        }
        homeSection(R.string.home_recently_played, feed.recentlyPlayed.isNotEmpty(), onAction = { open(Route(Page.RECENT)) }) {
            HomeTrackCards(feed.recentlyPlayed)
        }
        homeSection(R.string.home_made_for_you, mixes.isNotEmpty()) {
            HomePortraitShelf(PortraitShelf.Mixes) { width ->
                items(mixes) { mix -> MixCard(mix, width) }
            }
        }
        personalStations(feed, includeYours = true, actions = this@Home)
        seed?.mediaMetadata?.artist?.let { artist ->
            homeSection(R.string.home_because, related.albums.isNotEmpty(), titleArgument = artist.toString()) {
                HomeAlbumShelf(related.albums)
            }
        }
        homeSection(R.string.home_find_mood, feed.recommendations.moods.isNotEmpty(), onAction = { open(Route(Page.MOODS)) }) {
            MoodShelf(feed.recommendations)
        }
        homeSection(R.string.home_playlists, savedPlaylists.isNotEmpty()) {
            CardShelf { width ->
                items(savedPlaylists) { playlist ->
                    Box(Modifier.width(width)) {
                        GroupRow(playlist, Layout.GRID, shelf = true) {
                            open(if (playlist.isSmartFavorites) Route(Page.FAVORITES) else playlist.route())
                        }
                    }
                }
            }
        }
        homeSection(songsTitle, songs.isNotEmpty()) {
            TrackShelf(songs)
        }
        homeSection(R.string.home_unfinished_business, feed.unfinished.isNotEmpty()) {
            CardShelf { cardWidth ->
                items(feed.unfinished) { album -> HomeUnfinishedCard(album, cardWidth) }
            }
        }
        homeSection(topTitle, topTracks.isNotEmpty()) {
            HomeTrackCards(topTracks)
        }
        homeSection(R.string.music_favorite_artists, savedArtists.isNotEmpty()) {
            ArtistShelf(savedArtists)
        }
        homeSection(artistTitle, artists.isNotEmpty()) {
            ArtistShelf(artists)
        }
        homeSection(albumTitle, albums.isNotEmpty()) {
            HomeAlbumShelf(albums)
        }
        homeSection(R.string.home_new_releases, feed.newReleases.isNotEmpty()) {
            HomeAlbumShelf(feed.newReleases)
        }
        homeSection(R.string.home_recently_added, feed.recentlyAdded.isNotEmpty()) {
            HomeAlbumShelf(feed.recentlyAdded)
        }
        homeSection(R.string.home_new_faces, feed.newFaces.isNotEmpty()) {
            ArtistShelf(feed.newFaces)
        }
        feed.recommendations.replays.takeIf { it.isNotEmpty() }?.let { periods ->
            homeSection(R.string.replay_title, onAction = { open(Route(Page.REPLAY)) }) {
                ReplayShelf(periods)
            }
        }
        homeSection(R.string.home_rediscover, feed.rediscover.isNotEmpty()) {
            HomeAlbumShelf(feed.rediscover)
        }
    }
}

@Composable
internal fun LibraryData.favoriteTracks(): List<androidx.media3.common.MediaItem> {
    val playlists = library.privatePlaylistList.observeValue()
    val libraryTracks = library.mediaItemList.observeValue()
    return remember(playlists, libraryTracks) {
        val tracks = library.index.tracks
        playlists?.find { it.playlist.name == "favourite" }?.mediaItems.orEmpty()
            .mapNotNull { tracks[it.mediaItemId.toString()] }
    }
}

@Composable
internal fun LibraryActions.savedArtists(): List<Store.Artist> {
    val stars = starredArtists()
    val artists = library.artistItemList.observeValue()
    return remember(stars, artists) {
        if (stars.isEmpty()) emptyList() else artists.orEmpty().filter { it.title?.lowercase() in stars }
    }
}

@Composable
internal fun LibraryActions.savedPlaylists(): List<Store.Playlist> {
    val playlists = favoritePlaylists()
    val pinned = if (isPlaylistFavorite(null)) smartFavorites().takeIf { it.songList.isNotEmpty() } else null
    return remember(pinned, playlists) { listOfNotNull(pinned) + playlists }
}
