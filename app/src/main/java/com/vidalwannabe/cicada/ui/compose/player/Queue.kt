package com.vidalwannabe.cicada.ui.compose.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.edit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.session.MediaController
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.core.playback.CONTINUE_QUEUE
import com.vidalwannabe.cicada.core.playback.RadioSession
import com.vidalwannabe.cicada.logic.appPreferences
import com.vidalwannabe.cicada.ui.components.queue.QueueSnapshot
import com.vidalwannabe.cicada.ui.compose.*
import kotlin.math.abs
import kotlinx.coroutines.delay
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.PlayerMotion
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.indicators.PlaybackIndicator
import com.vidalwannabe.cicada.designsystem.components.player.PlayerLayout
import com.vidalwannabe.cicada.designsystem.components.player.playerPrimary
import com.vidalwannabe.cicada.designsystem.components.player.playerSecondary
import com.vidalwannabe.cicada.designsystem.components.player.PlayerButton
import com.vidalwannabe.cicada.designsystem.components.player.QueueToggle
import com.vidalwannabe.cicada.designsystem.components.artwork.Artwork

private data class QueueState(
    val timeline: Timeline,
    val shuffled: Boolean,
    val repeat: Int,
    val current: Int,
    val editable: Boolean
)

private fun MediaController.queueState() = QueueState(
    currentTimeline, shuffleModeEnabled, repeatMode, currentMediaItemIndex,
    isCommandAvailable(Player.COMMAND_CHANGE_MEDIA_ITEMS)
)

private data class QueueDrag(val from: Int, val center: Float)

internal class QueueRemoval(
    private val item: MediaItem,
    private val index: Int,
    private val original: Timeline,
    private val position: Long?
) {
    fun restore(player: MediaController) {
        if (!player.isCommandAvailable(Player.COMMAND_CHANGE_MEDIA_ITEMS) ||
            player.mediaItemCount != original.windowCount - 1) return
        // Do not insert into a different queue if it changed while the action was visible.
        val window = Timeline.Window()
        for (i in 0 until player.mediaItemCount) {
            val oldIndex = if (i < index) i else i + 1
            if (player.getMediaItemAt(i).mediaId != original.getWindow(oldIndex, window).mediaItem.mediaId) return
        }
        player.addMediaItem(index, item)
        if (position != null) {
            player.seekTo(index, position)
            if (player.playbackState == Player.STATE_IDLE) player.prepare()
        }
    }
}

@Composable
internal fun Queue(
    library: com.vidalwannabe.cicada.ui.LibraryViewModel,
    player: MediaController, removed: (QueueRemoval) -> Unit, timerOn: Boolean, compact: Boolean, openTimer: () -> Unit
) {
    library.mediaItemList.observeValue()
    val indexed = library.index.tracks
    var editing by rememberSaveable { mutableStateOf(false) }
    var queue by remember(player) { mutableStateOf(player.queueState()) }
    var recenter by remember(player) { mutableIntStateOf(0) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            // Moving rows can change the current index without changing the playing item.
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                if (reason != Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT) recenter++
            }

            override fun onEvents(playerEvents: Player, events: Player.Events) {
                queue = player.queueState()
                if (events.contains(Player.EVENT_SHUFFLE_MODE_ENABLED_CHANGED)) recenter++
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }
    val renderedTimeline = queue.timeline
    val renderedShuffle = queue.shuffled
    val order = remember(renderedTimeline, renderedShuffle) {
        buildList {
            var index = queue.timeline.getFirstWindowIndex(queue.shuffled)
            while (index != C.INDEX_UNSET) {
                add(index)
                index = queue.timeline.getNextWindowIndex(index, Player.REPEAT_MODE_OFF, queue.shuffled)
            }
        }
    }
    val window = remember { Timeline.Window() }
    val list = rememberLazyListState((order.indexOf(queue.current) + 1).coerceIn(0, order.lastIndex.coerceAtLeast(0)))
    var drag by remember(order, queue.timeline) { mutableStateOf<QueueDrag?>(null) }
    fun move(from: Int, to: Int): Boolean {
        if (!queue.editable || from == to || from !in order.indices || to !in order.indices ||
            player.currentTimeline != renderedTimeline || player.shuffleModeEnabled != renderedShuffle
        ) return false
        val items = MutableList(player.mediaItemCount) { player.getMediaItemAt(it) }
        val change = QueueSnapshot(order.toMutableList(), items).move(from, to)
        // A shuffled row may change playback position while keeping its storage index.
        // The range command still reaches the service's shuffle-order update in that case.
        player.moveMediaItems(change.from, change.from + 1, change.to)
        return true
    }
    fun target(center: Float) = list.layoutInfo.visibleItemsInfo.minByOrNull {
        abs(it.offset + it.size / 2f - center)
    }?.index
    LaunchedEffect(recenter) {
        order.indexOf(queue.current).takeIf { it >= 0 }?.let { list.scrollToItem(minOf(it + 1, order.lastIndex)) }
    }
    val edge = with(LocalDensity.current) { 40.dp.toPx() }
    val scrollStep = with(LocalDensity.current) { 12.dp.toPx() }
    LaunchedEffect(drag?.from, edge, scrollStep) {
        while (true) {
            val center = drag?.center ?: break
            val layout = list.layoutInfo
            val scroll = when {
                center < layout.viewportStartOffset + edge -> -scrollStep
                center > layout.viewportEndOffset - edge -> scrollStep
                else -> 0f
            }
            if (scroll != 0f) list.scrollBy(scroll)
            delay(16)
        }
    }
    val haptics = LocalHapticFeedback.current
    Column(Modifier.fillMaxSize().padding(horizontal = PlayerLayout.inset(compact))) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            QueueToggle(Modifier.weight(1f), R.drawable.ic_shuffle, R.string.shuffle,
                queue.shuffled, player.isCommandAvailable(Player.COMMAND_SET_SHUFFLE_MODE)) {
                player.shuffleModeEnabled = it
            }
            QueueToggle(Modifier.weight(1f),
                if (queue.repeat == Player.REPEAT_MODE_ONE) R.drawable.ic_repeat_one else R.drawable.ic_repeat,
                if (queue.repeat == Player.REPEAT_MODE_ONE) R.string.player_repeat_one else R.string.player_repeat,
                queue.repeat != Player.REPEAT_MODE_OFF,
                player.isCommandAvailable(Player.COMMAND_SET_REPEAT_MODE)
            ) {
                player.repeatMode = when (queue.repeat) {
                    Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                    Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                    else -> Player.REPEAT_MODE_OFF
                }
            }
            val prefs = LocalContext.current.appPreferences()
            val continuous by preferenceValue(prefs, CONTINUE_QUEUE) { prefs.getBoolean(CONTINUE_QUEUE, false) }
            val station by RadioSession.active.collectAsStateWithLifecycle()
            QueueToggle(Modifier.weight(1f), R.drawable.ic_infinity, R.string.radio_autoplay,
                continuous || station, queue.editable) { enabled ->
                if (!enabled) RadioSession.reset()
                prefs.edit { putBoolean(CONTINUE_QUEUE, enabled) }
            }
            QueueToggle(Modifier.weight(1f), R.drawable.ic_timer_24dp, R.string.player_timer,
                timerOn, true) { openTimer() }
        }
        Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.player_queued), Modifier.weight(1f), playerPrimary, style = musicTypography.titleSmall)
            if (queue.editable) Text(stringResource(if (editing) R.string.library_done else R.string.library_edit),
                Modifier.musicTap { editing = !editing }.padding(vertical = 11.dp), color = playerSecondary,
                style = musicTypography.bodyMedium)
        }
        LazyColumn(
            Modifier.fillMaxWidth().weight(1f).pointerInput(queue.timeline, queue.shuffled, queue.editable) {
                if (queue.editable) detectDragGesturesAfterLongPress(
                    onDragStart = { point ->
                        val row = list.layoutInfo.visibleItemsInfo.firstOrNull {
                            point.y >= it.offset && point.y < it.offset + it.size
                        }
                        if (row != null) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            drag = QueueDrag(row.index, row.offset + row.size / 2f)
                        }
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        drag = drag?.let { it.copy(center = it.center + amount.y) }
                    },
                    onDragCancel = { drag = null },
                    onDragEnd = {
                        drag?.let { current -> target(current.center)?.let { move(current.from, it) } }
                        drag = null
                    }
                )
            },
            state = list
        ) {
            items(order.size) { row ->
                val index = order[row]
                val item = queue.timeline.getWindow(index, window).mediaItem
                val up = stringResource(R.string.player_move_up)
                val down = stringResource(R.string.player_move_down)
                val dragging = drag?.from == row
                val destination = drag?.let { target(it.center) }
                val origin = drag?.from
                val displacement by animateFloatAsState(when {
                    destination == null || origin == null -> 0f
                    row > origin && row <= destination -> -1f
                    row < origin && row >= destination -> 1f
                    else -> 0f
                }, PlayerMotion.reorder, label = "Queue reordering")
                QueueRow(
                    item = if (item.localConfiguration == null && item.mediaMetadata.artworkData == null)
                        indexed[item.mediaId] ?: item else item,
                    current = index == queue.current,
                    editable = queue.editable,
                    editing = editing,
                    modifier = Modifier.zIndex(if (dragging) 1f else 0f).graphicsLayer {
                        if (dragging) {
                            shadowElevation = 8.dp.toPx()
                            scaleX = PlayerMotion.DRAG_SCALE
                            scaleY = PlayerMotion.DRAG_SCALE
                            val slot = list.layoutInfo.visibleItemsInfo.firstOrNull { it.index == row }
                            if (slot != null) translationY = (drag?.center ?: 0f) - slot.offset - slot.size / 2f
                        } else translationY = size.height * displacement
                    }.semantics {
                        if (queue.editable) customActions = buildList {
                            if (row > 0) add(CustomAccessibilityAction(up) { move(row, row - 1) })
                            if (row < order.lastIndex) add(CustomAccessibilityAction(down) { move(row, row + 1) })
                        }
                    },
                    select = {
                        if (player.currentTimeline == renderedTimeline &&
                            player.isCommandAvailable(Player.COMMAND_SEEK_TO_MEDIA_ITEM)
                        ) {
                            player.seekToDefaultPosition(index)
                            if (player.isCommandAvailable(Player.COMMAND_PLAY_PAUSE)) player.play()
                        }
                    },
                    remove = {
                        if (player.currentTimeline == renderedTimeline &&
                            player.isCommandAvailable(Player.COMMAND_CHANGE_MEDIA_ITEMS)
                        ) {
                            val position = player.currentPosition.takeIf { index == player.currentMediaItemIndex }
                            player.removeMediaItem(index)
                            removed(QueueRemoval(item, index, renderedTimeline, position))
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun QueueRow(
    item: MediaItem, current: Boolean, editable: Boolean, editing: Boolean,
    modifier: Modifier, select: () -> Unit, remove: () -> Unit
) {
    Row(modifier.fillMaxWidth().heightIn(min = 58.dp).semantics { selected = current }
        .musicTap(scale = .98f, onClick = select), verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.animation.AnimatedVisibility(editing && editable) {
            PlayerButton(R.drawable.ic_remove, R.string.player_remove, 23.dp,
                Modifier.width(36.dp), tint = playerPrimary, onClick = remove)
        }
        Box(Modifier.size(49.dp).clip(RoundedCornerShape(5.dp)), Alignment.Center) {
            Artwork(item.cover(), Modifier.fillMaxSize())
            if (current) {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(.42f)))
                PlaybackIndicator(Modifier.size(24.dp), Color.White)
            }
        }
        Column(Modifier.weight(1f).padding(start = 12.dp, end = 10.dp)) {
            Text(item.mediaMetadata.title?.toString().orEmpty(), color = playerPrimary, style = musicTypography.bodyMedium,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(item.mediaMetadata.artist?.toString() ?: stringResource(R.string.unknown_artist),
                color = playerSecondary, style = musicTypography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (editable) Icon(painterResource(R.drawable.ic_reorder), null, Modifier.size(22.dp), playerPrimary.copy(.38f))
    }
}
