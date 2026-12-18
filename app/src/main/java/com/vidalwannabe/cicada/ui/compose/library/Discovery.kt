package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.foundation.Canvas
import com.vidalwannabe.cicada.core.recommendation.Mood
import com.vidalwannabe.cicada.core.recommendation.Recommendations
import com.vidalwannabe.cicada.ui.MainActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.ui.graphics.graphicsLayer
import com.vidalwannabe.cicada.ui.compose.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.Artwork
import com.vidalwannabe.cicada.ui.compose.cover
import com.vidalwannabe.cicada.ui.compose.coverModel
import com.vidalwannabe.cicada.ui.compose.musicTap
import com.vidalwannabe.cicada.ui.compose.observeValue
import com.vidalwannabe.cicada.ui.compose.portrait

@Composable
internal fun LibraryActions.NewMusic(feed: HomeFeed) {
    if (!feed.isReady) return
    val albums = remember(feed.recentlyAdded, feed.newReleases) {
        (feed.newReleases + feed.recentlyAdded).distinctBy { it.id to it.title }
    }
    if (albums.isEmpty()) {
        MusicEmpty(R.drawable.tab_browse, stringResource(R.string.library_no_songs),
            Modifier.padding(bottom = LocalPlayerInset.current), stringResource(R.string.discovery_no_new_music))
        return
    }
    val favorites = starredArtists()
    val followed = remember(albums, favorites) {
        albums.filter { album -> album.creditedArtists().any { it.lowercase() in favorites } }
    }
    val gems = feed.recommendations.smart[com.vidalwannabe.cicada.core.recommendation.SmartRule.NEVER_PLAYED].orEmpty().take(16)
    val recentTracks = remember(albums) { albums.asSequence().mapNotNull { it.songList.firstOrNull() }.take(20).toList() }
    LazyColumn(contentPadding = PaddingValues(bottom = LocalPlayerInset.current + 20.dp)) {
        item {
            BoxWithConstraints(Modifier.padding(top = 6.dp).fillMaxWidth()) {
                val side = (maxWidth - PageMargin * 2).coerceAtMost(452.dp)
                SnappingShelf(side, 12.dp, PageMargin) { width ->
                    items(albums.take(8)) { album ->
                        Column(Modifier.width(width).musicTap { open(album.route()) }) {
                            DividerLine()
                            Text(stringResource(R.string.new_this_week).uppercase(), Modifier.padding(top = 8.dp),
                                color = MaterialTheme.colorScheme.primary, style = musicTypography.labelMedium, fontSize = 11.sp)
                            Text(album.label(), style = musicTypography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(album.artist ?: stringResource(R.string.unknown_artist), Modifier.padding(bottom = 9.dp),
                                style = musicTypography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Box(Modifier.fillMaxWidth().aspectRatio(1.63f).clip(RoundedCornerShape(10.dp)), Alignment.Center) {
                                val cover = album.coverModel()
                                Artwork(cover, Modifier.matchParentSize().coverBlur(30.dp))
                                Box(Modifier.matchParentSize().background(Color.Black.copy(.13f)))
                                Artwork(cover, Modifier.fillMaxHeight(.83f).aspectRatio(1f)
                                    .graphicsLayer { shadowElevation = 12.dp.toPx(); shape = RoundedCornerShape(6.dp); clip = true })
                                MusicIconButton(R.drawable.ic_apple_play, R.string.player_play,
                                    Modifier.align(Alignment.BottomEnd).padding(6.dp), diameter = 34.dp, glyph = 18.dp,
                                    tint = Color.White, background = Color.Black.copy(.44f)) {
                                    playback.playAll(orderAlbumTracks(album.songList), false)
                                }
                            }
                        }
                    }
                }
            }
        }
        homeSection(R.string.new_your_artists, followed.isNotEmpty()) { HomeAlbumShelf(followed) }
        homeSection(R.string.new_songs_local, recentTracks.isNotEmpty()) { TrackShelf(recentTracks) }
        homeSection(R.string.new_releases, feed.newReleases.isNotEmpty()) { HomeAlbumShelf(feed.newReleases) }
        homeSection(R.string.hidden_gems, gems.isNotEmpty()) { TrackShelf(gems) }
        homeSection(R.string.home_find_mood, feed.recommendations.moods.isNotEmpty(), onAction = { open(Route(Page.MOODS)) }) {
            MoodShelf(feed.recommendations)
        }
        homeSection(R.string.home_new_faces, feed.newFaces.isNotEmpty()) {
            CardShelf(12.dp, PageMargin, 3) { width -> items(feed.newFaces) { HomeArtistCard(it, width) } }
        }
    }
}

@Composable
internal fun LibraryActions.Recent(feed: HomeFeed) {
    val tracks = feed.recentlyPlayed
    if (tracks.isEmpty()) {
        MusicEmpty(R.drawable.ic_music_placeholder, stringResource(R.string.home_recently_played),
            Modifier.padding(bottom = LocalPlayerInset.current), stringResource(R.string.discovery_no_recent))
        return
    }
    LazyVerticalGrid(GridCells.Fixed(libraryGridColumns()),
        horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(
            start = PageMargin, end = PageMargin, bottom = LocalPlayerInset.current + 16.dp)) {
        items(tracks.size, key = { tracks[it].mediaId }) { index -> TrackRow(tracks, index, Layout.GRID) }
    }
}

private data class Station(
    val title: String, val tracks: List<MediaItem>, val art: Any?, val accent: Color,
    val artist: Boolean = false, val genre: String? = null, val mood: Mood? = null
)

private fun MainActivity.tunedStations(engine: Recommendations, moods: Boolean): List<Station> =
    if (moods) engine.moods.map { (mood, tracks) ->
        Station(getString(mood.titleRes), tracks, tracks.first().cover(), stationColor(mood.ordinal), mood = mood)
    } else engine.decades.map { (year, tracks) ->
        Station(getString(R.string.decade_title, year), tracks, tracks.first().cover(), stationColor(year / 10))
    }

private fun LibraryActions.tune(station: Station) =
    activity.playStation(station.tracks, station.artist, station.genre, station.mood)

@Composable
internal fun LibraryActions.StationBrowser(engine: Recommendations, moods: Boolean, back: () -> Unit) {
    val stations = remember(engine, moods) { activity.tunedStations(engine, moods) }
    LibraryPage(stringResource(if (moods) R.string.category_moods else R.string.category_decades), back) {
        if (stations.isEmpty()) {
            MusicEmpty(R.drawable.ic_radio, stringResource(R.string.discovery_no_stations), Modifier.padding(bottom = LocalPlayerInset.current),
                stringResource(if (moods) R.string.radio_mood_empty else R.string.radio_decade_empty))
        } else LazyVerticalGrid(GridCells.Fixed(libraryGridColumns()),
            contentPadding = PaddingValues(start = PageMargin, end = PageMargin, bottom = LocalPlayerInset.current + 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(stations.size) { index ->
                val station = stations[index]
                StationCard(station, Modifier.fillMaxWidth()) { tune(station) }
            }
        }
    }
}

@Composable
internal fun LibraryActions.MoodShelf(engine: Recommendations) {
    StationShelf(remember(engine) { activity.tunedStations(engine, true) }) { tune(it) }
}

@Composable
internal fun LibraryActions.Radio(feed: HomeFeed) {
    val engine = feed.recommendations
    val all = library.mediaItemList.observeValue() ?: return
    if (all.isEmpty()) {
        MusicEmpty(R.drawable.tab_radio, stringResource(R.string.radio_yours), Modifier.padding(bottom = LocalPlayerInset.current),
            stringResource(R.string.discovery_no_stations))
        return
    }
    val genres = remember(engine) { engine.genres.entries.mapIndexed { i, (name, tracks) ->
        Station(name, tracks, tracks.first().cover(), stationColor(i), genre = name)
    } }
    val artists = remember(feed.spotlight) { feed.spotlight.filter { it.songList.isNotEmpty() }.take(16).mapIndexed { i, artist ->
        Station(artist.title.orEmpty(), artist.songList, artist.portrait(), stationColor(i + 2), artist = true)
    } }
    val decades = remember(engine) { activity.tunedStations(engine, false) }
    val yours = engine.yours.ifEmpty { all.take(100) }
    val hero = Station(stringResource(R.string.radio_yours), yours, feed.spotlight.firstOrNull()?.portrait()
        ?: yours.first().cover(), Color(0xff6658d3))
    LazyColumn(contentPadding = PaddingValues(bottom = LocalPlayerInset.current + 24.dp)) {
        item { RadioHero(hero) { tune(hero) } }
        homeSection(R.string.radio_stations) {
            Column(Modifier.padding(horizontal = PageMargin), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.radio_local), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                PersonalStations(feed)
            }
        }
        homeSection(R.string.radio_by_artist, artists.isNotEmpty()) { StationShelf(artists) { tune(it) } }
        homeSection(R.string.radio_by_genre, genres.isNotEmpty()) { StationShelf(genres) { tune(it) } }
        homeSection(R.string.radio_by_mood, engine.moods.isNotEmpty(), onAction = { open(Route(Page.MOODS)) }) {
            MoodShelf(engine)
        }
        homeSection(R.string.radio_by_decade, decades.isNotEmpty(), onAction = { open(Route(Page.DECADES)) }) {
            StationShelf(decades) { tune(it) }
        }
    }
}

@Composable
internal fun LibraryActions.PersonalStations(feed: HomeFeed) {
    val choices = listOf(R.string.radio_discovery to feed.recommendations.discovery,
        R.string.radio_favorites to feed.favorites)
    choices.forEachIndexed { i, (label, tracks) ->
        if (tracks.isNotEmpty()) {
            val station = Station(stringResource(label), tracks, tracks.first().cover(), stationColor(i + 1))
            StationWideCard(station.title, station) { tune(station) }
        }
    }
}

@Composable
private fun RadioHero(station: Station, onClick: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = PageMargin, vertical = 10.dp)) {
        val width = maxWidth
        Box(Modifier.fillMaxWidth().height((width * .84f).coerceAtMost(360.dp)).clip(RoundedCornerShape(18.dp))
            .musicTap(enabled = station.tracks.isNotEmpty(), onClick = onClick)) {
            Canvas(Modifier.fillMaxSize()) {
                val colors = listOf(Color(0xff151440), station.accent, Color(0xffdf4e78))
                drawRect(Brush.linearGradient(colors, Offset.Zero, Offset(size.width, size.height)))
                drawCircle(Brush.radialGradient(listOf(Color(0xfff4cf85).copy(.95f), Color(0xfff4cf85).copy(.35f), Color.Transparent),
                    Offset(size.width * .79f, size.height * .14f), size.width * .79f), size.width * .79f,
                    Offset(size.width * .79f, size.height * .14f))
                drawCircle(Brush.radialGradient(listOf(station.accent.copy(.8f), Color.Transparent),
                    Offset(size.width * .08f, size.height * .96f), size.width * .82f), size.width * .82f,
                    Offset(size.width * .08f, size.height * .96f))
            }
            station.art?.let { Artwork(it, Modifier.matchParentSize().graphicsLayer { alpha = .78f },
                fallback = R.drawable.ic_default_cover_artist) }
            Box(Modifier.matchParentSize().background(Brush.horizontalGradient(listOf(Color(0xdd11112e), Color.Transparent))))
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                .40f to Color.Transparent, 1f to Color.Black.copy(.58f))))
            Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(22.dp)) {
                Text(station.title.ifBlank { stringResource(R.string.radio_discovery) }, Modifier.padding(top = 6.dp),
                    color = Color.White, fontSize = 32.sp, lineHeight = 35.sp, fontWeight = FontWeight.Bold,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_shuffle), null, Modifier.size(17.dp), tint = Color.White)
                    Text(pluralStringResource(R.plurals.discovery_station_description, station.tracks.size, station.tracks.size),
                        Modifier.padding(start = 7.dp), color = Color.White.copy(.9f), style = MaterialTheme.typography.bodySmall,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(painterResource(R.drawable.ic_play_circle), null,
                Modifier.align(Alignment.TopEnd).padding(18.dp).size(40.dp), tint = Color.White)
        }
    }
}

@Composable
private fun StationWideCard(title: String, station: Station, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(84.dp).clip(RoundedCornerShape(14.dp)).musicTap(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically) {
        StationArtwork(station, Modifier.size(84.dp))
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(pluralStringResource(R.plurals.songs, station.tracks.size, station.tracks.size), Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(painterResource(R.drawable.ic_apple_play), null, Modifier.padding(end = 16.dp).size(21.dp), tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun StationShelf(stations: List<Station>, onPlay: (Station) -> Unit) {
    androidx.compose.foundation.lazy.LazyRow(contentPadding = PaddingValues(horizontal = PageMargin), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(stations, key = { it.title + it.tracks.firstOrNull()?.mediaId.orEmpty() }) { station ->
            StationCard(station, Modifier.width(174.dp)) { onPlay(station) }
        }
    }
}

@Composable
private fun StationCard(station: Station, modifier: Modifier, onPlay: () -> Unit) {
    Column(modifier.musicTap(onClick = onPlay)) {
        StationArtwork(station, Modifier.fillMaxWidth().aspectRatio(1f))
        Text(if (station.artist) stringResource(R.string.radio_artist, station.title) else station.title,
            Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(pluralStringResource(R.plurals.discovery_station_description, station.tracks.size, station.tracks.size),
            Modifier.padding(top = 2.dp), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun StationArtwork(station: Station, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(12.dp))) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(Brush.linearGradient(listOf(station.accent, station.accent.copy(.48f), Color(0xff131329)), Offset.Zero, Offset(size.width, size.height)))
            drawCircle(Brush.radialGradient(listOf(Color.White.copy(.62f), Color.Transparent), Offset(size.width*.76f,size.height*.22f), size.width*.78f), size.width*.78f, Offset(size.width*.76f,size.height*.22f))
        }
        station.art?.let { Artwork(it, Modifier.matchParentSize(), fallback = R.drawable.ic_default_cover_artist) }
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(.38f)))))
        Icon(painterResource(R.drawable.ic_radio), null, Modifier.align(Alignment.BottomEnd).padding(10.dp).size(20.dp), tint = Color.White)
    }
}

private fun stationColor(seed: Int) = listOf(Color(0xff7c45c7), Color(0xffd84b72), Color(0xff297f8e), Color(0xffd18335), Color(0xff387654))[seed.mod(5)]
