package org.akanework.gramophone.ui.compose.library

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.utils.MediaStoreUtils as Store
import org.akanework.gramophone.ui.compose.Artwork

internal data class PersonalMix<T>(val title: Int, val tracks: List<T>, val base: Color, val glow: Color)

internal fun personalMixes(feed: HomeFeed) = personalMixes(
    feed.heavyRotation, feed.favorites,
    feed.recentlyAdded.asSequence().flatMap { it.songList }.take(30).toList(),
    feed.remote?.mixes.orEmpty(), feed.remote?.picks.orEmpty()
)

internal fun <T> personalMixes(
    rotation: List<T>, favorites: List<T>, newMusic: List<T>,
    playlists: Map<String, List<T>>, picks: List<T>
) = listOf(
    PersonalMix(R.string.mix_rotation, rotation, Color(0xffdf3800), Color(0xffffd332)),
    PersonalMix(R.string.mix_favorites, favorites, Color(0xff5922d6), Color(0xffed52fa)),
    PersonalMix(R.string.mix_new, newMusic, Color(0xffbd104b), Color(0xffff8053)),
    PersonalMix(R.string.lb_daily, playlists["daily-jams"].orEmpty(), Color(0xffdf3800), Color(0xffffd332)),
    PersonalMix(R.string.lb_weekly, playlists["weekly-jams"].orEmpty(), Color(0xff5922d6), Color(0xffed52fa)),
    PersonalMix(R.string.lb_explore, playlists["weekly-exploration"].orEmpty(), Color(0xff034592), Color(0xff13e3bf)),
    PersonalMix(R.string.lb_songs, picks, Color(0xffbd104b), Color(0xffff8053))
).filter { it.tracks.isNotEmpty() }

@Composable
internal fun PickLabel(label: Int) {
    Text(stringResource(label), Modifier.padding(bottom = 6.dp), fontSize = 15.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun LibraryActions.PickCard(album: Store.Album, width: Dp, replay: Boolean) {
    val cover = album.cover ?: album.songList.firstOrNull()?.mediaMetadata?.artworkUri
    Column(Modifier.width(width).clickable { open(album.route()) }) {
        PickLabel(if (replay) R.string.listen_again else R.string.home_album_pick)
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))) {
            Artwork(cover, Modifier.fillMaxWidth().aspectRatio(1f))
            Box(Modifier.fillMaxWidth().heightIn(min = width / 3), contentAlignment = Alignment.Center) {
                Artwork(cover, Modifier.matchParentSize().blur(24.dp))
                Box(Modifier.matchParentSize().background(Color.Black.copy(.52f)))
                Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Caption(album.label())
                    Caption(album.artist ?: stringResource(R.string.unknown_artist), .78f)
                    album.songList.firstOrNull()?.mediaMetadata?.releaseYear?.takeIf { it > 0 }?.let {
                        Caption(it.toString(), .78f)
                    }
                }
            }
        }
    }
}

@Composable
private fun Caption(text: String, alpha: Float = 1f, lines: Int = 1) {
    Text(text, color = Color.White.copy(alpha), textAlign = TextAlign.Center, fontSize = 14.sp,
        lineHeight = 17.sp, maxLines = lines, overflow = TextOverflow.Ellipsis)
}

@Composable
internal fun LibraryActions.MixCard(mix: PersonalMix<MediaItem>, width: Dp) {
    val artists = mix.tracks.mapNotNull { it.mediaMetadata.artist?.toString() }.distinct().take(6)
    Box(Modifier.width(width).heightIn(min = width * 1.33f).clip(RoundedCornerShape(12.dp))
        .background(mix.base).clickable { playback.playFrom(mix.tracks, 0) }) {
        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            for (i in 0..3) {
                val center = Offset(w * (i % 2), h * (i * .32f - .06f))
                drawRect(Brush.radialGradient(
                    0f to mix.base, .45f to mix.glow, .7f to mix.glow.copy(.48f),
                    1f to Color.Transparent, center = center, radius = w * .76f
                ))
            }
        }
        Column(Modifier.padding(18.dp)) {
            Text("Cicada", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(stringResource(mix.title), Modifier.padding(top = 14.dp, bottom = width / 3),
                color = Color.White, fontWeight = FontWeight.Bold, fontSize = 35.sp,
                lineHeight = 34.sp, letterSpacing = (-1).sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
        }
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.Black.copy(.30f))
            .heightIn(min = width / 3).padding(10.dp), contentAlignment = Alignment.Center) {
            Caption(artists.joinToString(", ").ifBlank { stringResource(R.string.unknown_artist) }, lines = 3)
        }
    }
}
