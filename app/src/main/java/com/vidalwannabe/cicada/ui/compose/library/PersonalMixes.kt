package com.vidalwannabe.cicada.ui.compose.library

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.vidalwannabe.cicada.ui.compose.coverBlur
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.core.recommendation.Mix
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.Artwork
import com.vidalwannabe.cicada.ui.compose.musicTap
import com.vidalwannabe.cicada.ui.compose.coverModel

internal data class PersonalMix<T>(val title: Int, val tracks: List<T>, val base: Color, @DrawableRes val artwork: Int)

internal fun personalMixes(feed: HomeFeed): List<PersonalMix<MediaItem>> {
    val ranked = feed.recommendations.mixes
    return personalMixes(
        ranked[Mix.ROTATION] ?: feed.heavyRotation,
        ranked[Mix.FAVORITES] ?: feed.favorites,
        ranked[Mix.NEW_MUSIC] ?: feed.recentlyAdded.asSequence().flatMap { it.songList }.take(30).toList(),
        feed.remote?.mixes.orEmpty(), ranked
    )
}

internal fun <T> personalMixes(
    rotation: List<T>, favorites: List<T>, newMusic: List<T>,
    playlists: Map<String, List<T>>, ranked: Map<Mix, List<T>> = emptyMap()
) = listOf(
    PersonalMix(R.string.mix_rotation, rotation, Color(0xffcf5d0a), R.drawable.mix_rotation),
    PersonalMix(R.string.mix_favorites, favorites, Color(0xff5922d6), R.drawable.mix_favorites),
    PersonalMix(R.string.mix_new, newMusic, Color(0xffbd104b), R.drawable.mix_new),
    PersonalMix(R.string.mix_discover, ranked[Mix.DISCOVERY].orEmpty(), Color(0xff0564bc), R.drawable.mix_discover),
    PersonalMix(R.string.mix_deep_cuts, ranked[Mix.DEEP_CUTS].orEmpty(), Color(0xff2e1860), R.drawable.mix_deep_cuts),
    PersonalMix(R.string.mix_chill, ranked[Mix.CHILL].orEmpty(), Color(0xff268892), R.drawable.mix_chill),
    PersonalMix(R.string.mix_energy, ranked[Mix.ENERGY].orEmpty(), Color(0xffd53513), R.drawable.mix_energy),
    PersonalMix(R.string.mix_throwback, ranked[Mix.THROWBACK].orEmpty(), Color(0xffae2443), R.drawable.mix_throwback),
    PersonalMix(R.string.mix_morning, ranked[Mix.MORNING].orEmpty(), Color(0xffbe601b), R.drawable.mix_morning),
    PersonalMix(R.string.mix_late_night, ranked[Mix.LATE_NIGHT].orEmpty(), Color(0xff241553), R.drawable.mix_late_night),
    PersonalMix(R.string.lb_daily, playlists["daily-jams"].orEmpty(), Color(0xffcf5d0a), R.drawable.mix_daily),
    PersonalMix(R.string.lb_weekly, playlists["weekly-jams"].orEmpty(), Color(0xff5922d6), R.drawable.mix_weekly),
    PersonalMix(R.string.lb_explore, playlists["weekly-exploration"].orEmpty(), Color(0xff034592), R.drawable.mix_explore)
).filter { it.tracks.isNotEmpty() }

@Composable
internal fun PickLabel(label: Int) {
    Text(stringResource(label), Modifier.padding(bottom = 6.dp), fontSize = 15.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun LibraryActions.PickCard(album: Store.Album, width: Dp, label: Int) {
    var menu by remember(album) { mutableStateOf(false) }
    Column(Modifier.width(width).musicTap(onLongClick = { menu = true }, onClick = { open(album.route()) })) {
        PickLabel(label)
        Column(Modifier.fillMaxWidth().border(.5.dp, MaterialTheme.colorScheme.onSurface.copy(.14f), RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))) {
            Artwork(album.coverModel(), Modifier.fillMaxWidth().aspectRatio(1f))
            Box(Modifier.fillMaxWidth().heightIn(min = width / 3).clip(androidx.compose.ui.graphics.RectangleShape), contentAlignment = Alignment.Center) {
                Artwork(album.coverModel(), Modifier.matchParentSize().graphicsLayer {
                    scaleX = 1.25f
                    scaleY = 1.25f
                }.coverBlur(39.dp), colorFilter = remember {
                    ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1.4f) })
                })
                Box(Modifier.matchParentSize().background(Color.Black.copy(.49f)))
                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Caption(album.label(), lines = if (album.albumYear == null) 2 else 1)
                    Caption(album.artist ?: stringResource(R.string.unknown_artist), .91f)
                    album.songList.firstOrNull()?.mediaMetadata?.releaseYear?.takeIf { it > 0 }?.let {
                        Caption(it.toString(), .9f)
                    }
                }
            }
        }
        AlbumMenu(album, menu) { menu = false }
    }
}

@Composable
private fun Caption(text: String, alpha: Float = 1f, lines: Int = 1) {
    Text(text, color = Color.White.copy(alpha), textAlign = TextAlign.Center, fontSize = 14.sp,
        lineHeight = 17.sp, maxLines = lines, overflow = TextOverflow.Ellipsis)
}

@Composable
internal fun LibraryActions.MixCard(mix: PersonalMix<MediaItem>, width: Dp) {
    val artists = remember(mix.tracks) {
        mix.tracks.asSequence().mapNotNull { it.mediaMetadata.artist?.toString() }.distinct().take(6).joinToString(", ")
    }
    val title = stringResource(mix.title)
    val typeSize = with(LocalDensity.current) { (width * (if (title.length > 16) .127f else .14f)).toSp() }
    Column(Modifier.width(width).clip(RoundedCornerShape(12.dp)).background(mix.base)
        .musicTap { playback.playAll(mix.tracks, shuffle = false) }) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
            Image(painterResource(mix.artwork), null, Modifier.matchParentSize())
            Column(Modifier.padding(width * .09f)) {
                Text(stringResource(R.string.app_name), color = Color.White, fontWeight = FontWeight.SemiBold,
                    fontSize = typeSize * .5f, lineHeight = typeSize * .6f)
                Spacer(Modifier.height(width * .065f))
                val prefix = listOf("Mix de ", "Mix da ", "Mix ").firstOrNull { title.startsWith(it) }
                val suffix = if (title.endsWith(" Mix")) " Mix" else ""
                if (prefix != null) MixLine(prefix.trim(), typeSize, FontWeight.Normal)
                val headline = title.removePrefix(prefix.orEmpty()).removeSuffix(suffix)
                MixLine(if (prefix == null && suffix.isEmpty()) headline.replaceFirst(" ", "\n") else headline,
                    typeSize, FontWeight.Bold)
                if (suffix.isNotEmpty()) MixLine(suffix.trim(), typeSize, FontWeight.Normal)
            }
        }
        Box(Modifier.fillMaxWidth().background(Color.Black.copy(.27f))
            .heightIn(min = width / 3).padding(horizontal = 12.dp, vertical = 9.dp), Alignment.Center) {
            Caption(artists.ifBlank { stringResource(R.string.unknown_artist) }, lines = 3)
        }
    }
}

@Composable
private fun MixLine(text: String, size: androidx.compose.ui.unit.TextUnit, weight: FontWeight) {
    Text(text, color = Color.White, fontWeight = weight, fontSize = size, lineHeight = size,
        letterSpacing = size * -.03f, maxLines = 3, overflow = TextOverflow.Ellipsis)
}
