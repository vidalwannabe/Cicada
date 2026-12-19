package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.foundation.Canvas
import com.vidalwannabe.cicada.core.recommendation.Mood
import com.vidalwannabe.cicada.core.recommendation.Recommendations
import com.vidalwannabe.cicada.ui.MainActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.ui.graphics.graphicsLayer
import com.vidalwannabe.cicada.ui.compose.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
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
import com.vidalwannabe.cicada.ui.compose.cover
import com.vidalwannabe.cicada.ui.compose.coverModel
import com.vidalwannabe.cicada.ui.compose.observeValue
import com.vidalwannabe.cicada.ui.compose.portrait
import com.vidalwannabe.cicada.designsystem.layouts.PageMargin
import com.vidalwannabe.cicada.designsystem.layouts.LibrarySpacing
import com.vidalwannabe.cicada.designsystem.layouts.Layout
import com.vidalwannabe.cicada.designsystem.layouts.libraryGridColumns
import com.vidalwannabe.cicada.designsystem.layouts.SnappingShelf
import com.vidalwannabe.cicada.designsystem.layouts.CardShelf
import com.vidalwannabe.cicada.designsystem.navigation.LocalHeaderInset
import com.vidalwannabe.cicada.designsystem.effects.coverBlur
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.indicators.MusicEmpty
import com.vidalwannabe.cicada.designsystem.components.rows.DividerLine
import com.vidalwannabe.cicada.designsystem.components.cards.GridCoverShape
import com.vidalwannabe.cicada.designsystem.components.cards.CardCaption
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicIconButton
import com.vidalwannabe.cicada.designsystem.components.artwork.Artwork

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
    LazyColumn(contentPadding = PaddingValues(top = LocalHeaderInset.current, bottom = LocalPlayerInset.current + 20.dp)) {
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
            ArtistShelf(feed.newFaces)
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
        horizontalArrangement = Arrangement.spacedBy(LibrarySpacing.gridGap), contentPadding = PaddingValues(top = LocalHeaderInset.current,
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
        Station(getString(mood.titleRes), tracks, null, mood.accent(), mood = mood)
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
            contentPadding = PaddingValues(top = LocalHeaderInset.current, start = PageMargin, end = PageMargin, bottom = LocalPlayerInset.current + 16.dp),
            horizontalArrangement = Arrangement.spacedBy(LibrarySpacing.gridGap), verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
    val hero = Station(stringResource(R.string.radio_yours), yours, yours.first().cover(), Color(0xff6658d3))
    LazyColumn(contentPadding = PaddingValues(top = LocalHeaderInset.current, bottom = LocalPlayerInset.current + 24.dp)) {
        item { RadioHero(hero) { tune(hero) } }
        personalStations(feed, includeYours = false, actions = this@Radio)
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

internal fun LazyListScope.personalStations(feed: HomeFeed, includeYours: Boolean, actions: LibraryActions) {
    val choices = listOfNotNull(
        if (includeYours) R.string.radio_yours to feed.recommendations.yours else null,
        R.string.radio_discovery to feed.recommendations.discovery,
        R.string.radio_favorites to feed.favorites
    ).filter { it.second.isNotEmpty() }
    homeSection(R.string.radio_stations, choices.isNotEmpty()) {
        val stations = choices.mapIndexed { index, (label, tracks) ->
            Station(stringResource(label), tracks, tracks.first().cover(), stationColor(index))
        }
        StationShelf(stations) { actions.tune(it) }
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
            station.art?.let { Artwork(it, Modifier.matchParentSize().graphicsLayer { alpha = .58f },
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
private fun StationShelf(stations: List<Station>, onPlay: (Station) -> Unit) {
    CardShelf { width ->
        items(stations, key = { it.title + it.tracks.firstOrNull()?.mediaId.orEmpty() }) { station ->
            StationCard(station, Modifier.width(width)) { onPlay(station) }
        }
    }
}

@Composable
private fun StationCard(station: Station, modifier: Modifier, onPlay: () -> Unit) {
    Column(modifier.musicTap(onClick = onPlay)) {
        StationArtwork(station, Modifier.fillMaxWidth().aspectRatio(1f))
        CardCaption(
            if (station.artist) stringResource(R.string.radio_artist, station.title) else station.title,
            pluralStringResource(R.plurals.songs, station.tracks.size, station.tracks.size)
        )
    }
}

@Composable
private fun StationArtwork(station: Station, modifier: Modifier = Modifier) {
    Box(modifier.clip(GridCoverShape)) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(Brush.linearGradient(listOf(station.accent, Color(0xff15112e)), Offset.Zero,
                Offset(size.width * .15f, size.height * 1.25f)))
            station.mood?.let { drawMood(it, station.accent) }
        }
        station.art?.let { Artwork(it, Modifier.matchParentSize(), fallback = R.drawable.ic_default_cover_artist) }
        if (station.mood == null) {
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                .55f to Color.Transparent, 1f to Color.Black.copy(.28f))))
            Box(
                Modifier.align(Alignment.BottomEnd).padding(8.dp).size(30.dp)
                    .background(Color.Black.copy(.52f), CircleShape),
                Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_radio), null, Modifier.size(17.dp), tint = Color.White)
            }
        }
    }
}

// A song can match several moods. Give the stations their own artwork
// instead of repeating the same first album across the row.
private fun Mood.accent() = when (this) {
    Mood.ENERGY -> Color(0xffff5429)
    Mood.WORKOUT -> Color(0xff00b790)
    Mood.HAPPY -> Color(0xffffb000)
    Mood.CHILL -> Color(0xff14bada)
    Mood.RELAX -> Color(0xff63c4aa)
    Mood.FOCUS -> Color(0xff5367ee)
    Mood.SLEEP -> Color(0xff5542a8)
    Mood.LATE_NIGHT -> Color(0xff7939b1)
    Mood.SAD -> Color(0xff3884d9)
    Mood.ROMANCE -> Color(0xffe93b75)
}

private fun DrawScope.drawMood(mood: Mood, accent: Color) {
    val side = size.minDimension
    val highlight = when (mood) {
        Mood.ENERGY, Mood.HAPPY -> Color(0xffffed8b)
        Mood.WORKOUT, Mood.RELAX -> Color(0xffd8ff88)
        else -> Color.White
    }
    val ink = Brush.verticalGradient(listOf(highlight, accent), 0f, side)
    when (mood) {
        Mood.ENERGY, Mood.HAPPY -> {
            val rays = if (mood == Mood.ENERGY) 6 else 9
            repeat(rays) { i ->
                rotate(i * 180f / rays) {
                    drawRect(ink, Offset(side * .426f, 0f), Size(side * .148f, side))
                }
            }
            drawCircle(highlight, side * .21f)
        }
        Mood.WORKOUT, Mood.CHILL, Mood.RELAX -> {
            val path = Path()
            val rise = if (mood == Mood.WORKOUT) side * .32f else side * .13f
            repeat(3) { i ->
                val y = side * (.1f + .31f * i)
                path.moveTo(0f, y + rise)
                path.lineTo(center.x, y)
                path.lineTo(side, y + rise)
                path.lineTo(side, y + rise + .16f * side)
                path.lineTo(center.x, y + .16f * side)
                path.lineTo(0f, y + rise + .16f * side)
                path.close()
            }
            drawPath(path, ink)
        }
        else -> {
            val rings = if (mood == Mood.FOCUS) 4 else 2
            repeat(rings) { i ->
                val radius = side * (.47f - i * .112f)
                rotate(i * 180f) {
                    drawCircle(Brush.verticalGradient(listOf(highlight, accent),
                        center.y - radius, center.y + radius), radius)
                }
            }
        }
    }
}

private fun stationColor(seed: Int) = listOf(Color(0xff7c45c7), Color(0xffd84b72), Color(0xff297f8e), Color(0xffd18335), Color(0xff387654))[seed.mod(5)]
