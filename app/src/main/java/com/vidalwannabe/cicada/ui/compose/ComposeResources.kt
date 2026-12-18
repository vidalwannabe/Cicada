package com.vidalwannabe.cicada.ui.compose

import androidx.annotation.DrawableRes
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.LiveData
import coil3.compose.AsyncImage
import com.vidalwannabe.cicada.R
import kotlin.math.roundToInt

@Composable
internal fun <T> LiveData<T>.observeValue(): T? = observeAsState().value

// The existing placeholders use layer-list and the app icon is adaptive. These
// static Android drawables cannot be loaded with Compose painterResource.
@Composable
internal fun drawablePainter(@DrawableRes id: Int): Painter {
    val context = LocalContext.current
    return remember(context, LocalConfiguration.current, id) {
        val drawable = requireNotNull(androidx.appcompat.content.res.AppCompatResources.getDrawable(context, id)).mutate()
        object : Painter() {
            override val intrinsicSize = Size.Unspecified
            override fun DrawScope.onDraw() {
                drawable.setBounds(0, 0, size.width.roundToInt(), size.height.roundToInt())
                drawIntoCanvas { drawable.draw(it.nativeCanvas) }
            }
        }
    }
}

@Composable
internal fun Artwork(
    model: Any?,
    modifier: Modifier = Modifier,
    description: String? = null,
    @DrawableRes fallback: Int? = R.drawable.ic_default_cover,
    colorFilter: ColorFilter? = null
) {
    val context = LocalContext.current
    val online = LocalCatalogEnabled.current
    val source = remember(model, online, context) {
        if (model is Cover) model.request(context, online).build() else model
    }
    val placeholder = fallback?.let { drawablePainter(it) }
    if (source == null) {
        if (placeholder != null) androidx.compose.foundation.Image(placeholder, description, modifier,
            contentScale = ContentScale.Crop, colorFilter = colorFilter)
        return
    }
    AsyncImage(
        model = source,
        contentDescription = description,
        modifier = modifier,
        contentScale = ContentScale.Crop,
        placeholder = placeholder,
        error = placeholder,
        fallback = placeholder,
        colorFilter = colorFilter
    )
}

internal const val BLUR_SAMPLE = 4

/** Reduce both axes before applying a blur. Keep the original layout size and
 * place the filtered layer at the precise scale, including odd-sized windows. */
internal fun Modifier.blurBuffer() = layout { measurable, constraints ->
    val width = constraints.maxWidth
    val height = constraints.maxHeight
    val layer = measurable.measure(Constraints.fixed(
        (width / BLUR_SAMPLE).coerceAtLeast(1), (height / BLUR_SAMPLE).coerceAtLeast(1)
    ))
    layout(width, height) {
        layer.placeWithLayer(0, 0) {
            transformOrigin = TransformOrigin(0f, 0f)
            scaleX = width.toFloat() / layer.width
            scaleY = height.toFloat() / layer.height
        }
    }
}

internal fun Modifier.coverBlur(radius: Dp) = blurBuffer().blur(radius / BLUR_SAMPLE)
