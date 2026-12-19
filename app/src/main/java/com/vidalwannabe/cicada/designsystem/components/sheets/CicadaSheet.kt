package com.vidalwannabe.cicada.designsystem.components.sheets

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp

internal enum class SheetVariant(val enterMs: Int, val exitMs: Int, val threshold: Float) {
    Compact(225, 180, .42f),
    Expanded(340, 270, .32f);

    fun shouldDismiss(fraction: Float, velocity: Float, flingThreshold: Float): Boolean =
        fraction > 0f && (velocity > flingThreshold || (fraction >= threshold && velocity > -flingThreshold))
}

/** The handle and the scrolling content share the same pointer-distance model. */
private class SheetDrag : NestedScrollConnection {
    var height = 1f
    var fraction by mutableFloatStateOf(1f)
    var enabled = false
    var variant = SheetVariant.Compact
    var flingThreshold = Float.MAX_VALUE
    var onClose: () -> Unit = {}
    var settleRequest by mutableIntStateOf(0)
    var locked = false

    fun move(delta: Float): Float {
        if (!enabled || locked) return 0f
        val before = fraction
        fraction = (fraction + delta / height).coerceIn(0f, 1f)
        return (fraction - before) * height
    }

    fun release(velocity: Float) {
        if (!enabled || locked || fraction == 0f) return
        if (variant.shouldDismiss(fraction, velocity, flingThreshold)) onClose()
        else settleRequest++
    }

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
        if (source == NestedScrollSource.UserInput && available.y < 0f && fraction > 0f)
            Offset(0f, move(available.y)) else Offset.Zero

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
        if (source == NestedScrollSource.UserInput && available.y > 0f)
            Offset(0f, move(available.y)) else Offset.Zero

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (!enabled || fraction == 0f) return Velocity.Zero
        release(available.y)
        return Velocity(0f, available.y)
    }
}

/** Place sheets after the page so they receive Back first and share the activity insets. */
@Composable
internal fun SheetHost(
    visible: Boolean,
    sheet: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        val backdrop = if (visible) Modifier.clearAndSetSemantics {} else Modifier
        Box(Modifier.matchParentSize().then(backdrop)) { content() }
        if (visible) sheet()
    }
}

@Composable
internal fun CicadaSheet(
    variant: SheetVariant,
    onDismissRequest: () -> Unit,
    busy: Boolean = false,
    closeRequested: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val drag = remember { SheetDrag() }
    var closing by remember { mutableStateOf(false) }
    val onHidden by rememberUpdatedState(onDismissRequest)
    val closingNow = closing || closeRequested
    val requestClose = { if (!busy) closing = true }
    val threshold = with(LocalDensity.current) { 950.dp.toPx() }
    SideEffect {
        drag.variant = variant
        drag.flingThreshold = threshold
        drag.locked = busy || closingNow
        drag.onClose = requestClose
    }
    BackHandler { requestClose() }
    val focus = LocalFocusManager.current
    LaunchedEffect(Unit) { focus.clearFocus() }
    LaunchedEffect(closingNow, drag.settleRequest) {
        if (closingNow) focus.clearFocus()
        drag.enabled = false
        val duration = if (closingNow) variant.exitMs else variant.enterMs
        val curve = if (closingNow) FastOutLinearInEasing else LinearOutSlowInEasing
        animate(drag.fraction, if (closingNow) 1f else 0f, animationSpec = tween(duration, easing = curve)) {
            value, _ -> drag.fraction = value
        }
        if (closingNow) onHidden() else {
            drag.enabled = true
        }
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Box(Modifier.matchParentSize().drawBehind {
            drawRect(Color.Black.copy(alpha = .35f * (1f - drag.fraction)))
        }.pointerInput(busy) { detectTapGestures { requestClose() } })
        val height = when (variant) {
            SheetVariant.Expanded -> Modifier.fillMaxHeight()
            SheetVariant.Compact -> Modifier.heightIn(max = LocalConfiguration.current.screenHeightDp.dp * .72f)
        }
        Surface(
            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(
                WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(top = 8.dp).imePadding()
                .widthIn(max = 640.dp).fillMaxWidth().then(height)
                .onSizeChanged { drag.height = it.height.coerceAtLeast(1).toFloat() }
                .graphicsLayer { translationY = drag.fraction * size.height }
                .semantics { if (!busy) dismiss { requestClose(); true } }
                .nestedScroll(drag)
                .draggable(rememberDraggableState { drag.move(it) }, Orientation.Vertical,
                    enabled = !busy, onDragStopped = { drag.release(it) }),
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(Modifier.padding(horizontal = 18.dp)) {
                Box(Modifier.align(Alignment.CenterHorizontally).padding(vertical = 11.dp)
                    .size(36.dp, 5.dp).background(MaterialTheme.colorScheme.onSurface.copy(.22f),
                        RoundedCornerShape(3.dp)))
                content()
            }
        }
    }
}
