package com.vidalwannabe.cicada.ui.compose.player

import android.view.WindowManager
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import kotlinx.coroutines.delay
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.CicadaMotion
import com.vidalwannabe.cicada.logic.utils.DatabaseUtils
import com.vidalwannabe.cicada.ui.MainActivity
import com.vidalwannabe.cicada.ui.compose.*
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp
import androidx.compose.animation.core.spring
import androidx.compose.animation.AnimatedVisibility

@Composable
internal fun FullPlayer(
    activity: MainActivity, player: MediaController, item: MediaItem,
    playing: Boolean, panel: Panel, setPanel: (Panel) -> Unit,
    minimize: () -> Unit, trackAction: (MediaItem) -> Unit, artistAction: (String) -> Unit,
    modifier: Modifier,
    backdrop: com.vidalwannabe.cicada.ui.components.background.BlendArtwork?,
    onRemoved: (QueueRemoval) -> Unit,
    floatingArtwork: Boolean, onArtworkFrame: (LayoutCoordinates, () -> Float) -> Unit
) {
    val session = activity.playerSessionListener
    val focus = remember { FocusRequester() }
    var scrub by remember(item) { mutableStateOf(false) }
    var shrink by remember(item) { mutableStateOf(false) }
    LaunchedEffect(scrub) {
        if (scrub) delay(CicadaMotion.SCRUB_HOLD_MS)
        shrink = scrub
    }
    var timerPicker by rememberSaveable { mutableStateOf<Int?>(null) }
    timerPicker?.let { TimerDialog(player, it) { timerPicker = null } }
    var touching by remember { mutableStateOf(false) }
    var hideControls by remember { mutableStateOf(false) }
    LaunchedEffect(touching, panel, scrub, playing, session.lyrics, timerPicker, item.mediaId) {
        hideControls = false
        if (panel == Panel.Lyrics && !touching && !scrub && playing && activity.resources.configuration.orientation !=
            android.content.res.Configuration.ORIENTATION_LANDSCAPE && session.lyrics.isNotEmpty() && timerPicker == null) {
            delay(5_000)
            hideControls = true
        }
    }
    DisposableEffect(activity, panel, playing) {
        val keepScreenOn = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        val wasKeptOn = activity.window.attributes.flags and keepScreenOn != 0
        if (panel == Panel.Lyrics && playing && !wasKeptOn) activity.window.addFlags(keepScreenOn)
        onDispose {
            if (panel == Panel.Lyrics && playing && !wasKeptOn) activity.window.clearFlags(keepScreenOn)
        }
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
    BoxWithConstraints(
        modifier.focusRequester(focus).onKeyEvent {
            if (it.type != KeyEventType.KeyDown) return@onKeyEvent false
            when (it.key) {
                Key.Spacebar -> activity.playback.togglePlayback()
                Key.DirectionLeft -> player.seekToPrevious()
                Key.DirectionRight -> activity.playback.next()
                else -> return@onKeyEvent false
            }
            true
        }.focusable().pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    // A tap that restores the controls must not also seek to a lyric.
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    if (hideControls && event.changes.any { it.pressed && !it.previousPressed }) {
                        event.changes.forEach { it.consume() }
                    }
                    touching = event.changes.any { it.pressed }
                }
            }
        }
    ) {
        ArtworkBackdrop(backdrop, playing, panel != Panel.Album)
        val landscape = maxWidth > maxHeight
        val compact = landscape || maxHeight < 700.dp ||
            androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
        val controls: @Composable () -> Unit = {
            Column(Modifier.fillMaxWidth().padding(horizontal = if (compact) 24.dp else 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Progress(player, item, playing) { scrub = it }
                PlayerControls(activity, player, playing, compact, panel, setPanel) {
                    session.details.openTimer { timerPicker = it }
                }
            }
        }
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            val description = stringResource(R.string.player_minimize)
            Box(Modifier.fillMaxWidth().height(if (compact) 30.dp else 44.dp)
                .semantics { contentDescription = description }.musicTap(onClick = minimize),
                Alignment.Center) {
                Box(Modifier.size(36.dp, 5.dp).background(Color.White.copy(.39f), RoundedCornerShape(4.dp)))
            }
            val stage: @Composable () -> Unit = {
                PlayerStage(item, panel, playing, compact, shrink, floatingArtwork, onArtworkFrame,
                    restore = { setPanel(Panel.Album) },
                    header = { fraction ->
                        Crossfade(item, animationSpec = tween(180), label = "Track credits") { song ->
                            TrackHeader(activity, song, trackAction, artistAction, fraction)
                        }
                    }
                ) { current ->
                    if (current == Panel.Queue) {
                        CompositionLocalProvider(LocalPlaybackActive provides playing) {
                            Queue(activity.libraryViewModel, player, onRemoved, session.timer > 0) {
                                session.details.openTimer { timerPicker = it }
                            }
                        }
                    } else {
                        Lyrics(player, session.lyrics, playing)
                    }
                }
            }
            if (landscape) {
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { stage() }
                    Box(Modifier.weight(1f).verticalScroll(rememberScrollState())) { controls() }
                }
            } else {
                Box(Modifier.weight(1f)) { stage() }
                val fade = CicadaMotion.CONTROLS_FADE_MS.toInt()
                AnimatedVisibility(!hideControls || panel != Panel.Lyrics,
                    enter = fadeIn(tween(fade)) + androidx.compose.animation.expandVertically(tween(320, easing = MusicEase)),
                    exit = fadeOut(tween(fade)) + androidx.compose.animation.shrinkVertically(tween(400, easing = MusicEase))) {
                    controls()
                }
            }
        }
    }
}

/** The cover and credits remain mounted while changing panels. The compact and
 * full-size frames are measured in the same coordinate space as the swipe gesture. */
@Composable
private fun PlayerStage(
    item: MediaItem, panel: Panel, playing: Boolean, compact: Boolean, shrink: Boolean,
    floating: Boolean, artworkFrame: (LayoutCoordinates, () -> Float) -> Unit,
    restore: () -> Unit, header: @Composable (Float) -> Unit, body: @Composable (Panel) -> Unit
) {
    val progress by animateFloatAsState(if (panel == Panel.Album) 0f else 1f,
        tween(CicadaMotion.PANEL_TRANSITION_MS.toInt(), easing = MusicEase), label = "Artwork to header")
    val scale by animateFloatAsState(when {
        panel != Panel.Album -> 1f
        !playing -> CicadaMotion.ARTWORK_PAUSED_SCALE
        shrink -> CicadaMotion.ARTWORK_SCRUB_SCALE
        else -> 1f
    }, spring(dampingRatio = .77f, stiffness = 165f), label = "Artwork breathing")
    BoxWithConstraints(Modifier.fillMaxSize().clipToBounds()) {
        val side = if (compact) 24.dp else 32.dp
        val density = androidx.compose.ui.platform.LocalDensity.current
        val headerHeight = with(density) { maxOf(54.dp, 48.sp.toDp() + 4.dp) }
        val small = maxOf(if (compact) 49.dp else 72.dp, with(density) { 38.sp.toDp() + 2.dp })
        val bottom = maxOf(if (compact) 68.dp else 86.dp, headerHeight + 12.dp)
        val large = minOf(maxWidth - 48.dp, maxHeight - bottom, 550.dp).coerceAtLeast(1.dp)
        val width = lerp(large, small, progress)
        val x = lerp((maxWidth - large) / 2, side, progress)
        val y = lerp((maxHeight - large - bottom).coerceAtLeast(0.dp) * .34f, 0.dp, progress)
        val shape = RoundedCornerShape(lerp(10.dp, 6.dp, progress))
        // Preserve the outgoing panel through its exit, even if the destination is the album.
        var previous by remember { mutableStateOf(panel) }
        if (panel != Panel.Album) SideEffect { previous = panel }
        val page = if (panel == Panel.Album) previous else panel
        if (progress > 0f && page != Panel.Album) {
            Crossfade(page, Modifier.fillMaxSize().padding(top = small + if (compact) 6.dp else 14.dp)
                .graphicsLayer {
                    alpha = (progress * 1.7f - .7f).coerceIn(0f, 1f)
                    translationY = (1f - progress) * 38.dp.toPx()
                }, tween(225), label = "Lyrics and queue") { body(it) }
        }
        val hit = if (panel == Panel.Album) Modifier else Modifier.musicTap(onClick = restore)
        Box(Modifier.offset(x, y).size(width).onGloballyPositioned { artworkFrame(it) { scale } }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (floating) 0f else 1f
            }.then(hit).shadow(if (panel == Panel.Album) 18.dp else 4.dp, shape).clip(shape)) {
            Crossfade(item.cover(), Modifier.fillMaxSize(), tween(260), label = "Current song") { cover ->
                Artwork(cover, Modifier.fillMaxSize(), stringResource(if (panel == Panel.Album)
                    R.string.dialog_album else R.string.player_tap_cover))
            }
        }
        val headerY = lerp(maxHeight - bottom / 2 - headerHeight / 2, (small - headerHeight) / 2, progress)
        Box(Modifier.fillMaxWidth().offset(y = headerY).height(headerHeight)
            .padding(start = side + (small + 12.dp) * progress, end = side - 7.dp), Alignment.CenterStart) {
            header(progress)
        }
    }
}

@Composable
private fun TrackHeader(
    activity: MainActivity,
    item: MediaItem,
    action: (MediaItem) -> Unit,
    artistAction: (String) -> Unit,
    fraction: Float
) {
    val library = activity.libraryViewModel
    val artists = library.trackArtistCredits(library.indexedTrack(item.mediaId) ?: item)
    val unknownArtist = stringResource(R.string.unknown_artist)
    val playlists = library.privatePlaylistList.observeValue()
    val id = item.mediaId.toLongOrNull()
    val saved = remember(playlists, id) { id != null && DatabaseUtils.isFavourite(id, library) }
    var favorite by remember(id, saved) { mutableStateOf(saved) }
    val textSize = lerp(20f, 16f, fraction).sp
    val textLine = lerp(24f, 19f, fraction).sp
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(item.mediaMetadata.title?.toString().orEmpty(), Modifier.basicMarquee(),
                primary, textSize, lineHeight = textLine, fontWeight = FontWeight.SemiBold, letterSpacing = (-.45).sp, maxLines = 1)
            key(item.mediaId) {
                val openArtist by rememberUpdatedState(artistAction)
                val credits = remember(artists, unknownArtist) {
                    buildAnnotatedString {
                        if (artists.isEmpty()) append(unknownArtist)
                        artists.forEachIndexed { index, artist ->
                            if (index > 0) append(", ")
                            if (artist.indexed) {
                                withLink(LinkAnnotation.Clickable(artist.name) { openArtist(artist.name) }) {
                                    append(artist.name)
                                }
                            } else {
                                append(artist.name)
                            }
                        }
                    }
                }
                Text(credits, Modifier.clipToBounds().horizontalScroll(rememberScrollState()),
                    secondary, textSize, lineHeight = textLine, letterSpacing = (-.45).sp, softWrap = false, maxLines = 1)
            }
        }
        PlayerButton(
            if (favorite) R.drawable.ic_star_filled else R.drawable.ic_star,
            if (favorite) R.string.home_remove_favorite_track else R.string.home_add_favorite_track,
            20.dp, Modifier.size(44.dp), checked = favorite, circle = true, enabled = id != null
        ) {
            if (id != null) {
                favorite = !favorite
                library.setFavorite(id, favorite, activity.applicationContext)
            }
        }
        PlayerButton(R.drawable.ic_ellipsis, R.string.player_more, 19.dp,
            Modifier.size(44.dp).trackMenuAnchor(item), circle = true) { action(item) }
    }
}
