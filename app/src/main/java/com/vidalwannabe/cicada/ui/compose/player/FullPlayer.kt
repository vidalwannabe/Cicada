package com.vidalwannabe.cicada.ui.compose.player

import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.DatabaseUtils
import com.vidalwannabe.cicada.ui.MainActivity
import com.vidalwannabe.cicada.ui.compose.*
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import com.vidalwannabe.cicada.designsystem.motion.PlayerMotion
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.indicators.LocalPlaybackActive
import com.vidalwannabe.cicada.designsystem.components.player.PlayerLayout
import com.vidalwannabe.cicada.designsystem.components.player.playerPrimary
import com.vidalwannabe.cicada.designsystem.components.player.playerSecondary
import com.vidalwannabe.cicada.designsystem.components.player.PlayerButton
import com.vidalwannabe.cicada.designsystem.components.artwork.Artwork
import com.vidalwannabe.cicada.designsystem.components.text.FadingMarqueeText
import com.vidalwannabe.cicada.designsystem.components.text.fadingScrollEdges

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
        if (scrub) delay(PlayerMotion.SCRUB_HOLD_MS)
        shrink = scrub
    }
    var timerPicker by rememberSaveable { mutableStateOf<Int?>(null) }
    timerPicker?.let { TimerDialog(player, it) { timerPicker = null } }
    var touching by remember { mutableStateOf(false) }
    var hideControls by remember { mutableStateOf(false) }
    var lyricWake by remember { mutableIntStateOf(0) }
    LaunchedEffect(lyricWake, touching, panel, scrub, playing, session.lyrics, timerPicker, item.mediaId) {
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
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val pressed = event.changes.any { it.pressed }
                    if (!hideControls || !pressed) touching = pressed
                }
            }
        }
    ) {
        ArtworkBackdrop(backdrop, playing, panel != Panel.Album)
        val landscape = maxWidth > maxHeight
        val compact = landscape || maxHeight < PlayerLayout.compactHeight ||
            androidx.compose.ui.platform.LocalDensity.current.fontScale > PlayerLayout.COMPACT_FONT_SCALE
        val controls: @Composable () -> Unit = {
            Column(Modifier.fillMaxWidth().padding(horizontal = PlayerLayout.inset(compact)),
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
                    header = { fraction, inset ->
                        Crossfade(item, animationSpec = PlayerMotion.credits, label = "Track credits") { song ->
                            TrackHeader(activity, song, trackAction, artistAction, fraction, inset)
                        }
                    }
                ) { current ->
                    if (current == Panel.Queue) {
                        CompositionLocalProvider(LocalPlaybackActive provides playing) {
                            Queue(activity.libraryViewModel, player, onRemoved, session.timer > 0, compact) {
                                session.details.openTimer { timerPicker = it }
                            }
                        }
                    } else {
                        Lyrics(player, session.lyrics, playing) {
                            // Restart the timer even if down and up arrive in the same frame.
                            if (hideControls) {
                                touching = true
                                lyricWake++
                            }
                            hideControls
                        }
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
                AnimatedVisibility(!hideControls || panel != Panel.Lyrics,
                    enter = fadeIn(PlayerMotion.controlsTint) + androidx.compose.animation.expandVertically(PlayerMotion.showControls),
                    exit = fadeOut(PlayerMotion.controlsTint) + androidx.compose.animation.shrinkVertically(PlayerMotion.hideControls)) {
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
    restore: () -> Unit, header: @Composable (State<Float>, Dp) -> Unit, body: @Composable (Panel) -> Unit
) {
    val progress = animateFloatAsState(if (panel == Panel.Album) 0f else 1f,
        PlayerMotion.panel, label = "Artwork to header")
    val scale = animateFloatAsState(when {
        panel != Panel.Album -> 1f
        !playing -> PlayerMotion.PAUSED_SCALE
        shrink -> PlayerMotion.SCRUB_SCALE
        else -> 1f
    }, PlayerMotion.artworkScale, label = "Artwork breathing")
    BoxWithConstraints(Modifier.fillMaxSize().clipToBounds()) {
        val side = PlayerLayout.inset(compact)
        val density = androidx.compose.ui.platform.LocalDensity.current
        val headerHeight = with(density) { maxOf(54.dp, 48.sp.toDp() + 4.dp) }
        val small = maxOf(if (compact) 49.dp else 72.dp, with(density) { 38.sp.toDp() + 2.dp })
        val bottom = maxOf(if (compact) 68.dp else 86.dp, headerHeight + 12.dp)
        val large = minOf(maxWidth - 48.dp, maxHeight - bottom, PlayerLayout.maxCover).coerceAtLeast(1.dp)
        // The decoded cover and its measured size stay fixed while the title and controls
        // move. Both the panel transition and the floating mini player use the same scale.
        val coverScale = remember(large, small, progress, scale) {
            { lerp(1f, small / large, progress.value) * scale.value }
        }
        val centerX = (maxWidth - large) / 2
        val centerY = (maxHeight - large - bottom).coerceAtLeast(0.dp) * .34f
        val compactOffset = (small - large) / 2
        // Preserve the outgoing panel through its exit, even if the destination is the album.
        var previous by remember { mutableStateOf(panel) }
        if (panel != Panel.Album) SideEffect { previous = panel }
        val page = if (panel == Panel.Album) previous else panel
        val showBody by remember { derivedStateOf { progress.value > 0f } }
        if (showBody && page != Panel.Album) {
            Crossfade(page, Modifier.fillMaxSize().padding(top = small + if (compact) 6.dp else 14.dp)
                .graphicsLayer {
                    alpha = (progress.value * 1.7f - .7f).coerceIn(0f, 1f)
                    translationY = (1f - progress.value) * 38.dp.toPx()
                }, PlayerMotion.panelFade, label = "Lyrics and queue") { body(it) }
        }
        val hit = if (panel == Panel.Album) Modifier else Modifier.musicTap(onClick = restore)
        Box(Modifier.offset {
                val t = progress.value
                IntOffset(lerp(centerX, side + compactOffset, t).roundToPx(),
                    lerp(centerY, compactOffset, t).roundToPx())
            }.size(large).onGloballyPositioned { artworkFrame(it, coverScale) }
            .graphicsLayer {
                val t = progress.value
                val ratio = coverScale()
                scaleX = ratio
                scaleY = ratio
                shape = RoundedCornerShape(lerp(PlayerLayout.coverRadius, PlayerLayout.headerCoverRadius, t) / ratio)
                shadowElevation = lerp(PlayerLayout.coverShadow, PlayerLayout.headerCoverShadow, t).toPx() / ratio
                clip = true
                alpha = if (floating) 0f else 1f
            }.then(hit)) {
            Crossfade(item.cover(), Modifier.fillMaxSize(), PlayerMotion.artwork, label = "Current song") { cover ->
                Artwork(cover, Modifier.fillMaxSize(), stringResource(if (panel == Panel.Album)
                    R.string.dialog_album else R.string.player_tap_cover))
            }
        }
        val headerY = maxHeight - (bottom + headerHeight) / 2
        Box(Modifier.fillMaxWidth().offset {
            IntOffset(0, lerp(headerY, (small - headerHeight) / 2, progress.value).roundToPx())
        }.height(headerHeight).padding(start = side, end = side - 7.dp), Alignment.CenterStart) {
            header(progress, small + 12.dp)
        }
    }
}

@Composable
private fun TrackHeader(
    activity: MainActivity,
    item: MediaItem,
    action: (MediaItem) -> Unit,
    artistAction: (String) -> Unit,
    fraction: State<Float>,
    compactInset: Dp
) {
    val library = activity.libraryViewModel
    val artists = library.trackArtistCredits(library.indexedTrack(item.mediaId) ?: item)
    val unknownArtist = stringResource(R.string.unknown_artist)
    val playlists = library.privatePlaylistList.observeValue()
    val id = item.mediaId.toLongOrNull()
    val saved = remember(playlists, id) { id != null && DatabaseUtils.isFavourite(id, library) }
    var favorite by remember(id, saved) { mutableStateOf(saved) }
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).layout { measurable, bounds ->
            val t = fraction.value
            val ratio = lerp(1f, .8f, t)
            val x = (compactInset * t).roundToPx().coerceAtMost(bounds.maxWidth)
            val width = ((bounds.maxWidth - x) / ratio).roundToInt()
            val text = measurable.measure(bounds.copy(minWidth = width, maxWidth = width))
            layout(bounds.maxWidth, text.height) {
                text.placeRelativeWithLayer(x, 0) {
                    transformOrigin = TransformOrigin(if (layoutDirection == LayoutDirection.Ltr) 0f else 1f, .5f)
                    scaleX = ratio
                    scaleY = ratio
                }
            }
        }) {
            FadingMarqueeText(
                item.mediaMetadata.title?.toString().orEmpty(),
                color = playerPrimary, fontSize = 20.sp, lineHeight = 24.sp,
                fontWeight = FontWeight.SemiBold, letterSpacing = (-.45).sp
            )
            key(item.mediaId) {
                val openArtist by rememberUpdatedState(artistAction)
                val artistScroll = rememberScrollState()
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
                Text(credits, Modifier.fadingScrollEdges(artistScroll).clipToBounds().horizontalScroll(artistScroll),
                    playerSecondary, 20.sp, lineHeight = 24.sp, letterSpacing = (-.45).sp, softWrap = false, maxLines = 1)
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
