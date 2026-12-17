package org.akanework.gramophone.ui.compose

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.LiveData
import coil3.compose.AsyncImage
import org.akanework.gramophone.R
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
    @DrawableRes fallback: Int = R.drawable.ic_default_cover
) {
    val placeholder = drawablePainter(fallback)
    AsyncImage(
        model = model,
        contentDescription = description,
        modifier = modifier,
        contentScale = ContentScale.Crop,
        placeholder = placeholder,
        error = placeholder,
        fallback = placeholder
    )
}
