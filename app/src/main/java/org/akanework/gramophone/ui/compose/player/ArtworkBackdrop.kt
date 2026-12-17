package org.akanework.gramophone.ui.compose.player

import android.net.Uri
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.akanework.gramophone.designsystem.CicadaMotion
import org.akanework.gramophone.ui.components.background.BlendArtwork
import org.akanework.gramophone.ui.components.background.loadBlendArtwork

@Composable
internal fun rememberBackdrop(uri: Uri?): BlendArtwork? {
    val resolver = LocalContext.current.contentResolver
    val art by produceState<BlendArtwork?>(null, uri) {
        value = uri?.let { resolver.loadBlendArtwork(it, value) }
    }
    return art
}

@Composable
internal fun ArtworkBackdrop(art: BlendArtwork?, playing: Boolean, shallow: Boolean) {
    var frame by remember { mutableIntStateOf(0) }
    LaunchedEffect(playing, art) {
        while (playing && art != null) {
            delay(CicadaMotion.BACKGROUND_FRAME_MS)
            frame = (frame + 1) % 36_000
        }
    }
    val blur by animateFloatAsState(if (shallow) 60f else 80f,
        tween(CicadaMotion.PANEL_TRANSITION_MS.toInt()), label = "Background blur")
    val effect = remember(blur) { BlurEffect(blur, blur, TileMode.Mirror) }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.DarkGray), contentAlignment = Alignment.Center) {
        // Match the 100dp render target of the original player. Only the small layer is blurred.
        val scale = maxOf(maxHeight, maxWidth) / 100.dp
        Crossfade(art, Modifier.size(100.dp).graphicsLayer {
            scaleX = scale
            scaleY = scale
            renderEffect = effect
        }, tween(CicadaMotion.BACKGROUND_FADE_MS.toInt()), label = "Artwork blend") { image ->
            if (image != null) {
                Box(Modifier.fillMaxSize()) {
                    Image(image.background.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    Box(Modifier.fillMaxSize().graphicsLayer { rotationZ = -.6f * frame }) {
                        Image(image.topLeft.asImageBitmap(), null,
                            Modifier.size(50.dp).graphicsLayer { rotationZ = 1.2f * frame }, contentScale = ContentScale.Crop)
                        Image(image.bottomRight.asImageBitmap(), null,
                            Modifier.align(Alignment.BottomEnd).size(50.dp).graphicsLayer { rotationZ = .67f * frame },
                            contentScale = ContentScale.Crop)
                    }
                }
            }
        }
        // Keep text legible on white artwork, especially the small labels near the bottom.
        val shade by animateFloatAsState(if (shallow) .46f else .34f, tween(300), label = "Contrast")
        Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(
            listOf(Color.Black.copy(shade), Color.Black.copy(shade + .13f)))))
    }
}
