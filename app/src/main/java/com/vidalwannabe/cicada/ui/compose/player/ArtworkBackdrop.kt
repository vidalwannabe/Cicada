package com.vidalwannabe.cicada.ui.compose.player

import coil3.BitmapImage
import coil3.imageLoader
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.drawWithCache
import com.vidalwannabe.cicada.ui.compose.Cover
import com.vidalwannabe.cicada.ui.compose.request
import com.vidalwannabe.cicada.ui.compose.LocalCatalogEnabled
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
import com.vidalwannabe.cicada.designsystem.CicadaMotion
import com.vidalwannabe.cicada.ui.components.background.BlendArtwork
import com.vidalwannabe.cicada.ui.components.background.loadBlendArtwork

@Composable
internal fun rememberBackdrop(cover: Cover): BlendArtwork? {
    val context = LocalContext.current
    val online = LocalCatalogEnabled.current
    val art by produceState<BlendArtwork?>(null, cover, online) {
        val request = cover.request(context, online).size(128).build()
        val image = context.imageLoader.execute(request).image as? BitmapImage
        value = image?.bitmap?.loadBlendArtwork(value)
    }
    return art
}

@Composable
internal fun ArtworkBackdrop(art: BlendArtwork?, playing: Boolean, shallow: Boolean) {
    var frame by remember { mutableIntStateOf(0) }
    val moving = playing && android.animation.ValueAnimator.areAnimatorsEnabled()
    LaunchedEffect(moving, art) {
        while (moving && art != null) {
            delay(CicadaMotion.BACKGROUND_FRAME_MS)
            frame = (frame + 1) % 36_000
        }
    }
    // The source is a 60px sample. Cap the blur buffer in pixels on high-density displays.
    val edge = with(androidx.compose.ui.platform.LocalDensity.current) { 120.toDp() }
    val radius = 120f * .22f
    val effect = remember(radius) { BlurEffect(radius, radius, TileMode.Mirror) }
    BoxWithConstraints(Modifier.fillMaxSize().background(Brush.linearGradient(
        listOf(Color(0xFF5B5158), Color(0xFF333136), Color(0xFF2A292D)))), contentAlignment = Alignment.Center) {
        val scale = maxOf(maxHeight, maxWidth) / edge
        Crossfade(art, Modifier.size(edge).graphicsLayer {
            scaleX = scale
            scaleY = scale
            renderEffect = effect
        }, tween(CicadaMotion.BACKGROUND_FADE_MS.toInt()), label = "Artwork blend") { image ->
            if (image != null) {
                Box(Modifier.fillMaxSize()) {
                    Image(image.background.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    Box(Modifier.fillMaxSize().graphicsLayer { rotationZ = -.18f * frame }) {
                        Image(image.topLeft.asImageBitmap(), null,
                            Modifier.size(edge / 2).graphicsLayer { rotationZ = .25f * frame }, contentScale = ContentScale.Crop)
                        Image(image.bottomRight.asImageBitmap(), null,
                            Modifier.align(Alignment.BottomEnd).size(edge / 2).graphicsLayer { rotationZ = .13f * frame },
                            contentScale = ContentScale.Crop)
                    }
                }
            }
        }
        // Keep text legible on white artwork, especially the small labels near the bottom.
        val shade by animateFloatAsState(if (shallow) .46f else .31f, tween(300), label = "Contrast")
        Box(Modifier.fillMaxSize().drawWithCache {
            val gradient = Brush.verticalGradient(
                0f to Color.Black.copy(shade),
                .42f to Color.Black.copy(shade - .025f),
                .65f to Color.Black.copy(shade + .13f),
                1f to Color(0xFF080509).copy(shade + .28f)
            )
            onDrawBehind { drawRect(gradient) }
        })
    }
}
