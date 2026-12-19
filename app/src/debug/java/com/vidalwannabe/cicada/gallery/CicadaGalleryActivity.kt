package com.vidalwannabe.cicada.gallery

import android.content.ContentResolver
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.designsystem.components.artwork.Artwork
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicIconButton
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicSwitch
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicTextButton
import com.vidalwannabe.cicada.designsystem.components.buttons.PlayActions
import com.vidalwannabe.cicada.designsystem.components.cards.AlbumPortrait
import com.vidalwannabe.cicada.designsystem.components.cards.GridCard
import com.vidalwannabe.cicada.designsystem.components.cards.GridCoverShape
import com.vidalwannabe.cicada.designsystem.components.dialogs.CicadaDialog
import com.vidalwannabe.cicada.designsystem.components.inputs.MusicField
import com.vidalwannabe.cicada.designsystem.components.inputs.SegmentedPicker
import com.vidalwannabe.cicada.designsystem.components.menus.CicadaMenu
import com.vidalwannabe.cicada.designsystem.components.menus.MenuAction
import com.vidalwannabe.cicada.designsystem.components.menus.MenuPreview
import com.vidalwannabe.cicada.designsystem.components.player.PlayerButton
import com.vidalwannabe.cicada.designsystem.components.player.PlayerSlider
import com.vidalwannabe.cicada.designsystem.components.rows.MediaRow
import com.vidalwannabe.cicada.designsystem.components.rows.Section
import com.vidalwannabe.cicada.designsystem.components.rows.ShelfHeading
import com.vidalwannabe.cicada.designsystem.components.sheets.CicadaSheet
import com.vidalwannabe.cicada.designsystem.components.sheets.SheetHost
import com.vidalwannabe.cicada.designsystem.components.sheets.SheetVariant
import com.vidalwannabe.cicada.designsystem.effects.BarGlass
import com.vidalwannabe.cicada.designsystem.effects.GlassSurface
import com.vidalwannabe.cicada.designsystem.effects.recordBackdrop
import com.vidalwannabe.cicada.designsystem.foundation.CicadaTheme
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.layouts.Layout
import com.vidalwannabe.cicada.designsystem.layouts.PageMargin
import com.vidalwannabe.cicada.designsystem.motion.PlayerMotion
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.logic.enableEdgeToEdgeProperly
import com.vidalwannabe.cicada.ui.CicadaActivity
import com.vidalwannabe.cicada.ui.compose.player.ArtworkBackdrop
import com.vidalwannabe.cicada.ui.compose.player.rememberBackdrop

/** A separate launcher with local fixtures. Never connects to the user's playback session. */
class CicadaGalleryActivity : CicadaActivity() {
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
    var page by rememberSaveable { mutableIntStateOf(0) }
    var enlarged by rememberSaveable { mutableStateOf(false) }
    val density = LocalDensity.current
    val inset = PageMargin
    var variant by remember { mutableStateOf<SheetVariant?>(null) }
    val previewDensity = Density(density.density, if (enlarged) 1.4f else density.fontScale)
    SheetHost(visible = variant != null, sheet = {
        CompositionLocalProvider(LocalDensity provides previewDensity) {
            variant?.let { SampleSheet(it) { variant = null } }
        }
    }) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = inset), verticalAlignment = Alignment.CenterVertically) {
                Text("Cicada", Modifier.weight(1f), style = musicTypography.headlineLarge)
                TextButton({ enlarged = !enlarged }) { Text(if (enlarged) "Aa 140%" else "Aa 100%") }
            }
            Box(Modifier.padding(horizontal = inset)) {
                SegmentedPicker(listOf("Controles", "Biblioteca", "Player"), page) { page = it }
            }
            CompositionLocalProvider(LocalDensity provides previewDensity) {
                key(page) {
                    when (page) {
                        0 -> Controls { variant = it }
                        1 -> LibraryPreview()
                        else -> PlaybackPreview()
                    }
                }
            }
        }
    }
}

@Composable
private fun Controls(open: (SheetVariant) -> Unit) {
    var favorite by rememberSaveable { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    var dialog by remember { mutableStateOf(false) }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    val filters = listOf(R.string.category_songs, R.string.category_artists, R.string.category_albums,
        R.string.category_playlists).map { stringResource(it) }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = PageMargin)) {
        Section("Ações", inset = 0.dp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            MusicIconButton(if (favorite) R.drawable.ic_star_filled else R.drawable.ic_star,
                R.string.playlist_add_favorite) { favorite = !favorite }
            MusicIconButton(R.drawable.ic_music_plus, R.string.playlist_new) { open(SheetVariant.Expanded) }
            Box {
                MusicIconButton(R.drawable.ic_ellipsis, R.string.player_more) { menu = true }
                CicadaMenu(menu, { menu = false }) {
                    MenuPreview(samples.first().cover, samples.first().title, "Cicada")
                    MenuAction({ Text(stringResource(R.string.playlist_add_to)) }, {
                        menu = false
                        open(SheetVariant.Compact)
                    }, icon = R.drawable.ic_music_plus)
                    MenuAction({ Text("Favorita") }, { favorite = !favorite; menu = false },
                        checked = favorite, showDivider = false)
                }
            }
            Spacer(Modifier.weight(1f))
            Box(Modifier.musicTap { favorite = !favorite }) { MusicSwitch(favorite) }
        }
        PlayActions(true) { dialog = true }
        Spacer(Modifier.height(8.dp))
        PlayActions(false) {}
        Section("Painéis", inset = 0.dp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            MusicTextButton(R.string.playlist_add_to) { open(SheetVariant.Compact) }
            MusicTextButton(R.string.playlist_new) { open(SheetVariant.Expanded) }
        }
        MusicField(query, { query = it }, stringResource(R.string.search), search = true)
        SegmentedPicker(filters, filter) { filter = it }
        Section("Vidro", inset = 0.dp)
        val layer = rememberGraphicsLayer()
        Box(Modifier.fillMaxWidth().height(156.dp).clip(GridCoverShape)) {
            Artwork(samples[filter].cover, Modifier.matchParentSize().recordBackdrop(layer))
            BarGlass(Modifier.matchParentSize(), layer, GlassSurface.Header, fadeHeight = 148.dp)
        }
        Spacer(Modifier.height(20.dp))
    }
    if (dialog) CicadaDialog({ dialog = false }, { Text("Prévia sem áudio") },
        { MusicTextButton(R.string.library_done) { dialog = false } })
}

@Composable
private fun SampleSheet(type: SheetVariant, dismiss: () -> Unit) {
    var filter by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    val filters = listOf(R.string.category_songs, R.string.category_artists, R.string.category_albums,
        R.string.category_playlists).map { stringResource(it) }
    var close by remember { mutableStateOf(false) }
    CicadaSheet(type, dismiss, closeRequested = close) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            MusicTextButton(android.R.string.cancel) { close = true }
            MusicTextButton(R.string.library_done, bold = true) { close = true }
        }
        if (type == SheetVariant.Expanded) {
            MusicField(query, { query = it }, stringResource(R.string.search), search = true)
            SegmentedPicker(filters, filter) { filter = it }
        }
        LazyColumn {
            items(if (type == SheetVariant.Compact) 4 else 24) { i ->
                val item = samples[i % samples.size]
                MediaRow(item.title, "Cicada", item.cover, Layout.COMPACT_LIST,
                    { close = true }, { close = true }, playlist = true)
            }
            item { Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)) }
        }
    }
}

@Composable
private fun LibraryPreview() {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var editing by rememberSaveable { mutableStateOf(false) }
    val sample = samples[selected]
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Row(Modifier.padding(horizontal = PageMargin), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            samples.take(2).forEachIndexed { i, item ->
                GridCard(item.title, "Cicada", item.cover, Modifier.weight(1f).musicTap { selected = i },
                    favorite = selected == i)
            }
        }
        Box(Modifier.padding(horizontal = PageMargin)) {
            ShelfHeading("Músicas") { editing = !editing }
        }
        samples.forEachIndexed { i, item ->
            MediaRow(item.title, "Cicada", item.cover, Layout.COMPACT_LIST, { selected = i },
                { editing = !editing }, track = true, editing = editing, checked = i == selected,
                favorite = i == selected, current = i == selected)
        }
        Box(Modifier.padding(horizontal = PageMargin, vertical = 14.dp)) {
            AlbumPortrait(sample.cover, 170.dp, sample.title, "Cicada", 2025)
        }
    }
}

@Composable
private fun PlaybackPreview() {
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
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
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
                val scale by animateFloatAsState(if (running) 1f else PlayerMotion.PAUSED_SCALE,
                    PlayerMotion.artworkScale, label = "Artwork")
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
            MediaRow(item.title, "Cicada", item.cover, Layout.COMPACT_LIST,
                { index = i }, { index = i }, track = true, current = index == i)
        }
    }
}

@Composable
private fun Control(icon: Int, label: Int, onClick: () -> Unit) {
    PlayerButton(icon, label, 24.dp, onClick = onClick)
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
