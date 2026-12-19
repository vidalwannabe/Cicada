package com.vidalwannabe.cicada.ui.compose.player

import android.os.Bundle
import android.view.WindowInsetsController
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.core.playback.SessionDetails
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils.Lyric
import com.vidalwannabe.cicada.ui.MainActivity
import com.vidalwannabe.cicada.ui.compose.*
import kotlinx.coroutines.CoroutineScope
import com.vidalwannabe.cicada.designsystem.interaction.LocalSystemBarOverrides
import com.vidalwannabe.cicada.designsystem.effects.miniPlayerShadow
import com.vidalwannabe.cicada.designsystem.effects.GlassSurface
import com.vidalwannabe.cicada.designsystem.effects.BarGlass
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.motion.PlayerMotion
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.indicators.LocalPlaybackActive
import com.vidalwannabe.cicada.designsystem.components.player.PlayerLayout
import com.vidalwannabe.cicada.designsystem.components.player.PlayerButton
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicTextButton
import com.vidalwannabe.cicada.designsystem.components.artwork.Artwork
import com.vidalwannabe.cicada.designsystem.components.text.FadingMarqueeText

/** The activity owns this listener, even between compositions. No controller is retained on stop. */
internal class PlayerSessionListener(scope: CoroutineScope) : MediaController.Listener {
    var lyrics by mutableStateOf(emptyList<Lyric>())
        private set
    var error by mutableStateOf<PlaybackException?>(null)
    var timer by mutableIntStateOf(0)
        private set
    val details = SessionDetails(scope, { lyrics = it }, { timer = it })

    override fun onCustomCommand(controller: MediaController, command: SessionCommand, args: Bundle) =
        details.onCustomCommand(controller, command, args)

    fun attach(player: MediaController): Player.Listener {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                this@PlayerSessionListener.error = error
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState != Player.STATE_IDLE) error = null
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                error = null
                lyrics = emptyList()
                details.refreshLyrics()
            }
        }
        lyrics = emptyList()
        timer = 0
        error = player.playerError
        details.attach(player)
        player.addListener(listener)
        return listener
    }
}

internal enum class Panel { Album, Lyrics, Queue }

@Composable
internal fun PlayerHost(
    activity: MainActivity,
    visible: Boolean,
    bottomBar: @Composable () -> Unit,
    onTrackAction: (MediaItem) -> Unit,
    onArtistAction: (MediaItem, String) -> Unit,
    collapseRequest: Int,
    content: @Composable (padding: PaddingValues, playerInset: androidx.compose.ui.unit.Dp, backEnabled: Boolean) -> Unit
) {
    val session = activity.playerSessionListener
    val controller by activity.playbackSession.collectAsState()
    val state = activity.playback.state.collectAsStateWithLifecycle().value
    DisposableEffect(controller) {
        val player = controller
        val listener = player?.let { session.attach(it) }
        onDispose {
            if (listener != null) player.removeListener(listener)
            session.details.detach()
        }
    }

    // Keep the open panel across rotation and the temporary disconnect when going to background.
    var expanded by rememberSaveable { mutableStateOf(false) }
    var panel by rememberSaveable { mutableStateOf(Panel.Album) }
    var request by rememberSaveable { mutableIntStateOf(collapseRequest) }
    val item = state?.item?.let { current ->
        if (current.localConfiguration != null || current.mediaMetadata.artworkData != null) current
        else activity.libraryViewModel.indexedTrack(current.mediaId) ?: current
    }
    val player = controller
    var removal by remember(player) { mutableStateOf<QueueRemoval?>(null) }
    LaunchedEffect(removal, session.error) {
        if (removal != null || session.error != null) {
            kotlinx.coroutines.delay(5000)
            removal = null
            session.error = null
        }
    }
    val hasPlayer = visible && state?.hasQueue == true && item != null && player != null
    val playerHandlesBack = hasPlayer && expanded
    LaunchedEffect(collapseRequest, visible, state?.hasQueue) {
        if (!visible || state?.hasQueue == false || request != collapseRequest) expanded = false
        request = collapseRequest
    }
    val fraction = remember { Animatable(if (expanded) 1f else 0f) }
    var dragProgress by remember { mutableStateOf<Float?>(null) }
    var settleFrom by remember { mutableStateOf<Float?>(null) }
    var velocity by remember { mutableFloatStateOf(0f) }
    val dragging by remember { derivedStateOf { dragProgress != null } }
    fun progress() = (dragProgress ?: settleFrom ?: fraction.value).coerceIn(0f, 1f)
    LaunchedEffect(expanded, dragging) {
        if (!dragging) {
            val from = settleFrom
            from?.let { fraction.snapTo(it) }
            settleFrom = null
            val target = if (expanded) 1f else 0f
            if (from != null) {
                fraction.animateTo(target, PlayerMotion.settle, initialVelocity = velocity)
            } else fraction.animateTo(target, if (expanded) PlayerMotion.expand else PlayerMotion.collapse)
        }
    }
    val density = LocalDensity.current
    val short = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < PlayerLayout.SHORT_HEIGHT_DP
    val bar = androidx.compose.ui.res.dimensionResource(R.dimen.bottom_sheet_height) +
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val playerHeight = PlayerLayout.miniHeight(short)
    val playerGap = PlayerLayout.miniGap
    val mini = PlayerLayout.miniClearance(short)
    val clearance = if (visible) bar else 0.dp
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    BoxWithConstraints(Modifier.fillMaxSize().onGloballyPositioned { rootOrigin = it.positionInRoot() }) {
        val distance = with(density) { (maxHeight - bar - playerHeight - playerGap).toPx().coerceAtLeast(1f) }
        var miniBounds by remember { mutableStateOf(Rect.Zero) }
        var miniCover by remember { mutableStateOf<Rect?>(null) }
        var fullCover by remember(panel) { mutableStateOf<Rect?>(null) }
        var coverScale by remember(panel) { mutableStateOf<() -> Float>({ 1f }) }
        val floating by remember(panel) {
            derivedStateOf { progress() > 0f && progress() < 1f && miniCover != null && fullCover != null }
        }
        val drag = Modifier.draggable(
            orientation = Orientation.Vertical,
            state = rememberDraggableState { delta ->
                dragProgress = (progress() - delta / distance).coerceIn(0f, 1f)
            },
            onDragStarted = { dragProgress = progress() },
            onDragStopped = { speed ->
                val threshold = with(density) { PlayerMotion.flingThreshold.toPx() }
                expanded = when {
                    speed > threshold -> false
                    speed < -threshold -> true
                    else -> progress() > .5f
                }
                velocity = (-speed / distance).coerceIn(-PlayerMotion.MAX_VELOCITY, PlayerMotion.MAX_VELOCITY)
                settleFrom = dragProgress
                dragProgress = null
            }
        )
        Box(Modifier.fillMaxSize().graphicsLayer {
            val scale = if (hasPlayer) 1f - progress() * .05f else 1f
            scaleX = scale
            scaleY = scale
            // Keep library state mounted, but skip drawing behind the opaque player.
            alpha = if (hasPlayer && progress() >= 1f) 0f else 1f
        }) {
            CompositionLocalProvider(LocalPlaybackActive provides (hasPlayer && state.isPlaying && !expanded)) {
                content(PaddingValues(0.dp), if (visible) bar + mini else 0.dp, visible && !playerHandlesBack)
            }
        }
        if (visible) {
            Box(Modifier.align(Alignment.BottomCenter).graphicsLayer {
                val slide = if (hasPlayer) progress() else 0f
                translationY = bar.toPx() * slide * 4f
                alpha = if (slide >= 1f) 0f else 1f
            }) {
                BarGlass(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .height(bar + playerGap + playerHeight),
                    surface = GlassSurface.Tabs, fadeHeight = playerHeight
                )
                Box(Modifier.align(Alignment.BottomCenter)) { bottomBar() }
            }
        }
        val opening by remember { derivedStateOf { progress() > 0f } }
        val closing by remember { derivedStateOf { progress() < 1f } }
        if (visible && (!hasPlayer || closing || dragging)) {
            val tracks = if (!hasPlayer) activity.libraryViewModel.mediaItemList.observeValue() else null
            val present = item.takeIf { hasPlayer }
            MiniPlayer(
                item = present, playing = hasPlayer && state.isPlaying,
                short = short, hiddenCover = hasPlayer && floating,
                canPlay = hasPlayer || !tracks.isNullOrEmpty(),
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = bar + playerGap)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .padding(horizontal = PlayerLayout.miniMargin).widthIn(max = PlayerLayout.miniMaxWidth).fillMaxWidth().height(playerHeight)
                    .onGloballyPositioned {
                        miniBounds = Rect(it.positionInRoot() - rootOrigin, Size(it.size.width.toFloat(), it.size.height.toFloat()))
                    }
                    .graphicsLayer {
                        if (hasPlayer) {
                            translationY = -distance * progress()
                            alpha = PlayerMotion.miniAlpha(progress())
                        }
                    }.then(if (hasPlayer) drag else Modifier),
                open = { expanded = true },
                toggle = {
                    if (hasPlayer) activity.playback.togglePlayback()
                    else if (!tracks.isNullOrEmpty()) activity.playback.playAll(tracks, shuffle = true)
                },
                next = activity.playback::next,
                onCover = {
                    val origin = it.positionInRoot() - rootOrigin + Offset(0f, distance * progress())
                    miniCover = Rect(origin, Size(it.size.width.toFloat(), it.size.height.toFloat()))
                }
            )
        }
        if (hasPlayer) {
            val backdrop = rememberBackdrop(item.cover())
            val playing = state.isPlaying
            if (opening || expanded || dragging) {
                val overrides = LocalSystemBarOverrides.current
                if (overrides != null) {
                    DisposableEffect(overrides) {
                        overrides.playerDark = true
                        onDispose { overrides.playerDark = false }
                    }
                } else {
                    DisposableEffect(activity) {
                        val bars = activity.window.insetsController
                        val mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                            WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                        val original = bars?.systemBarsAppearance ?: 0
                        bars?.setSystemBarsAppearance(0, mask)
                        onDispose { bars?.setSystemBarsAppearance(original, mask) }
                    }
                }
                FullPlayer(
                    activity, player, item, playing, panel, { panel = it },
                    { expanded = false }, onTrackAction, { name -> onArtistAction(item, name) },
                    Modifier.fillMaxSize().graphicsLayer {
                        val t = progress()
                        translationY = distance * (1f - t)
                        // Crossfade only within the mini player, then grow the opaque sheet.
                        // Never expose the library through the expanding part of the panel.
                        alpha = PlayerMotion.panelAlpha(t)
                        clip = t < 1f
                        if (clip) {
                            val open = PlayerMotion.panelExpansion(t)
                            val bounds = miniBounds
                            val inset = 1f - open
                            val left = bounds.left * inset
                            val right = size.width - (size.width - bounds.right) * inset
                            val height = playerHeight.toPx() * inset + (size.height - translationY) * open
                            val radius = CornerRadius((PlayerLayout.miniRadius.toPx() + 8.dp.toPx() * open) * (1f - t))
                            val lower = CornerRadius(PlayerLayout.miniRadius.toPx() * inset)
                            shape = GenericShape { _, _ ->
                                addRoundRect(RoundRect(Rect(left, 0f, right, height), radius, radius, lower, lower))
                            }
                        }
                    }.then(drag),
                    backdrop = backdrop,
                    onRemoved = { removal = it },
                    floatingArtwork = floating,
                    onArtworkFrame = { frame, scale ->
                        val origin = frame.positionInRoot() - rootOrigin - Offset(0f, distance * (1f - progress()))
                        val width = frame.size.width.toFloat()
                        val height = frame.size.height.toFloat()
                        fullCover = Rect(origin, Size(width, height))
                        coverScale = scale
                    }
                )
            }
            if (floating) {
                val start = miniCover
                val end = fullCover
                if (start != null && end != null && end.width > 0f) {
                    val endRadius = if (panel == Panel.Album) PlayerLayout.coverRadius else PlayerLayout.headerCoverRadius
                    Artwork(item.cover(), Modifier
                        .size(with(density) { end.width.toDp() })
                        .graphicsLayer {
                            val scale = coverScale()
                            val inset = end.width * (1f - scale) / 2f
                            val target = end.deflate(inset)
                            val t = progress()
                            val travel = PlayerMotion.artworkTravel(t)
                            val frame = lerp(start.translate(Offset(0f, -distance * PlayerMotion.OPAQUE_AT.coerceAtMost(t))), target, travel)
                            translationX = frame.left
                            translationY = frame.top
                            scaleX = frame.width / end.width
                            scaleY = frame.height / end.height
                            transformOrigin = TransformOrigin(0f, 0f)
                            shape = RoundedCornerShape(androidx.compose.ui.unit.lerp(PlayerLayout.miniCoverRadius, endRadius, progress()) / scaleX)
                            clip = true
                        })
                }
            }
        }
        val undo = removal
        val failed = session.error != null
        if (visible && player != null && (undo != null || failed)) {
            Row(Modifier.align(Alignment.BottomCenter)
                .padding(bottom = if (playerHandlesBack) bar else clearance + mini)
                .padding(horizontal = 18.dp).widthIn(max = 420.dp)
                .shadow(6.dp, RoundedCornerShape(14.dp))
                .background(CicadaColors.card).padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(if (failed) R.string.playback_unavailable else R.string.queue_removed), Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
                MusicTextButton(if (failed) R.string.playback_retry else R.string.queue_undo,
                    Modifier.padding(horizontal = 8.dp), bold = true) {
                    if (failed) {
                        session.error = null
                        player.prepare()
                        player.play()
                    } else undo?.restore(player)
                    removal = null
                }
            }
        }
        BackHandler(enabled = playerHandlesBack) { expanded = false }
    }
}

@Composable
private fun MiniPlayer(
    item: MediaItem?, playing: Boolean, short: Boolean, hiddenCover: Boolean, canPlay: Boolean,
    modifier: Modifier, open: () -> Unit, toggle: () -> Unit, next: () -> Unit,
    onCover: (androidx.compose.ui.layout.LayoutCoordinates) -> Unit
) {
    val color = MaterialTheme.colorScheme.onSurface
    val artShape = RoundedCornerShape(PlayerLayout.miniCoverRadius)
    Box(modifier.miniPlayerShadow()
            .then(if (item == null) Modifier else Modifier.musicTap(scale = .985f, onClick = open))) {
        BarGlass(Modifier.matchParentSize(), surface = GlassSurface.Player)
        Row(Modifier.fillMaxSize().padding(start = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Artwork(item?.cover(), Modifier.size(PlayerLayout.miniCover(short))
                .onGloballyPositioned(onCover).graphicsLayer { alpha = if (hiddenCover) 0f else 1f }
                .shadow(if (item == null) 0.dp else 3.dp, artShape)
                .border(.5.dp, CicadaColors.outline, artShape))
            FadingMarqueeText(
                item?.mediaMetadata?.title?.toString() ?: stringResource(R.string.not_playing),
                Modifier.weight(1f).padding(start = 12.dp, end = 7.dp),
                color = color, style = musicTypography.labelLarge, fontSize = 16.sp
            )
            PlayerButton(if (playing) R.drawable.ic_apple_pause else R.drawable.ic_apple_play,
                if (playing) R.string.player_pause else R.string.player_play, 25.dp,
                tint = color, enabled = canPlay, onClick = toggle)
            PlayerButton(R.drawable.ic_apple_next, R.string.player_next,
                31.dp, tint = color, enabled = item != null, onClick = next)
        }
    }
}
