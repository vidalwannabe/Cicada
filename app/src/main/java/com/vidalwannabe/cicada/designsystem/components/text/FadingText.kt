package com.vidalwannabe.cicada.designsystem.components.text

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*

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
