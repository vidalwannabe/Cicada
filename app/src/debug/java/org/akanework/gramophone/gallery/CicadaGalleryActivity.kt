package org.akanework.gramophone.gallery

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.constraintlayout.widget.ConstraintLayout
import coil3.load
import com.google.android.material.slider.OverlaySlider
import org.akanework.gramophone.R
import org.akanework.gramophone.designsystem.CicadaMotion
import org.akanework.gramophone.ui.components.BlendView

/** A separate launcher with local fixtures. Never connects to the user's playback session. */
class CicadaGalleryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Gallery() }
    }
}

private data class Sample(val title: String, val cover: Int)

private val samples = listOf(
    Sample("Maré baixa", R.drawable.accord_mix_1),
    Sample("Vento sul", R.drawable.accord_mix_2),
    Sample("A luz que atravessa a janela do quarto", R.drawable.accord_mix_3),
    Sample("Entre prédios", R.drawable.accord_mix_4)
)

@Composable
private fun Gallery() {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var running by rememberSaveable { mutableStateOf(true) }
    val sample = samples[index]
    val inset = dimensionResource(R.dimen.cicada_row_inset)
    Column(
        Modifier.fillMaxSize().background(colorResource(R.color.contrast_colorBackground))
            .safeDrawingPadding().verticalScroll(rememberScrollState())
    ) {
        Text(
            stringResource(R.string.cicada_gallery),
            Modifier.padding(start = inset, top = 16.dp),
            colorResource(R.color.contrast_colorOnSurface), fontSize = 26.sp
        )
        Text(
            stringResource(R.string.gallery_preview),
            Modifier.padding(horizontal = inset, vertical = 12.dp),
            colorResource(R.color.contrast_colorOnSurfaceSecondary)
        )
        Box(Modifier.fillMaxWidth().background(Color.Black)) {
            AndroidView(
                factory = { BlendView(it) },
                modifier = Modifier.matchParentSize(),
                update = { view ->
                    if (view.tag != sample.cover) {
                        view.tag = sample.cover
                        val app = view.context.packageName
                        view.setImageUri(Uri.parse("android.resource://$app/${sample.cover}"))
                    }
                    if (running) view.startRotationAnimation() else view.stopRotationAnimation()
                }
            )
            Column(
                Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Artwork(sample, running)
                Text(
                    sample.title, Modifier.padding(horizontal = inset),
                    colorResource(R.color.cicada_player_foreground), fontSize = 20.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Control(R.drawable.ic_apple_previous, R.string.gallery_previous) {
                        index = (index + samples.lastIndex) % samples.size
                    }
                    Control(
                        if (running) R.drawable.ic_apple_pause else R.drawable.ic_apple_play,
                        if (running) R.string.gallery_pause else R.string.gallery_play
                    ) { running = !running }
                    Control(R.drawable.ic_apple_next, R.string.gallery_next) {
                        index = (index + 1) % samples.size
                    }
                }
                AndroidView(
                    factory = { context ->
                        ConstraintLayout(context).apply {
                            LayoutInflater.from(context).inflate(R.layout.player_volume, this, true)
                            findViewById<OverlaySlider>(R.id.slider_volume).apply {
                                value = 0.55f
                                contentDescription = context.getString(R.string.gallery_volume)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                LyricsPreview()
            }
        }
        samples.forEachIndexed { i, item ->
            AndroidView(
                modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.list_height)),
                factory = { context ->
                    LayoutInflater.from(context).inflate(R.layout.adapter_list_card, null).apply {
                        findViewById<TextView>(R.id.title).text = item.title
                        findViewById<TextView>(R.id.artist).text = "Cicada"
                        findViewById<ImageView>(R.id.cover).load(item.cover)
                        findViewById<View>(R.id.more).visibility = View.GONE
                        setOnClickListener { index = i }
                    }
                },
                update = { it.isSelected = i == index }
            )
        }
    }
}

@Composable
private fun Artwork(sample: Sample, running: Boolean) {
    val scale by animateFloatAsState(
        if (running) 1f else CicadaMotion.ARTWORK_PAUSED_SCALE,
        tween(CicadaMotion.ARTWORK_SCALE_MS.toInt()), label = "Artwork"
    )
    AndroidView(
        factory = { ImageView(it).apply { scaleType = ImageView.ScaleType.CENTER_CROP } },
        modifier = Modifier.size(144.dp).scale(scale)
            .clip(RoundedCornerShape(dimensionResource(R.dimen.cicada_cover_radius_large))),
        update = { image ->
            if (image.tag != sample.cover) {
                image.tag = sample.cover
                image.load(sample.cover)
            }
        }
    )
}

@Composable
private fun Control(icon: Int, label: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(painterResource(icon), stringResource(label), tint = Color.White)
    }
}

@Composable
private fun LyricsPreview() {
    var active by rememberSaveable { mutableIntStateOf(0) }
    listOf("A cidade canta", "E a noite escuta").forEachIndexed { i, line ->
        AndroidView(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            factory = { context ->
                LayoutInflater.from(context).inflate(R.layout.lyric_common, null).apply {
                    findViewById<TextView>(R.id.lyric_text).text = line
                    setOnClickListener { active = i }
                }
            },
            update = { row ->
                val color = if (active == i) R.color.contrast_lyric_highlightColor
                    else R.color.contrast_lyric_defaultColor
                row.findViewById<TextView>(R.id.lyric_text).setTextColor(row.context.getColor(color))
            }
        )
    }
}
