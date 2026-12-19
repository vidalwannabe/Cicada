package com.vidalwannabe.cicada.ui.compose.player

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.BitmapImage
import coil3.imageLoader
import com.vidalwannabe.cicada.designsystem.effects.PlayerEffects
import com.vidalwannabe.cicada.designsystem.motion.PlayerMotion
import com.vidalwannabe.cicada.ui.components.background.BlendArtwork
import com.vidalwannabe.cicada.ui.components.background.loadBlendArtwork
import com.vidalwannabe.cicada.ui.compose.Cover
import com.vidalwannabe.cicada.ui.compose.LocalCatalogEnabled
import com.vidalwannabe.cicada.ui.compose.request
import kotlinx.coroutines.delay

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
            delay(PlayerMotion.BACKGROUND_FRAME_MS)
            frame = (frame + 1) % 36_000
        }
    }
    // The source is a 60px sample. Cap the blur buffer in pixels on high-density displays.
    val edge = with(androidx.compose.ui.platform.LocalDensity.current) { PlayerEffects.BUFFER_PX.toDp() }
    val radius = PlayerEffects.BLUR_PX
    val effect = remember(radius) { BlurEffect(radius, radius, TileMode.Mirror) }
    BoxWithConstraints(Modifier.fillMaxSize().background(PlayerEffects.fallback), contentAlignment = Alignment.Center) {
        val scale = maxOf(maxHeight, maxWidth) / edge
        Crossfade(art, Modifier.size(edge).graphicsLayer {
            scaleX = scale
            scaleY = scale
            renderEffect = effect
        }, PlayerMotion.background, label = "Artwork blend") { image ->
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
        val shade by animateFloatAsState(PlayerEffects.contrast(shallow), PlayerMotion.contrast, label = "Contrast")
        Box(Modifier.fillMaxSize().drawWithCache {
            val gradient = PlayerEffects.shade(shade)
            onDrawBehind { drawRect(gradient) }
        })
    }
}
