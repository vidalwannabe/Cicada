package com.vidalwannabe.cicada.ui.compose.library

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.core.recommendation.Mix
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.coverModel
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.cards.AlbumPortrait
import com.vidalwannabe.cicada.designsystem.components.cards.MixPortrait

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
        AlbumPortrait(album.coverModel(), width, album.label(),
            album.artist ?: stringResource(R.string.unknown_artist),
            album.songList.firstOrNull()?.mediaMetadata?.releaseYear?.takeIf { it > 0 })
        AlbumMenu(album, menu) { menu = false }
    }
}

@Composable
internal fun LibraryActions.MixCard(mix: PersonalMix<MediaItem>, width: Dp) {
    val artists = remember(mix.tracks) {
        mix.tracks.asSequence().mapNotNull { it.mediaMetadata.artist?.toString() }.distinct().take(6).joinToString(", ")
    }
    val title = stringResource(mix.title)
    MixPortrait(width, title, mix.base, mix.artwork, artists) {
        playback.playAll(mix.tracks, shuffle = false)
    }
}
