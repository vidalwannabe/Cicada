package com.vidalwannabe.cicada.ui.compose.library

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.core.recommendation.*
import com.vidalwannabe.cicada.ui.compose.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val SmartRule.label get() = when (this) {
    SmartRule.NEVER_PLAYED -> R.string.smart_never
    SmartRule.MOST_PLAYED -> R.string.most_played
    SmartRule.RECENTLY_ADDED -> R.string.recently_added
    SmartRule.REDISCOVER -> R.string.home_rediscover
    SmartRule.FAVORITES -> R.string.home_favorites_playlist
    SmartRule.LOSSLESS -> R.string.lossless
}

@Composable
internal fun LibraryActions.SmartPage(route: Route, back: () -> Unit) {
    val store = remember(activity) { SmartPlaylists.get(activity) }
    val saved by store.rules.collectAsStateWithLifecycle()
    val engine = LocalRecommendations.current
    if (route.page == Page.SMART_LIST) {
        val rule = if (route.id == null) saved.find { it.name == route.title }
            else SmartRule.entries.find { it.name == route.id }?.let { SmartPlaylist(route.title.orEmpty(), it, limit = 500) }
        val tracks by produceState<List<androidx.media3.common.MediaItem>?>(null, engine, rule) {
            value = withContext(Dispatchers.Default) { rule?.let(engine::playlist).orEmpty() }
        }
        tracks?.let { SongBrowser(BrowserHeader(route.title.orEmpty(), back), it, naturalOrder = true) }
        return
    }
    var editor by rememberSaveable { mutableStateOf<String?>(null) }
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }
    LibraryPage(stringResource(R.string.smart_playlists), back) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp),
            contentPadding = PaddingValues(top = LocalHeaderInset.current + 10.dp, bottom = LocalPlayerInset.current + 16.dp)) {
            item {
                PreferenceRow(stringResource(R.string.smart_create), onClick = { editor = "" })
            }
            items(saved, key = { it.name }) { playlist ->
                PreferenceRow(playlist.name, onClick = { open(Route(Page.SMART_LIST, title = playlist.name)) }) {
                    var menu by remember { mutableStateOf(false) }
                    Box {
                        MusicIconButton(R.drawable.ic_ellipsis, R.string.library_more) { menu = true }
                        CicadaMenu(menu, { menu = false }) {
                            MenuAction({ Text(stringResource(R.string.library_edit)) }, { menu = false; editor = playlist.name })
                            MenuAction({ Text(stringResource(R.string.delete)) }, { menu = false; deleting = playlist.name }, showDivider = false)
                        }
                    }
                }
            }
            item { Section(stringResource(R.string.home_made_for_you)) }
            items(SmartRule.entries) { rule ->
                val title = stringResource(rule.label)
                PreferenceRow(title, onClick = { open(Route(Page.SMART_LIST, rule.name, title)) })
            }
        }
    }
    deleting?.let { name ->
        AlertDialog(onDismissRequest = { deleting = null }, title = { Text(stringResource(R.string.smart_remove, name)) },
            confirmButton = { MusicTextButton(R.string.delete) { store.delete(name); deleting = null } },
            dismissButton = { MusicTextButton(android.R.string.cancel) { deleting = null } })
    }
    editor?.let { name ->
        PlaylistEditor(saved.find { it.name == name } ?: SmartPlaylist(""), saved, engine,
            close = { editor = null }, save = { store.save(it); editor = null })
    }
}

@Composable
private fun PlaylistEditor(
    initial: SmartPlaylist, saved: List<SmartPlaylist>, engine: Recommendations,
    close: () -> Unit, save: (SmartPlaylist) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(initial.name) }
    var rule by rememberSaveable { mutableStateOf(initial.rule) }
    var genre by rememberSaveable { mutableStateOf(initial.genre) }
    var mood by rememberSaveable { mutableStateOf(initial.mood) }
    var decade by rememberSaveable { mutableStateOf(initial.decade) }
    var limit by rememberSaveable { mutableIntStateOf(initial.limit) }
    val duplicate = initial.name.isEmpty() && saved.any { it.name.equals(name.trim(), true) }
    AlertDialog(onDismissRequest = close,
        title = { Text(stringResource(if (initial.name.isEmpty()) R.string.smart_create else R.string.smart_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (initial.name.isEmpty()) MusicField(name, { name = it.take(100) }, stringResource(R.string.smart_name))
                else Text(initial.name, style = musicTypography.titleMedium)
                if (duplicate) Text(stringResource(R.string.smart_duplicate), color = MaterialTheme.colorScheme.error)
                ChoiceField(R.string.smart_rule, rule, SmartRule.entries, { stringResource(it.label) }) { rule = it }
                ChoiceField(R.string.dialog_genre, genre, engine.genres.keys.toList(), { it }) { genre = it }
                ChoiceField(R.string.catalog_mood, mood, Mood.entries, { stringResource(it.titleRes) }) { mood = it }
                ChoiceField(R.string.category_decades, decade, engine.decades.keys.toList(),
                    { stringResource(R.string.decade_title, it) }) { decade = it }
                ChoiceField(R.string.smart_limit, limit, listOf(10, 25, 50, 100, 250, 500), { it.toString() },
                    any = false) { limit = it ?: 50 }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank() && !duplicate,
                onClick = { save(SmartPlaylist(name, rule, genre, mood, decade, limit)) }) {
                Text(stringResource(R.string.smart_save))
            }
        }, dismissButton = { MusicTextButton(android.R.string.cancel, onClick = close) })
}

@Composable
private fun <T : Any> ChoiceField(
    label: Int, value: T?, options: List<T>, text: @Composable (T) -> String,
    any: Boolean = true, select: (T?) -> Unit
) {
    var show by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().heightIn(min = 46.dp).musicTap { show = true },
        verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(label), Modifier.weight(1f))
        Text(value?.let { text(it) } ?: stringResource(R.string.smart_any),
            Modifier.weight(1f, fill = false), color = MaterialTheme.colorScheme.primary)
    }
    if (show) AlertDialog(onDismissRequest = { show = false }, title = { Text(stringResource(label)) },
        text = {
            LazyColumn(Modifier.heightIn(max = 340.dp)) {
                if (any) item { Text(stringResource(R.string.smart_any),
                    Modifier.fillMaxWidth().musicTap { select(null); show = false }.padding(vertical = 14.dp)) }
                items(options) { option ->
                    Text(text(option), Modifier.fillMaxWidth().musicTap { select(option); show = false }.padding(vertical = 14.dp),
                        color = if (option == value) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                }
            }
        }, confirmButton = { MusicTextButton(android.R.string.cancel) { show = false } })
}
