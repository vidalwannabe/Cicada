package com.vidalwannabe.cicada.ui.compose.library

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.*
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.media3.common.MediaItem
import kotlinx.coroutines.*
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.*
import androidx.activity.compose.BackHandler
import com.vidalwannabe.cicada.ui.fragments.RankedResults
import com.vidalwannabe.cicada.ui.fragments.matchQuery
import com.vidalwannabe.cicada.ui.fragments.SearchCandidates
import org.json.JSONArray
import com.vidalwannabe.cicada.designsystem.layouts.PageMargin
import com.vidalwannabe.cicada.designsystem.layouts.Layout
import com.vidalwannabe.cicada.designsystem.layouts.LibraryFastScroll
import com.vidalwannabe.cicada.designsystem.navigation.LocalHeaderInset
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.inputs.MusicField
import com.vidalwannabe.cicada.designsystem.components.inputs.SegmentedPicker
import com.vidalwannabe.cicada.designsystem.components.rows.Section
import com.vidalwannabe.cicada.designsystem.components.rows.ListDivider
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicTextButton

private data class Results(
    val query: String,
    val artists: RankedResults<Store.Artist>,
    val albums: RankedResults<Store.Album>,
    val tracks: RankedResults<MediaItem>
)

internal fun rememberSearch(history: List<String>, query: String): List<String> {
    if (query.isBlank() || history.firstOrNull() == query) return history
    return listOf(query) + history.filterNot { it.equals(query, true) }.take(19)
}

@Composable
internal fun LibraryActions.Search(active: Boolean, general: @Composable RowScope.() -> Unit) {
    val artists = library.artistItemList.observeValue().orEmpty()
    val albums = library.albumItemList.observeValue().orEmpty()
    val songs = library.mediaItemList.observeValue().orEmpty()
    val prefs = remember { activity.getSharedPreferences("recent_searches", Context.MODE_PRIVATE) }
    var history by remember {
        val saved = JSONArray(prefs.getString("queries", "[]"))
        mutableStateOf(List(saved.length()) { saved.getString(it) })
    }
    fun update(next: List<String>) {
        if (next == history) return
        history = next
        prefs.edit { putString("queries", JSONArray(next).toString()) }
    }
    var input by rememberSaveable { mutableStateOf("") }
    val query = input.trim()
    var searching by rememberSaveable { mutableStateOf(false) }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    var pending by rememberSaveable { mutableStateOf(false) }
    val manager = LocalFocusManager.current
    fun submit() {
        update(rememberSearch(history, query))
        pending = false
    }
    LaunchedEffect(query, pending) {
        if (pending) {
            delay(1000)
            submit()
        }
    }
    val artistCandidates = remember(artists) { SearchCandidates(artists) }
    val albumCandidates = remember(albums) { SearchCandidates(albums) }
    val songCandidates = remember(songs) { SearchCandidates(songs) }
    val result by produceState<Results?>(null, query, artistCandidates, albumCandidates, songCandidates) {
        if (query.isBlank()) {
            value = null
            return@produceState
        }
        value = withContext(Dispatchers.Default) {
            Results(
                query,
                artistCandidates.rank(query) {
                    ensureActive()
                    it.title.matchQuery(query)
                },
                albumCandidates.rank(query) {
                    ensureActive()
                    it.title.matchQuery(query) { it.artist?.contains(query, true) == true }
                },
                songCandidates.rank(query) {
                    ensureActive()
                    val meta = it.mediaMetadata
                    meta.title.matchQuery(query) {
                        meta.albumTitle?.contains(query, true) == true || meta.artist?.contains(query, true) == true
                    }
                }
            )
        }
    }
    val selection = LocalSongSelection.current
    fun cancel() {
        input = ""
        pending = false
        manager.clearFocus()
        filter = 0
        searching = false
    }
    BackHandler(active && searching && !selection.active, onBack = ::cancel)
    val state = rememberLazyGridState()
    var displayedQuery by rememberSaveable { mutableStateOf(query) }
    LaunchedEffect(query, filter) {
        if (displayedQuery != query) selection.close()
        if (displayedQuery != query || state.firstVisibleItemIndex > 0) state.scrollToItem(0)
        displayedQuery = query
    }
    LibraryPage(stringResource(R.string.search), actions = general, hideTitle = searching) {
        Spacer(Modifier.height(LocalHeaderInset.current))
        if (!selection.active) {
            Row(Modifier.padding(horizontal = PageMargin).heightIn(min = 49.dp), verticalAlignment = Alignment.CenterVertically) {
                MusicField(input, {
                    if (input != it) pending = it.isNotBlank()
                    input = it
                    searching = true
                }, stringResource(R.string.search_prompt), Modifier.weight(1f), search = true,
                    onFocus = { if (it) searching = true }, onSubmit = { submit(); manager.clearFocus() })
                androidx.compose.animation.AnimatedVisibility(searching) {
                    MusicTextButton(android.R.string.cancel, Modifier.padding(start = 10.dp), onClick = ::cancel)
                }
            }
        }
        if (!searching || (query.isBlank() && history.isEmpty())) {
            BrowseCategories()
            return@LibraryPage
        }
        val labels = listOf(R.string.search_everything, R.string.category_artists, R.string.category_albums, R.string.category_songs)
        if (query.isNotBlank() && !selection.active) {
            Box(Modifier.fillMaxWidth().padding(horizontal = PageMargin)) {
                SegmentedPicker(labels.map { stringResource(it) }, filter) { filter = it }
            }
        }
        Box(Modifier.fillMaxSize().imePadding()) {
            LazyVerticalGrid(GridCells.Fixed(1), state = state,
                contentPadding = PaddingValues(bottom = LocalPlayerInset.current + 10.dp)) {
                if (query.isBlank() && history.isNotEmpty()) {
                    item {
                        Row(Modifier.fillMaxWidth().padding(horizontal = PageMargin),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.recent_searches), Modifier.weight(1f),
                                style = musicTypography.headlineSmall)
                            MusicTextButton(R.string.clear_history) { update(emptyList()) }
                        }
                    }
                    itemsIndexed(history, key = { _, term -> term }) { index, term ->
                        Row(Modifier.fillMaxWidth().musicTap {
                            input = term
                            pending = true
                            manager.clearFocus()
                        }.padding(start = PageMargin, end = PageMargin - 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(term, Modifier.weight(1f), style = musicTypography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                            Icon(painterResource(R.drawable.ic_close), stringResource(R.string.remove_query, term),
                                Modifier.size(44.dp).musicTap { update(history - term) }.padding(14.dp),
                                MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (index < history.lastIndex) ListDivider()
                    }
                }
                result?.takeIf { it.query == query }?.let { matches ->
                    val groups = listOf(R.string.category_artists to matches.artists, R.string.category_albums to matches.albums,
                        R.string.category_songs to matches.tracks).sortedBy { it.second.best }.filter {
                        it.second.items.isNotEmpty() && (filter == 0 || labels[filter] == it.first)
                    }
                    if (groups.isEmpty()) item {
                        Column(Modifier.fillMaxWidth().padding(horizontal = PageMargin, vertical = 54.dp),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(painterResource(R.drawable.tab_search), null, Modifier.size(42.dp),
                                MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(stringResource(R.string.search_no_results, query), Modifier.padding(top = 12.dp),
                                style = musicTypography.titleLarge,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                    groups.forEach { (label, _) ->
                        if (filter == 0) item { Section(stringResource(label), 18.dp) }
                        when (label) {
                            R.string.category_songs -> itemsIndexed(matches.tracks.items) { index, _ ->
                                TrackRow(matches.tracks.items, index, beforePlay = { submit(); manager.clearFocus() })
                            }
                            else -> {
                                val artists = label == R.string.category_artists
                                val results = if (artists) matches.artists.items else matches.albums.items
                                val layout = if (artists) Layout.ARTIST_LIST else Layout.LIST
                                itemsIndexed(results) { index, group ->
                                    GroupRow(group, layout, showDivider = index < results.lastIndex) {
                                        submit()
                                        open(group.route())
                                    }
                                }
                            }
                        }
                    }
                }
            }
            val count by remember(state) { derivedStateOf { state.layoutInfo.totalItemsCount } }
            LibraryFastScroll(state, count, columns = 1, hint = { null },
                modifier = Modifier.align(Alignment.CenterEnd).padding(bottom = LocalPlayerInset.current))
        }
    }
}
