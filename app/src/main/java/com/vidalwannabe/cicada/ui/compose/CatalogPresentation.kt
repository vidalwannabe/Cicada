package com.vidalwannabe.cicada.ui.compose

import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.core.catalog.*
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.vidalwannabe.cicada.logic.getFile
import com.vidalwannabe.cicada.logic.utils.FlacReader
import com.vidalwannabe.cicada.logic.utils.Note
import com.vidalwannabe.cicada.logic.utils.text
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicTextButton

internal val LocalCatalogEnabled = compositionLocalOf { true }

// Album thumbnails can exist as MediaStore URIs even if no artwork can be read.
internal data class Cover(
    val local: Any?, val catalog: CatalogKey?, val alternate: Uri? = null, val audio: Uri? = null,
    val version: Long = 0L
)

private fun MediaItem.artVersion(): Long {
    val extras = mediaMetadata.extras ?: return 0L
    return extras.getLong("ArtworkVersion") * 31L + extras.getLong("ModifiedDate")
}

internal fun MediaItem.trackKey(): CatalogKey? {
    val meta = mediaMetadata
    val artist = meta.extras?.getStringArray("Artists")?.firstOrNull().tag()
        ?: meta.artist.tag() ?: meta.albumArtist.tag() ?: return null
    val title = meta.title.tag() ?: return null
    return CatalogKey(artist, meta.albumTitle.tag(), title)
}

internal fun MediaItem.cover(): Cover {
    val meta = mediaMetadata
    val artist = meta.extras?.getStringArray("AlbumArtists")?.firstOrNull().tag()
        ?: meta.albumArtist.tag() ?: meta.artist.tag()
    val album = meta.albumTitle.tag()
    return Cover(meta.artworkData ?: meta.artworkUri,
        if (artist != null && album != null) CatalogKey(artist, album) else trackKey(),
        alternate = meta.artworkUri.takeIf { meta.artworkData != null },
        audio = localConfiguration?.uri, version = artVersion())
}

internal fun Store.Album.coverModel(): Cover {
    val first = songList.firstOrNull()
    val artistName = artist.tag() ?: first?.mediaMetadata?.albumArtist.tag() ?: first?.mediaMetadata?.artist.tag()
    val album = title.tag()
    val uri = first?.mediaMetadata?.artworkUri
    return Cover(first?.mediaMetadata?.artworkData ?: cover ?: uri,
        if (album != null && artistName != null) CatalogKey(artistName, album) else first?.cover()?.catalog,
        uri.takeIf { cover != null && it != cover }, first?.localConfiguration?.uri, first?.artVersion() ?: 0L)
}

internal fun Store.Artist.portrait() = Cover(null, title.tag()?.let { CatalogKey(it) })

@Composable
internal fun catalogInfo(key: CatalogKey?): CatalogInfo? {
    if (key == null || !LocalCatalogEnabled.current) return null
    val repo = CatalogRepository.get(LocalContext.current)
    val language = LocalConfiguration.current.locales[0].language
    return key(key, language) {
        val result by produceState<CatalogInfo?>(null) {
            value = repo.info(key, language)
        }
        result
    }
}

@Composable
internal fun AlbumDescription(text: String, online: Boolean, modifier: Modifier = Modifier) {
    var open by rememberSaveable(text) { mutableStateOf(false) }
    var clipped by remember(text) { mutableStateOf(false) }
    var lastLineTop by remember(text) { mutableFloatStateOf(0f) }
    var labelWidth by remember { mutableIntStateOf(0) }
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    Column(modifier.fillMaxWidth().animateContentSize()) {
        if (open) {
            Text(text, style = musicTypography.bodyMedium, color = secondary)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                MusicTextButton(R.string.catalog_less) { open = false }
                Spacer(Modifier.weight(1f))
                if (online) Text(stringResource(R.string.catalog_source), style = musicTypography.bodySmall,
                    color = secondary)
            }
        } else {
            val expand = if (clipped || online) Modifier.musicTap(scale = 1f) { open = true } else Modifier
            Box(Modifier.fillMaxWidth().then(expand)) {
                // Fade only the last line, reserving the measured width of the localized label.
                val fade = if (!clipped) Modifier else Modifier
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        val end = (labelWidth + 4.dp.toPx()).coerceAtMost(size.width)
                        val width = (end + 32.dp.toPx()).coerceAtMost(size.width)
                        val rtl = layoutDirection == LayoutDirection.Rtl
                        val x = if (rtl) 0f else size.width - width
                        val gradient = Brush.horizontalGradient(
                            listOf(Color.Black, Color.Transparent),
                            startX = if (rtl) width else x,
                            endX = if (rtl) end else size.width - end
                        )
                        drawRect(gradient, Offset(x, lastLineTop), Size(width, size.height - lastLineTop),
                            blendMode = BlendMode.DstIn)
                    }
                Text(text, modifier = Modifier.fillMaxWidth().then(fade), style = musicTypography.bodyMedium,
                    color = secondary, maxLines = 2, overflow = TextOverflow.Clip,
                    onTextLayout = { layout ->
                        clipped = layout.hasVisualOverflow
                        lastLineTop = layout.getLineTop(layout.lineCount - 1)
                    })
                if (clipped) Text(stringResource(R.string.catalog_more).uppercase(),
                    Modifier.align(Alignment.BottomEnd).onSizeChanged { labelWidth = it.width },
                    color = MaterialTheme.colorScheme.onSurface, style = musicTypography.bodySmall,
                    fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

@Composable
internal fun EditorialText(text: String, online: Boolean, modifier: Modifier = Modifier) {
    var open by rememberSaveable(text) { mutableStateOf(false) }
    var truncates by remember(text) { mutableStateOf(false) }
    Column(modifier.fillMaxWidth().animateContentSize()) {
        Text(text, style = musicTypography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (open) Int.MAX_VALUE else 3, overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (!open) truncates = it.hasVisualOverflow })
        if (truncates || online) Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            if (truncates) MusicTextButton(if (open) R.string.catalog_less else R.string.catalog_more) { open = !open }
            Spacer(Modifier.weight(1f))
            if (online) Text(stringResource(R.string.catalog_source), Modifier.padding(vertical = 5.dp),
                style = musicTypography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun embeddedNote(tracks: List<MediaItem>, note: Note): String? {
    val source = remember(tracks, note) { tracks.firstOrNull { it.mediaMetadata.extras?.getBoolean(note.flag) == true } }
        ?: return null
    val text by produceState<String?>(null, source, note) {
        value = withContext(Dispatchers.IO) {
            source.getFile()?.let { FlacReader.read(it)?.tags?.text(note) }
        }
    }
    return text
}
