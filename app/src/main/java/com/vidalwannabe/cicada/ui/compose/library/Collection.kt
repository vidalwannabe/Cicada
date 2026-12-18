package com.vidalwannabe.cicada.ui.compose.library

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.appPreferences
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.*

private val categories = listOf(
    Page.PLAYLISTS to R.drawable.ic_library_link_icon_playlists,
    Page.SMART to R.drawable.ic_playlist_play,
    Page.REPLAY to R.drawable.ic_calendar,
    Page.ARTISTS to R.drawable.ic_library_link_icon_artists,
    Page.ALBUMS to R.drawable.ic_library_link_icon_album,
    Page.SONGS to R.drawable.ic_library_link_icon_songs,
    Page.GENRES to R.drawable.ic_genres,
    Page.YEARS to R.drawable.ic_calendar,
    Page.FOLDERS to R.drawable.ic_folder,
    Page.FILESYSTEM to R.drawable.ic_collections_bookmark
)
private const val LIBRARY_LINKS = "library_links"

@Composable
internal fun LibraryActions.Collection(recent: List<Store.Album>, active: Boolean, general: @Composable RowScope.() -> Unit) {
    val prefs = remember { activity.appPreferences() }
    val visible by preferenceValue(prefs, LIBRARY_LINKS) {
        prefs.getStringSet(LIBRARY_LINKS, null)?.toSet() ?: categories.map { it.first.name }.toSet()
    }
    var editing by rememberSaveable { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    BackHandler(active && editing) { editing = false }
    LibraryPage(stringResource(R.string.library), actions = {
        if (editing) MusicTextButton(R.string.library_done, Modifier.padding(end = 6.dp), bold = true) { editing = false }
        else {
            Box {
                MusicIconButton(R.drawable.ic_ellipsis, R.string.library_more) { menu = true }
                CicadaMenu(menu, { menu = false }) {
                    for (page in listOf(Page.SMART, Page.REPLAY).filter { it.name !in visible }) {
                        MenuAction({ Text(stringResource(requireNotNull(page.categoryTitle))) }, {
                            menu = false
                            open(Route(page))
                        })
                    }
                    MenuAction({ Text(stringResource(R.string.library_edit_title)) }, {
                        menu = false
                        editing = true
                    }, icon = R.drawable.ic_edit, showDivider = false)
                }
            }
            general()
        }
    }) {
        LazyVerticalGrid(GridCells.Fixed(libraryGridColumns()),
            contentPadding = PaddingValues(start = PageMargin, end = PageMargin, bottom = LocalPlayerInset.current + 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(Modifier.animateContentSize()) {
                    categories.forEach { (page, icon) ->
                        val shown = page.name in visible
                        AnimatedVisibility(editing || shown) {
                            Column {
                                Row(Modifier.fillMaxWidth().heightIn(min = 46.dp)
                                    .semantics { if (editing) selected = shown }
                                    .musicTap(enabled = !editing || !shown || visible.size > 1, scale = .985f) {
                                        if (!editing) open(Route(page))
                                        else {
                                            val next = if (shown) visible - page.name else visible + page.name
                                            if (next.isNotEmpty()) prefs.edit { putStringSet(LIBRARY_LINKS, next) }
                                        }
                                    }, verticalAlignment = Alignment.CenterVertically) {
                                    AnimatedVisibility(editing,
                                        enter = expandHorizontally(tween(205, easing = MusicEase), Alignment.Start),
                                        exit = shrinkHorizontally(tween(175, easing = MusicEase), Alignment.Start)) {
                                        SelectionMark(shown, Modifier.padding(end = 12.dp))
                                    }
                                    Icon(painterResource(icon), null, Modifier.size(27.dp), MaterialTheme.colorScheme.primary)
                                    Text(stringResource(requireNotNull(page.categoryTitle)),
                                        Modifier.weight(1f).padding(start = 10.dp), style = musicTypography.bodyLarge,
                                        fontSize = 19.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    AnimatedVisibility(!editing) { Disclosure() }
                                }
                                DividerLine(Modifier.padding(start = if (editing) 72.dp else 37.dp))
                            }
                        }
                    }
                }
            }
            if (recent.isNotEmpty() && !editing) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(stringResource(R.string.recently_added), Modifier.padding(top = 24.dp, bottom = 6.dp),
                        style = musicTypography.headlineSmall)
                }
                items(recent) { album -> AlbumGridCard(album) }
            }
        }
    }
}
