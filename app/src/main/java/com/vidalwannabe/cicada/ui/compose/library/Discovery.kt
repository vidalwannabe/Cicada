package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.foundation.Canvas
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
        homeSection(R.string.category_songs, recentTracks.isNotEmpty()) { TrackShelf(recentTracks) }
        homeSection(R.string.new_releases, albums.size > 1) { HomeAlbumShelf(albums) }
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

private data class Station(val title: String, val tracks: List<MediaItem>, val art: Any?, val accent: Color, val artist: Boolean = false)

@Composable
internal fun LibraryActions.Radio(feed: HomeFeed) {
    val genres = library.genreItemList.observeValue().orEmpty()
    val libraryTracks = library.mediaItemList.observeValue().orEmpty()
    val genreStations = remember(genres) { genres.filter { it.songList.isNotEmpty() }.mapIndexed { i, genre ->
        Station(genre.title.orEmpty(), genre.songList, genre.songList.firstOrNull()?.cover(), stationColor(i))
    } }
    val artistStations = remember(feed.spotlight) { feed.spotlight.filter { it.songList.isNotEmpty() }.take(16).mapIndexed { i, artist ->
        Station(artist.title.orEmpty(), artist.songList, artist.portrait(), stationColor(i + 2), artist = true)
    } }
    val allTracks = remember(libraryTracks) { libraryTracks.distinctBy { it.mediaId } }
    if (allTracks.isEmpty()) {
        MusicEmpty(R.drawable.tab_radio, stringResource(R.string.radio_yours), Modifier.padding(bottom = LocalPlayerInset.current),
            stringResource(R.string.discovery_no_stations))
        return
    }
    val heroStation = Station(stringResource(R.string.radio_yours), allTracks,
        feed.spotlight.firstOrNull()?.portrait() ?: allTracks.first().cover(), Color(0xff6658d3))
    val explore = remember(allTracks, feed.recentlyPlayed) {
        val recent = feed.recentlyPlayed.map { it.mediaId }.toSet()
        allTracks.filterNot { it.mediaId in recent }.ifEmpty { allTracks }
    }
    LazyColumn(contentPadding = PaddingValues(bottom = LocalPlayerInset.current + 24.dp)) {
        item { RadioHero(heroStation) { if (heroStation.tracks.isNotEmpty()) playback.playAll(heroStation.tracks, shuffle = true) } }
        homeSection(R.string.radio_stations) {
            Column(Modifier.padding(horizontal = PageMargin)) {
                Text(stringResource(R.string.radio_local), Modifier.padding(bottom = 12.dp),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                StationWideCard(stringResource(R.string.radio_discovery), Station("", explore,
                    explore.first().cover(), Color(0xffd84b72))) { playback.playAll(explore, shuffle = true) }
            }
        }
        homeSection(R.string.radio_by_genre, genreStations.isNotEmpty()) {
            StationShelf(genreStations) { playback.playAll(it.tracks, shuffle = true) }
        }
        homeSection(R.string.radio_by_artist, artistStations.isNotEmpty()) {
            StationShelf(artistStations) { playback.playAll(it.tracks, shuffle = true) }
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
            Column(Modifier.width(174.dp).musicTap(onClick = { onPlay(station) })) {
                StationArtwork(station, Modifier.fillMaxWidth().aspectRatio(1f))
                Text(if (station.artist) stringResource(R.string.radio_artist, station.title) else station.title,
                    Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(pluralStringResource(R.plurals.discovery_station_description, station.tracks.size, station.tracks.size),
                    Modifier.padding(top = 2.dp), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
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
