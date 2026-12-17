package org.akanework.gramophone.ui.compose.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.utils.MediaStoreUtils as Store
import org.akanework.gramophone.ui.compose.observeValue

@Composable
internal fun LibraryActions.Home(feed: HomeFeed) {
    val listState = rememberLazyListState()
    if (!feed.isReady) return
    if (library.mediaItemList.observeValue()?.isEmpty() == true) {
        Column(Modifier.fillMaxSize().padding(bottom = LocalPlayerInset.current),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(painterResource(R.drawable.tab_library), null, Modifier.size(52.dp), MaterialTheme.colorScheme.primary)
            Text(stringResource(R.string.library_no_songs), Modifier.padding(vertical = 12.dp), fontSize = 20.sp)
            TextButton(onClick = { activity.updateLibrary() }) { Text(stringResource(R.string.home_menu_refresh)) }
        }
        return
    }
    val picks = remember(feed) {
        feed.remote?.recommendedAlbums ?: (feed.unfinished.take(1) + feed.albumsYouLove.take(2) + feed.rediscover.take(2) +
            feed.newReleases.take(2) + feed.recentlyAdded).distinctBy { it.id }.take(10)
    }
    val mixes = remember(feed) { personalMixes(feed) }
    val online = feed.remote != null
    val topTracks = feed.remote?.top ?: feed.heavyRotation
    LazyColumn(Modifier.fillMaxSize(), state = listState,
        contentPadding = PaddingValues(bottom = LocalPlayerInset.current + 12.dp)) {
        feed.profileNotice?.let { message ->
            item(key = "listenbrainz-status") {
                Text(stringResource(message), Modifier.padding(horizontal = PageMargin).padding(top = 16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            }
        }
        homeSection(R.string.home_picks, picks.isNotEmpty()) {
            HomePortraitShelf { width ->
                item { PickCard(picks.first(), width, picks.first() in feed.whereYouveBeen) }
                mixes.firstOrNull()?.let { mix ->
                    item {
                        Column {
                            PickLabel(R.string.home_made_for_you)
                            MixCard(mix, width)
                        }
                    }
                }
                items(picks.drop(1)) { album -> PickCard(album, width, album in feed.whereYouveBeen) }
            }
        }
        homeSection(R.string.home_recently_played, feed.recentlyPlayed.isNotEmpty()) {
            if (feed.whereYouveBeen.isNotEmpty()) HomeAlbumShelf(feed.whereYouveBeen)
            else HomeTrackCards(feed.recentlyPlayed)
        }
        homeSection(R.string.home_made_for_you, mixes.isNotEmpty()) {
            HomePortraitShelf { width ->
                items(mixes) { mix -> MixCard(mix, width) }
            }
        }
        homeSection(if (online) R.string.lb_songs else R.string.home_songs_you_might_like, feed.suggestions.isNotEmpty()) {
            HomeSongShelf(feed.suggestions, feed.favoriteIds)
        }
        homeSection(R.string.home_unfinished_business, feed.unfinished.isNotEmpty()) {
            HomePortraitShelf { cardWidth ->
                items(feed.unfinished) { album -> HomeUnfinishedCard(album, cardWidth) }
            }
        }
        homeSection(R.string.lb_recent_tracks, online && feed.whereYouveBeen.isNotEmpty() &&
            feed.recentlyPlayed.isNotEmpty()) {
            HomeSongShelf(feed.recentlyPlayed, feed.favoriteIds)
        }
        homeSection(if (online) R.string.lb_top else R.string.home_heavy_rotation, topTracks.isNotEmpty()) {
            HomeTrackCards(topTracks)
        }
        homeSection(if (online) R.string.lb_artists else R.string.home_artist_spotlight, feed.spotlight.isNotEmpty()) {
            CardShelf(10.dp, PageMargin) { cardWidth ->
                items(feed.spotlight) { artist ->
                    HomeArtistCard(artist, cardWidth)
                }
            }
        }
        homeSection(if (online) R.string.lb_albums else R.string.home_albums_you_love, feed.albumsYouLove.isNotEmpty()) {
            HomeAlbumShelf(feed.albumsYouLove)
        }
        homeSection(R.string.home_new_releases, feed.newReleases.isNotEmpty()) {
            HomeAlbumShelf(feed.newReleases)
        }
        homeSection(R.string.home_recently_added, feed.recentlyAdded.isNotEmpty()) {
            HomeAlbumShelf(feed.recentlyAdded)
        }
        homeSection(R.string.home_new_faces, feed.newFaces.isNotEmpty()) {
            CardShelf(spacing = 8.dp, inset = PageMargin, visibleColumns = 3) { cardWidth ->
                items(feed.newFaces) { artist ->
                    HomeArtistCard(artist, cardWidth)
                }
            }
        }
        homeSection(R.string.home_rediscover, feed.rediscover.isNotEmpty()) {
            HomeAlbumShelf(feed.rediscover)
        }
    }
}

private val entries = listOf(
    Triple(R.drawable.ic_library_link_icon_playlists, R.string.category_playlists, Page.PLAYLISTS),
    Triple(R.drawable.ic_library_link_icon_artists, R.string.category_artists, Page.ARTISTS),
    Triple(R.drawable.ic_library_link_icon_album, R.string.category_albums, Page.ALBUMS),
    Triple(R.drawable.ic_library_link_icon_songs, R.string.category_songs, Page.SONGS),
    Triple(R.drawable.ic_genres, R.string.category_genres, Page.GENRES)
)

@Composable
internal fun LibraryActions.Collection() {
    val albums = library.albumItemList.observeValue().orEmpty()
    val recent by produceState<List<Store.Album>?>(null, albums) {
        value = withContext(Dispatchers.Default) { recentlyAddedAlbums(albums) }
    }
    val gridState = rememberLazyGridState()
    val recentAlbums = recent ?: return
    LazyVerticalGrid(
        GridCells.Fixed(libraryGridColumns()),
        state = gridState,
        contentPadding = PaddingValues(start = PageMargin, end = PageMargin, bottom = LocalPlayerInset.current + 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                DividerLine()
                entries.forEach { (icon, title, page) ->
                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { open(Route(page)) },
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(icon), null, Modifier.size(if (page == Page.GENRES) 30.dp else 36.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(stringResource(title), Modifier.weight(1f).padding(start = if (page == Page.GENRES) 18.dp else 12.dp),
                            fontSize = 18.sp)
                        Disclosure()
                    }
                    DividerLine(Modifier.padding(start = 48.dp))
                }
            }
        }
        if (recentAlbums.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(stringResource(R.string.recently_added), Modifier.padding(top = 24.dp, bottom = 6.dp),
                    fontSize = 20.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
            items(recentAlbums) { album -> AlbumGridCard(album) }
        }
    }
}

@Composable
internal fun LibraryActions.favoriteTracks(): List<androidx.media3.common.MediaItem> {
    val playlists = library.privatePlaylistList.observeValue()
    val libraryTracks = library.mediaItemList.observeValue()
    return remember(playlists, libraryTracks) {
        val tracks = libraryTracks.orEmpty().associateBy { it.mediaId }
        playlists?.find { it.playlist.name == "favourite" }?.mediaItems.orEmpty()
            .mapNotNull { tracks[it.mediaItemId.toString()] }
    }
}
