package com.vidalwannabe.cicada.designsystem.components.artwork

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.runtime.*
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import com.vidalwannabe.cicada.R
import kotlin.math.roundToInt

/** The host adapts its catalog models to Coil. Previews can use resources directly. */
internal val LocalArtworkResolver = staticCompositionLocalOf<(Context, Any?) -> Any?> { { _, model -> model } }

// The existing placeholders use layer-list and the app icon is adaptive. These
// static Android drawables cannot be loaded with Compose painterResource.
@Composable
internal fun drawablePainter(@DrawableRes id: Int): Painter {
    val context = LocalContext.current
    return remember(context, LocalConfiguration.current, id) {
        val drawable = requireNotNull(context.getDrawable(id)).mutate()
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
    val resolve = LocalArtworkResolver.current
    val source = remember(model, resolve, context) {
        resolve(context, model)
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
