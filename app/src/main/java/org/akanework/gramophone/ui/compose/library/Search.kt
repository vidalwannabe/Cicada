package org.akanework.gramophone.ui.compose.library

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.*
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.media3.common.MediaItem
import kotlinx.coroutines.*
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.utils.MediaStoreUtils as Store
import org.akanework.gramophone.ui.compose.observeValue
import org.akanework.gramophone.ui.fragments.RankedResults
import org.akanework.gramophone.ui.fragments.matchQuery
import org.akanework.gramophone.ui.fragments.rankMatches
import org.json.JSONArray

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
internal fun LibraryActions.Search() {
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
    var input by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    val query = input.text.trim()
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
    val result by produceState<Results?>(null, query, artists, albums, songs) {
        value = null
        if (query.isBlank()) return@produceState
        value = withContext(Dispatchers.Default) {
            Results(
                query,
                artists.rankMatches {
                    ensureActive()
                    it.title.matchQuery(query)
                },
                albums.rankMatches {
                    ensureActive()
                    it.title.matchQuery(query) { it.artist?.contains(query, true) == true }
                },
                songs.rankMatches {
                    ensureActive()
                    val meta = it.mediaMetadata
                    meta.title.matchQuery(query) {
                        meta.albumTitle?.contains(query, true) == true || meta.artist?.contains(query, true) == true
                    }
                }
            )
        }
    }
    val focus = remember { FocusRequester() }
    Row(Modifier.padding(horizontal = PageMargin, vertical = 6.dp)
        .fillMaxWidth().background(colorResource(R.color.contrast_colorBackgroundElevated), RoundedCornerShape(10.dp))
        .heightIn(min = 40.dp).clickable { focus.requestFocus() }.padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(R.drawable.ic_search), null, Modifier.size(21.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        BasicTextField(input, {
            if (it.text != input.text) pending = it.text.isNotBlank()
            input = it
        }, Modifier.weight(1f).padding(start = 8.dp).focusRequester(focus),
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurface),
            singleLine = true,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { submit(); manager.clearFocus() }),
            decorationBox = { edit ->
                Box {
                    if (input.text.isEmpty()) Text(stringResource(R.string.song_artist_album),
                        color = colorResource(R.color.contrast_colorOnSurfaceFainted), fontSize = 17.sp)
                    edit()
                }
            })
        if (input.text.isNotEmpty()) IconButton({
            input = TextFieldValue()
            pending = false
            focus.requestFocus()
        }, Modifier.size(40.dp)) {
            Icon(painterResource(R.drawable.ic_close), stringResource(R.string.search_clear),
                Modifier.size(18.dp).background(MaterialTheme.colorScheme.onSurface.copy(.45f),
                    androidx.compose.foundation.shape.CircleShape).padding(2.dp),
                tint = MaterialTheme.colorScheme.surface)
        }
    }
    val state = rememberLazyGridState()
    var displayedQuery by rememberSaveable { mutableStateOf(query) }
    val selection = LocalSongSelection.current
    LaunchedEffect(query) {
        if (displayedQuery != query) {
            selection.close()
            state.scrollToItem(0)
        }
        displayedQuery = query
    }
    val count by remember { derivedStateOf { state.layoutInfo.totalItemsCount } }
    Box(Modifier.fillMaxSize().imePadding()) {
        LazyVerticalGrid(GridCells.Fixed(1), state = state, contentPadding = PaddingValues(bottom = LocalPlayerInset.current + 10.dp)) {
            if (query.isBlank() && history.isNotEmpty()) {
                item {
                    Row(Modifier.fillMaxWidth().padding(end = PageMargin - 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Section(stringResource(R.string.recent_searches))
                        TextButton({ update(emptyList()) }) { Text(stringResource(R.string.clear_history)) }
                    }
                }
                items(history, key = { it }) { term ->
                    Row(Modifier.fillMaxWidth().clickable {
                        input = TextFieldValue(term, TextRange(term.length))
                        pending = true
                        manager.clearFocus()
                    }.padding(start = PageMargin, end = PageMargin - 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(term, Modifier.weight(1f), fontSize = 17.sp)
                        IconButton({ update(history - term) }) {
                            Icon(painterResource(R.drawable.ic_close), stringResource(R.string.remove_query, term),
                                Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            result?.takeIf { it.query == query }?.let { matches ->
                if (matches.artists.items.isEmpty() && matches.albums.items.isEmpty() && matches.tracks.items.isEmpty()) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(horizontal = PageMargin, vertical = 52.dp),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(painterResource(R.drawable.ic_search), null, Modifier.size(42.dp),
                                MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(stringResource(R.string.search_no_results, query), Modifier.padding(top = 12.dp),
                                fontSize = 19.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                }
                listOf(R.string.category_artists to matches.artists, R.string.category_albums to matches.albums,
                    R.string.category_songs to matches.tracks).sortedBy { it.second.best }.forEach { (label, group) ->
                    if (group.items.isNotEmpty()) {
                        item { Section(stringResource(label), 24.dp) }
                        when (label) {
                            R.string.category_songs -> itemsIndexed(matches.tracks.items) { index, _ ->
                                TrackRow(matches.tracks.items, index, beforePlay = { submit(); manager.clearFocus() })
                            }
                            R.string.category_artists -> items(matches.artists.items) {
                                GroupRow(it, Layout.ARTIST_LIST) { submit(); open(it.route()) }
                            }
                            else -> items(matches.albums.items) {
                                GroupRow(it, Layout.LIST) { submit(); open(it.route()) }
                            }
                        }
                    }
                }
            }
        }
        LibraryFastScroll(state, count, columns = 1, hint = { null },
            modifier = Modifier.align(Alignment.CenterEnd))
    }
}
