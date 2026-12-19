package com.vidalwannabe.cicada.ui.compose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.vidalwannabe.cicada.R
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch

internal val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_display_bold, FontWeight.Bold)
)

private fun type(size: Int, line: Int, weight: FontWeight, spacing: Float) = TextStyle(
    fontFamily = Inter, fontSize = size.sp, lineHeight = line.sp,
    fontWeight = weight, letterSpacing = spacing.sp, platformStyle = PlatformTextStyle(includeFontPadding = false)
)

internal val musicTypography = Typography(
    displayLarge = type(48, 52, FontWeight.Bold, -1.4f),
    displayMedium = type(40, 44, FontWeight.Bold, -1.1f),
    displaySmall = type(34, 41, FontWeight.Bold, -.65f),
    headlineLarge = type(34, 41, FontWeight.Bold, -.65f),
    headlineMedium = type(28, 34, FontWeight.Bold, -.45f),
    headlineSmall = type(22, 27, FontWeight.Bold, -.25f),
    titleLarge = type(20, 25, FontWeight.SemiBold, -.5f),
    titleMedium = type(17, 22, FontWeight.SemiBold, -.4f),
    titleSmall = type(15, 20, FontWeight.SemiBold, -.25f),
    bodyLarge = type(17, 22, FontWeight.Normal, -.4f),
    bodyMedium = type(15, 19, FontWeight.Normal, -.25f),
    bodySmall = type(13, 17, FontWeight.Normal, -.1f),
    labelLarge = type(17, 22, FontWeight.Medium, -.4f),
    labelMedium = type(13, 17, FontWeight.Medium, -.1f),
    labelSmall = type(10, 13, FontWeight.Medium, 0f)
)

internal val MusicEase = CubicBezierEasing(.23f, .8f, .24f, 1f)

/** Compose creates this indication lazily on the first interaction. Scrolling
 * through a library no longer starts an animation and collector per tap target. */
private data class TapFeedback(val pressedScale: Float) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): Modifier.Node = object : Modifier.Node(), DrawModifierNode {
        private val pressure = Animatable(0f)
        private val ink = Paint()

        override fun onAttach() {
            coroutineScope.launch {
                pressure.snapTo(0f)
                interactionSource.interactions.filterIsInstance<PressInteraction>().collectLatest { event ->
                    if (event is PressInteraction.Press) {
                        pressure.animateTo(1f, tween(100, easing = MusicEase))
                    } else {
                        // Scroll containers dispatch a quick tap's press and release together.
                        if (event is PressInteraction.Release && pressure.value < .42f) pressure.snapTo(.42f)
                        pressure.animateTo(0f, tween(165, easing = MusicEase))
                    }
                }
            }
        }

        override fun ContentDrawScope.draw() {
            val amount = pressure.value
            if (amount == 0f) return drawContent()
            ink.alpha = 1f - .29f * amount
            scale(1f - (1f - pressedScale) * amount) {
                drawContext.canvas.saveLayer(Rect(Offset.Zero, size), ink)
                this@draw.drawContent()
                drawContext.canvas.restore()
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
internal fun Modifier.musicTap(
    enabled: Boolean = true,
    scale: Float = .965f,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) = (if (enabled) this else alpha(.4f)).combinedClickable(
    interactionSource = null, indication = TapFeedback(scale), role = Role.Button,
    enabled = enabled, onLongClick = onLongClick, onClick = onClick
)

@Composable
internal fun MusicIconButton(
    icon: Int, label: Int, modifier: Modifier = Modifier, diameter: Dp = 30.dp,
    glyph: Dp = 19.dp, tint: Color = MaterialTheme.colorScheme.primary,
    background: Color = colorResource(R.color.music_control), onClick: () -> Unit
) {
    Box(modifier.size(44.dp).musicTap(scale = .87f, onClick = onClick), Alignment.Center) {
        Box(Modifier.size(diameter).background(background, CircleShape), Alignment.Center) {
            if (icon == R.drawable.ic_star || icon == R.drawable.ic_star_filled) {
                androidx.compose.animation.Crossfade(icon, animationSpec = tween(145), label = "Favorite") { image ->
                    Icon(painterResource(image), stringResource(label), Modifier.size(glyph), tint)
                }
            } else Icon(painterResource(icon), stringResource(label), Modifier.size(glyph), tint)
        }
    }
}

@Composable
internal fun MusicTextButton(label: Int, modifier: Modifier = Modifier, bold: Boolean = false,
                             onClick: () -> Unit) {
    Box(modifier.heightIn(min = 44.dp).musicTap(onClick = onClick), Alignment.Center) {
        Text(stringResource(label), color = MaterialTheme.colorScheme.primary, maxLines = 1,
            overflow = TextOverflow.Ellipsis, style = if (bold) musicTypography.titleMedium else musicTypography.bodyLarge)
    }
}

@Composable
internal fun PlayActions(
    enabled: Boolean, modifier: Modifier = Modifier,
    play: (shuffle: Boolean) -> Unit
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        for (shuffle in listOf(false, true)) {
            Row(
                Modifier.weight(1f).musicTap(enabled) { play(shuffle) }
                    .background(colorResource(R.color.music_control), RoundedCornerShape(10.dp))
                    .heightIn(min = 45.dp).padding(horizontal = 5.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) {
                val accent = MaterialTheme.colorScheme.primary
                Icon(painterResource(if (shuffle) R.drawable.ic_shuffle else R.drawable.ic_apple_play), null,
                    Modifier.size(if (shuffle) 21.dp else 16.dp), accent)
                Spacer(Modifier.width(5.dp))
                Text(stringResource(if (shuffle) R.string.music_shuffle else R.string.player_play),
                    color = accent, style = musicTypography.titleMedium, textAlign = TextAlign.Center,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
internal fun MusicEmpty(
    icon: Int, title: String, modifier: Modifier = Modifier, message: String? = null,
    action: @Composable () -> Unit = {}
) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(painterResource(icon), null, Modifier.size(52.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        Text(title, Modifier.padding(top = 14.dp), style = musicTypography.headlineSmall, textAlign = TextAlign.Center)
        if (message != null) Text(message, Modifier.padding(top = 6.dp, bottom = 8.dp),
            style = musicTypography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center)
        action()
    }
}

@Composable
internal fun MusicSwitch(checked: Boolean) {
    val on by animateFloatAsState(if (checked) 1f else 0f, spring(.86f, 560f), label = "Switch")
    val fill by animateColorAsState(if (checked) Color(0xFF34C759) else Color(0x40787880),
        tween(175), label = "Switch color")
    Box(Modifier.padding(start = 12.dp).size(51.dp, 31.dp).background(fill, CircleShape).padding(2.dp)) {
        Box(Modifier.offset { IntOffset((20.dp.toPx() * on).toInt(), 0) }.size(27.dp)
            .graphicsLayer { shadowElevation = 3.dp.toPx(); shape = CircleShape }
            .background(Color.White, CircleShape))
    }
}

@Composable
internal fun FadingMarqueeText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    fontSize: TextUnit = TextUnit.Unspecified,
    lineHeight: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    startFade: Dp = 8.dp,
    endFade: Dp = 14.dp
) {
    var textWidth by remember(text) { mutableIntStateOf(0) }
    Box(
        modifier.layout { measurable, constraints ->
            val bleed = startFade.roundToPx()
            val childConstraints = constraints.copy(
                minWidth = (constraints.minWidth + bleed).coerceAtLeast(0),
                maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth + bleed else constraints.maxWidth
            )
            val placeable = measurable.measure(childConstraints)
            val width = (placeable.width - bleed).coerceAtLeast(0)
            layout(width, placeable.height) {
                placeable.placeRelative(-bleed, 0)
            }
        }
    ) {
        Box(
            Modifier
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    val startPx = startFade.toPx()
                    val endPx = endFade.toPx()
                    if (size.width > 0f && textWidth > (size.width - startPx)) {
                        val startFrac = (startPx / size.width).coerceIn(0f, .45f)
                        val endFrac = (endPx / size.width).coerceIn(0f, .45f)
                        val stops = if (layoutDirection == LayoutDirection.Ltr) {
                            arrayOf(
                                0f to Color.Transparent,
                                startFrac to Color.Black,
                                (1f - endFrac) to Color.Black,
                                1f to Color.Transparent
                            )
                        } else {
                            arrayOf(
                                0f to Color.Transparent,
                                endFrac to Color.Black,
                                (1f - startFrac) to Color.Black,
                                1f to Color.Transparent
                            )
                        }
                        drawRect(Brush.horizontalGradient(*stops), blendMode = BlendMode.DstIn)
                    }
                }
                .basicMarquee()
        ) {
            Text(
                text = text,
                modifier = Modifier.padding(start = startFade),
                color = color,
                style = style,
                fontSize = fontSize,
                lineHeight = lineHeight,
                fontWeight = fontWeight,
                letterSpacing = letterSpacing,
                maxLines = 1,
                onTextLayout = { textWidth = it.size.width }
            )
        }
    }
}

internal fun Modifier.fadingScrollEdges(scroll: ScrollState, edge: Dp = 12.dp): Modifier =
    graphicsLayer {
        compositingStrategy = if (scroll.maxValue > 0) CompositingStrategy.Offscreen else CompositingStrategy.Auto
    }.drawWithContent {
        drawContent()
        if (scroll.maxValue <= 0 || size.width <= 0f) return@drawWithContent
        val edgeFrac = (edge.toPx() / size.width).coerceIn(0f, .45f)
        val fadeStart = scroll.value > 0
        val fadeEnd = scroll.value < scroll.maxValue
        if (!fadeStart && !fadeEnd) return@drawWithContent
        val fadeLeft = if (layoutDirection == LayoutDirection.Ltr) fadeStart else fadeEnd
        val fadeRight = if (layoutDirection == LayoutDirection.Ltr) fadeEnd else fadeStart
        drawRect(
            Brush.horizontalGradient(
                0f to if (fadeLeft) Color.Transparent else Color.Black,
                edgeFrac to Color.Black,
                (1f - edgeFrac) to Color.Black,
                1f to if (fadeRight) Color.Transparent else Color.Black
            ),
            blendMode = BlendMode.DstIn
        )
    }
