package com.vidalwannabe.cicada.gallery

import android.content.ContentResolver
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.CicadaMotion
import com.vidalwannabe.cicada.logic.enableEdgeToEdgeProperly
import com.vidalwannabe.cicada.ui.compose.Artwork
import com.vidalwannabe.cicada.ui.compose.CicadaTheme
import com.vidalwannabe.cicada.ui.compose.player.ArtworkBackdrop
import com.vidalwannabe.cicada.ui.compose.player.rememberBackdrop
import com.vidalwannabe.cicada.ui.compose.player.PlayerSlider

/** A separate launcher with local fixtures. Never connects to the user's playback session. */
class CicadaGalleryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdgeProperly()
        setContent { CicadaTheme { Gallery() } }
    }
}

private data class Sample(val title: String, val cover: Int)

private val samples = listOf(
    Sample("Maré baixa", R.drawable.cicada_mix_1),
    Sample("Vento sul", R.drawable.cicada_mix_2),
    Sample("A luz que atravessa a janela do quarto", R.drawable.cicada_mix_3),
    Sample("Entre prédios", R.drawable.cicada_mix_4)
)

@Composable
private fun Gallery() {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var running by rememberSaveable { mutableStateOf(true) }
    var volume by rememberSaveable { mutableFloatStateOf(.55f) }
    val sample = samples[index]
    val inset = dimensionResource(R.dimen.cicada_row_inset)
    val app = LocalContext.current.packageName
    val uri = remember(app, sample.cover) {
        Uri.Builder().scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
            .authority(app).appendPath(sample.cover.toString()).build()
    }
    Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())) {
        Text(stringResource(R.string.cicada_gallery),
            Modifier.padding(start = inset, top = 16.dp), fontSize = 26.sp)
        Text(stringResource(R.string.gallery_preview),
            Modifier.padding(horizontal = inset, vertical = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(Modifier.fillMaxWidth()) {
            Box(Modifier.matchParentSize().clipToBounds()) {
                ArtworkBackdrop(rememberBackdrop(com.vidalwannabe.cicada.ui.compose.Cover(uri, null)), running, shallow = false)
            }
            Column(
                Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val scale by animateFloatAsState(if (running) 1f else CicadaMotion.ARTWORK_PAUSED_SCALE,
                    tween(CicadaMotion.ARTWORK_SCALE_MS.toInt()), label = "Artwork")
                Artwork(sample.cover, Modifier.size(144.dp).scale(scale)
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.cicada_cover_radius_large))))
                Text(sample.title, Modifier.padding(horizontal = inset),
                    colorResource(R.color.cicada_player_foreground), fontSize = 20.sp)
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
                Row(
                    Modifier.fillMaxWidth().padding(start = 27.dp, end = 32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tint = colorResource(R.color.cicada_player_foreground).copy(alpha = .6f)
                    Icon(painterResource(R.drawable.ic_speaker_24dp), null, Modifier.size(20.dp), tint)
                    PlayerSlider(
                        value = volume, maximum = 1f, description = stringResource(R.string.gallery_volume),
                        onChange = { volume = it }, onFinished = {},
                        modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
                    )
                    Icon(painterResource(R.drawable.ic_speaker_wave_3_24dp), null, Modifier.size(24.dp), tint)
                }
                LyricsPreview()
            }
        }
        samples.forEachIndexed { i, item ->
            val selected = i == index
            Box(Modifier.fillMaxWidth().height(dimensionResource(R.dimen.list_height))
                .selectable(selected, onClick = { index = i })) {
                Row(
                    Modifier.fillMaxSize().padding(start = inset, end = 48.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val shape = RoundedCornerShape(dimensionResource(R.dimen.cicada_cover_radius_small))
                    Artwork(item.cover, Modifier.size(48.dp).clip(shape)
                        .border(1.dp, colorResource(R.color.contrast_colorOutline), shape))
                    Column(Modifier.padding(start = dimensionResource(R.dimen.cicada_row_cover_gap))) {
                        Text(item.title, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Cicada", color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                HorizontalDivider(Modifier.align(Alignment.BottomStart).padding(start = 90.dp), thickness = .5.dp,
                    color = colorResource(R.color.contrast_colorBackgroundContainer))
            }
        }
    }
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
        Text(line, Modifier.fillMaxWidth().padding(horizontal = 12.dp).clickable { active = i }
            .padding(horizontal = 12.5.dp, vertical = 18.dp).scale(.98f),
            color = colorResource(if (active == i) R.color.contrast_lyric_highlightColor else R.color.contrast_lyric_defaultColor),
            fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold)
    }
}
