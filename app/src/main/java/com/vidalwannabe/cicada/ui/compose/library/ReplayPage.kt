package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.core.recommendation.Replay
import com.vidalwannabe.cicada.ui.compose.*
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Replay.key get() = year * 100 + (month ?: 0)
private fun Replay.label() = if (month == null) year.toString() else
    YearMonth.of(year, month).format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))

@Composable
internal fun LibraryActions.ReplayCard(replay: Replay, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(horizontal = PageMargin).clip(RoundedCornerShape(14.dp))
        .background(Brush.linearGradient(listOf(Color(0xff25134f), Color(0xff973991), Color(0xffe84957))))
        .musicTap(onClick = onClick)) {
        replay.topTracks.firstOrNull()?.let {
            Artwork(it.cover(), Modifier.matchParentSize(), colorFilter = androidx.compose.ui.graphics.ColorFilter
                .tint(Color(0xff994179), androidx.compose.ui.graphics.BlendMode.Multiply))
        }
        Column(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Color(0xee170b30), Color(0x4a201233))))
            .padding(20.dp)) {
            Text(stringResource(if (replay.month == null) R.string.replay_year else R.string.replay_month),
                color = Color.White, style = musicTypography.titleSmall)
            Text(replay.label(), color = Color.White, fontWeight = FontWeight.Bold,
                fontSize = 38.sp, lineHeight = 43.sp, letterSpacing = (-1).sp)
            val minutes = (replay.millis / 60_000).coerceAtLeast(1).toInt()
            Text(stringResource(R.string.duration_minutes, minutes) + " · " +
                stringResource(R.string.replay_plays) + " " + replay.plays, Modifier.padding(top = 28.dp),
                color = Color.White, style = musicTypography.bodyLarge)
        }
    }
}

@Composable
internal fun LibraryActions.ReplayPage(back: () -> Unit) {
    val periods = LocalRecommendations.current.replays
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val replay = periods.find { it.key == selected } ?: periods.firstOrNull()
    LibraryPage(stringResource(R.string.replay_title), back) {
        if (replay == null) {
            MusicEmpty(R.drawable.ic_calendar, stringResource(R.string.replay_title),
                Modifier.padding(bottom = LocalPlayerInset.current), stringResource(R.string.replay_empty))
            return@LibraryPage
        }
        LazyColumn(contentPadding = PaddingValues(bottom = LocalPlayerInset.current + 16.dp)) {
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = PageMargin), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(periods, key = { it.key }) { period ->
                        FilterChip(period.key == replay.key, { selected = period.key }, label = { Text(period.label()) })
                    }
                }
                ReplayCard(replay) { if (replay.topTracks.isNotEmpty()) playback.playAll(replay.topTracks, false) }
                Column(Modifier.padding(horizontal = PageMargin, vertical = 10.dp)) {
                    DetailField(R.string.replay_days, replay.activeDays.toString())
                    DetailField(R.string.replay_time, android.text.format.DateUtils.formatElapsedTime(replay.millis / 1000))
                }
            }
            homeSection(R.string.home_top_songs, replay.topTracks.isNotEmpty()) { TrackShelf(replay.topTracks) }
            listOf(R.string.lb_artists to replay.topArtists, R.string.lb_albums to replay.topAlbums,
                R.string.replay_genres to replay.topGenres).forEach { (title, names) ->
                homeSection(title, names.isNotEmpty()) {
                    Column(Modifier.padding(horizontal = PageMargin)) {
                        names.forEachIndexed { index, name ->
                            Row(Modifier.padding(vertical = 9.dp)) {
                                Text((index + 1).toString(), Modifier.width(34.dp), color = MaterialTheme.colorScheme.primary)
                                Text(name, style = musicTypography.bodyLarge)
                            }
                            DividerLine()
                        }
                    }
                }
            }
        }
    }
}
