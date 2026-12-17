package org.akanework.gramophone.ui.compose.player

import android.view.HapticFeedbackConstants
import android.view.WindowManager
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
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
import org.akanework.gramophone.R
import org.akanework.gramophone.designsystem.CicadaMotion
import org.akanework.gramophone.logic.utils.DatabaseUtils
import org.akanework.gramophone.ui.MainActivity
import org.akanework.gramophone.ui.compose.Artwork
import org.akanework.gramophone.ui.compose.indexedTrack
import org.akanework.gramophone.ui.compose.observeValue
import org.akanework.gramophone.ui.compose.trackArtistCredits
import org.akanework.gramophone.ui.compose.trackMenuAnchor

internal val primary = Color.White.copy(alpha = .92f)
internal val secondary = Color.White.copy(alpha = .76f)

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun PlayerButton(
    icon: Int, description: Int, iconSize: Dp,
    modifier: Modifier = Modifier, tint: Color = primary,
    checked: Boolean? = null,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val view = LocalView.current
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .86f else 1f, tween(if (pressed) 70 else 170), label = "Press")
    Box(modifier.size(48.dp).graphicsLayer {
        scaleX = scale
        scaleY = scale
    }.clip(CircleShape).semantics { if (checked != null) selected = checked }
        .combinedClickable(
            interactionSource = interactions, indication = LocalIndication.current,
            role = Role.Button, onLongClick = onLongClick,
            onLongClickLabel = if (onLongClick == null) null else stringResource(R.string.player_timer),
            onClick = {
                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                onClick()
            }
        ), contentAlignment = Alignment.Center
    ) {
        Crossfade(icon, animationSpec = tween(145), label = "Control") { glyph ->
            Icon(painterResource(glyph), stringResource(description),
                Modifier.size(iconSize).graphicsLayer { if (glyph == R.drawable.ic_nowplaying_more) rotationZ = 90f },
                tint)
        }
    }
}

@Composable
internal fun FullPlayer(
    activity: MainActivity, player: MediaController, item: MediaItem,
    playing: Boolean, panel: Panel, setPanel: (Panel) -> Unit,
    minimize: () -> Unit, trackAction: (MediaItem) -> Unit, artistAction: (String) -> Unit,
    modifier: Modifier,
    backdrop: org.akanework.gramophone.ui.components.background.BlendArtwork?,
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
    var lastTouch by remember { mutableIntStateOf(0) }
    var hideControls by remember { mutableStateOf(false) }
    LaunchedEffect(lastTouch, panel, scrub, playing, session.lyrics, timerPicker) {
        hideControls = false
        if (panel == Panel.Lyrics && !scrub && playing && activity.resources.configuration.orientation !=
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
                    if (event.changes.any { it.pressed && !it.previousPressed }) {
                        if (hideControls) event.changes.forEach { it.consume() }
                        lastTouch++
                    }
                }
            }
        }
    ) {
        ArtworkBackdrop(backdrop, playing, panel != Panel.Album)
        val landscape = maxWidth > maxHeight
        val compact = landscape || maxHeight < 700.dp ||
            androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
        val controls: @Composable () -> Unit = {
            val padding = when {
                landscape -> 28.dp
                compact -> 24.dp
                else -> 32.dp
            }
            Column(
                Modifier.fillMaxWidth().padding(horizontal = padding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (panel == Panel.Album) {
                    TrackHeader(activity, item, trackAction, artistAction)
                    Spacer(Modifier.height(8.dp))
                }
                Progress(player, item, playing) { scrub = it }
                val transportSize = if (compact) 62.dp else 80.dp
                Row(
                    Modifier.fillMaxWidth().height(transportSize),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayerButton(R.drawable.ic_apple_previous, R.string.player_previous, if (compact) 34.dp else 40.dp,
                        Modifier.size(transportSize), onClick = player::seekToPrevious)
                    PlayerButton(
                        if (playing) R.drawable.ic_apple_pause else R.drawable.ic_apple_play,
                        if (playing) R.string.player_pause else R.string.player_play, if (compact) 38.dp else 46.dp,
                        Modifier.size(transportSize), onClick = activity.playback::togglePlayback
                    )
                    PlayerButton(R.drawable.ic_apple_next, R.string.player_next, if (compact) 34.dp else 40.dp,
                        Modifier.size(transportSize), onClick = activity.playback::next)
                }
                if (!compact) Spacer(Modifier.height(16.dp))
                Volume()
                if (!compact) Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().padding(bottom = if (compact) 0.dp else 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val lyrics = panel == Panel.Lyrics
                    val queue = panel == Panel.Queue
                    PlayerButton(
                        if (lyrics) R.drawable.ic_nowplaying_lyricson else R.drawable.ic_nowplaying_lyrics,
                        R.string.dialog_lyrics, 31.dp, tint = if (lyrics) primary else secondary, checked = lyrics
                    ) { setPanel(if (lyrics) Panel.Album else Panel.Lyrics) }
                    PlayerButton(R.drawable.ic_timer_24dp, R.string.player_timer, 26.dp,
                        tint = if (session.timer > 0) primary else secondary, checked = session.timer > 0,
                        modifier = Modifier.background(if (session.timer > 0) Color.White.copy(.2f)
                            else Color.Transparent, CircleShape)) {
                        session.details.openTimer { timerPicker = it }
                    }
                    PlayerButton(
                        if (queue) R.drawable.ic_nowplaying_queueon else R.drawable.ic_nowplaying_queue,
                        R.string.player_queue, 31.dp, tint = if (queue) primary else secondary, checked = queue,
                        onLongClick = { session.details.openTimer { timerPicker = it } }
                    ) { setPanel(if (queue) Panel.Album else Panel.Queue) }
                }
            }
        }
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            val description = stringResource(R.string.player_minimize)
            Box(
                Modifier.fillMaxWidth().height(if (compact) 26.dp else 38.dp)
                    .clickable(onClickLabel = description, onClick = minimize)
                    .semantics { contentDescription = description }, Alignment.Center
            ) {
                Box(Modifier.size(36.dp, 5.dp).background(Color.White.copy(.42f), RoundedCornerShape(4.dp)))
            }
            val stage: @Composable () -> Unit = {
                Crossfade(panel, Modifier.fillMaxSize(),
                    animationSpec = tween(CicadaMotion.PANEL_TRANSITION_MS.toInt()), label = "Panel"
                ) { current ->
                    if (current == Panel.Album) {
                        val scale by animateFloatAsState(
                            when {
                                !playing -> CicadaMotion.ARTWORK_PAUSED_SCALE
                                shrink -> CicadaMotion.ARTWORK_SCRUB_SCALE
                                else -> 1f
                            }, tween(CicadaMotion.ARTWORK_SCALE_MS.toInt()), label = "Cover"
                        )
                        Box(Modifier.fillMaxSize().padding(horizontal = if (compact) 22.dp else 32.dp), Alignment.Center) {
                            val shape = RoundedCornerShape(10.dp)
                            Artwork(item.mediaMetadata.artworkUri,
                                Modifier.aspectRatio(1f).onGloballyPositioned { if (current == panel) onArtworkFrame(it) { scale } }
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                        alpha = if (floatingArtwork) 0f else 1f
                                    }.shadow(16.dp, shape).clip(shape), stringResource(R.string.dialog_album))
                        }
                    } else {
                        Column(Modifier.fillMaxSize()) {
                            Row(Modifier.padding(horizontal = 32.dp), verticalAlignment = Alignment.CenterVertically) {
                                Artwork(item.mediaMetadata.artworkUri, Modifier.size(if (compact) 46.dp else 56.dp)
                                    .onGloballyPositioned { if (current == panel) onArtworkFrame(it) { 1f } }
                                    .graphicsLayer { alpha = if (floatingArtwork) 0f else 1f }
                                    .clip(RoundedCornerShape(5.dp)).clickable { setPanel(Panel.Album) },
                                    stringResource(R.string.dialog_album))
                                Spacer(Modifier.width(16.dp))
                                TrackHeader(activity, item, trackAction, artistAction, compact = true)
                            }
                            if (current == Panel.Queue) Queue(player, onRemoved)
                            else {
                                Spacer(Modifier.height(12.dp))
                                Lyrics(player, session.lyrics, playing)
                            }
                        }
                    }
                }
            }
            val fadeDuration = CicadaMotion.CONTROLS_FADE_MS.toInt()
            val showControls = !hideControls || panel != Panel.Lyrics
            if (landscape) {
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { stage() }
                    Box(Modifier.weight(1f)) {
                        androidx.compose.animation.AnimatedVisibility(showControls,
                            enter = fadeIn(tween(fadeDuration)), exit = fadeOut(tween(fadeDuration))) {
                            Box(Modifier.verticalScroll(rememberScrollState())) { controls() }
                        }
                    }
                }
            } else {
                Box(Modifier.weight(1f)) { stage() }
                androidx.compose.animation.AnimatedVisibility(showControls,
                    enter = fadeIn(tween(fadeDuration)) + androidx.compose.animation.expandVertically(),
                    exit = fadeOut(tween(fadeDuration)) + androidx.compose.animation.shrinkVertically()) {
                    controls()
                }
            }
        }
    }
}

@Composable
private fun TrackHeader(
    activity: MainActivity,
    item: MediaItem,
    action: (MediaItem) -> Unit,
    artistAction: (String) -> Unit,
    compact: Boolean = false
) {
    val library = activity.libraryViewModel
    val artists = library.trackArtistCredits(library.indexedTrack(item.mediaId) ?: item)
    val unknownArtist = stringResource(R.string.unknown_artist)
    val playlists = library.privatePlaylistList.observeValue()
    val id = item.mediaId.toLongOrNull()
    val saved = remember(playlists, id) { id != null && DatabaseUtils.isFavourite(id, library) }
    var favorite by remember(id, saved) { mutableStateOf(saved) }
    val textSize = if (compact) 18.sp else 20.sp
    Row(
        Modifier.fillMaxWidth().heightIn(min = 58.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(item.mediaMetadata.title?.toString().orEmpty(), Modifier.basicMarquee(),
                primary, textSize, fontWeight = FontWeight.SemiBold, maxLines = 1)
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
                    secondary, textSize, softWrap = false, maxLines = 1)
            }
        }
        PlayerButton(
            if (favorite) R.drawable.ic_nowplaying_favorited else R.drawable.ic_nowplaying_favorite,
            if (favorite) R.string.home_remove_favorite_track else R.string.home_add_favorite_track,
            28.dp, checked = favorite
        ) {
            if (id != null) {
                favorite = !favorite
                library.setFavorite(id, favorite, activity.applicationContext)
            }
        }
        PlayerButton(R.drawable.ic_nowplaying_more, R.string.player_more, 28.dp,
            Modifier.trackMenuAnchor(item)) { action(item) }
    }
}
