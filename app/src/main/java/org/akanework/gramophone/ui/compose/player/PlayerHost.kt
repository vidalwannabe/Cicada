package org.akanework.gramophone.ui.compose.player

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.border
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.PlaybackException
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import kotlinx.coroutines.CoroutineScope
import org.akanework.gramophone.R
import org.akanework.gramophone.core.playback.SessionDetails
import org.akanework.gramophone.logic.utils.MediaStoreUtils.Lyric
import org.akanework.gramophone.ui.MainActivity
import org.akanework.gramophone.ui.compose.Artwork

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
    val item = state?.item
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
    val dragging = dragProgress != null
    fun progress() = dragProgress ?: settleFrom ?: fraction.value
    LaunchedEffect(expanded, dragging) {
        if (!dragging) {
            settleFrom?.let { fraction.snapTo(it) }
            settleFrom = null
            fraction.animateTo(if (expanded) 1f else 0f, tween(300))
        }
    }
    val density = LocalDensity.current
    val short = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 500
    val bar = androidx.compose.ui.res.dimensionResource(R.dimen.bottom_sheet_height) +
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val mini = if (short) 56.dp else 68.dp
    val clearance = if (visible) bar else 0.dp
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    BoxWithConstraints(Modifier.fillMaxSize().onGloballyPositioned { rootOrigin = it.positionInRoot() }) {
        val distance = with(density) { (maxHeight - bar - mini).toPx().coerceAtLeast(1f) }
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
                val threshold = with(density) { 350.dp.toPx() }
                expanded = when {
                    speed > threshold -> false
                    speed < -threshold -> true
                    else -> progress() > .5f
                }
                settleFrom = dragProgress
                dragProgress = null
            }
        )
        Box(Modifier.fillMaxSize().graphicsLayer {
            val scale = if (hasPlayer) 1f - progress() * .05f else 1f
            scaleX = scale
            scaleY = scale
        }) {
            // Only the tab bar occupies layout space. The mini player floats over the scrolling content.
            content(PaddingValues(bottom = clearance), if (hasPlayer) mini else 0.dp, visible && !playerHandlesBack)
        }
        if (visible) {
            Box(Modifier.align(Alignment.BottomCenter).graphicsLayer {
                translationY = if (hasPlayer) (bar.toPx() * progress() * 4f) else 0f
            }) { bottomBar() }
        }
        if (hasPlayer) {
            // Retain the small decoded palette across opens. Animate only in the expanded player.
            val backdrop = rememberBackdrop(item.mediaMetadata.artworkUri)
            val playing = state.isPlaying
            val opening by remember { derivedStateOf { progress() > 0f } }
            val closing by remember { derivedStateOf { progress() < 1f } }
            if (closing || dragging) {
                val shape = RoundedCornerShape(15.dp)
                Box(
                    Modifier.align(Alignment.BottomCenter).padding(bottom = bar + 4.dp)
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                        .padding(horizontal = 10.dp).graphicsLayer {
                        translationY = -distance * progress()
                        alpha = (1f - progress() * 6f).coerceAtLeast(0f)
                    }.shadow(5.dp, shape)
                        .background(colorResource(R.color.contrast_cardBackground).copy(alpha = .97f), shape)
                        .border(.5.dp, colorResource(R.color.contrast_colorOutline), shape)
                        .height(if (short) 48.dp else 56.dp).widthIn(max = 540.dp).fillMaxWidth().then(drag)
                        .clickable { expanded = true }
                ) {
                    Row(
                        Modifier.fillMaxSize().padding(start = 9.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val color = colorResource(R.color.contrast_colorOnSurface)
                        Artwork(item.mediaMetadata.artworkUri, Modifier.size(if (short) 34.dp else 38.dp)
                            .onGloballyPositioned {
                                val origin = it.positionInRoot() - rootOrigin + Offset(0f, distance * progress())
                                miniCover = Rect(origin, Size(it.size.width.toFloat(), it.size.height.toFloat()))
                            }.graphicsLayer { alpha = if (floating) 0f else 1f }.clip(RoundedCornerShape(6.dp))
                            .border(.5.dp, colorResource(R.color.contrast_colorOutline), RoundedCornerShape(6.dp)))
                        Text(item.mediaMetadata.title?.toString().orEmpty(),
                            Modifier.weight(1f).padding(start = 12.dp, end = 8.dp).basicMarquee(),
                            color, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                        PlayerButton(
                            if (playing) R.drawable.ic_nowplaying_mp_pause else R.drawable.ic_nowplaying_mp_play,
                            if (playing) R.string.player_pause else R.string.player_play, 26.dp,
                            tint = color, onClick = activity.playback::togglePlayback
                        )
                        PlayerButton(R.drawable.ic_nowplaying_mp_fforward, R.string.player_next,
                            26.dp, tint = color, onClick = activity.playback::next)
                    }
                }
            }
            if (opening || expanded || dragging) {
                DisposableEffect(activity) {
                    val bars = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                    val status = bars.isAppearanceLightStatusBars
                    val navigation = bars.isAppearanceLightNavigationBars
                    bars.isAppearanceLightStatusBars = false
                    bars.isAppearanceLightNavigationBars = false
                    onDispose {
                        bars.isAppearanceLightStatusBars = status
                        bars.isAppearanceLightNavigationBars = navigation
                    }
                }
                FullPlayer(
                    activity, player, item, playing, panel, { panel = it },
                    { expanded = false }, onTrackAction, { name -> onArtistAction(item, name) },
                    Modifier.fillMaxSize().graphicsLayer {
                        val remaining = 1f - progress()
                        translationY = distance * remaining
                        shape = RoundedCornerShape(topStart = 22.dp * remaining, topEnd = 22.dp * remaining)
                        clip = remaining > 0f
                        alpha = (progress() * 6f).coerceAtMost(1f)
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
                    val shape = RoundedCornerShape(10.dp)
                    Artwork(item.mediaMetadata.artworkUri, Modifier
                        .size(with(density) { end.width.toDp() })
                        .graphicsLayer {
                            val scale = coverScale()
                            val inset = end.width * (1f - scale) / 2f
                            val target = end.deflate(inset)
                            val frame = lerp(start, target, progress())
                            translationX = frame.left
                            translationY = frame.top
                            scaleX = frame.width / end.width
                            scaleY = frame.height / end.height
                            transformOrigin = TransformOrigin(0f, 0f)
                        }.clip(shape))
                }
            }
        }
        val undo = removal
        val failed = session.error != null
        if (visible && player != null && (undo != null || failed)) {
            Row(Modifier.align(Alignment.BottomCenter)
                .padding(bottom = if (playerHandlesBack) bar else clearance + if (hasPlayer) mini else 4.dp)
                .padding(horizontal = 18.dp).widthIn(max = 420.dp)
                .shadow(6.dp, RoundedCornerShape(14.dp))
                .background(colorResource(R.color.contrast_cardBackground)).padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(if (failed) R.string.playback_unavailable else R.string.queue_removed), Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
                TextButton(onClick = {
                    if (failed) {
                        session.error = null
                        player.prepare()
                        player.play()
                    } else undo?.restore(player)
                    removal = null
                }) {
                    Text(stringResource(if (failed) R.string.playback_retry else R.string.queue_undo),
                        fontWeight = FontWeight.SemiBold)
                }
            }
        }
        BackHandler(enabled = playerHandlesBack) { expanded = false }
    }
}
