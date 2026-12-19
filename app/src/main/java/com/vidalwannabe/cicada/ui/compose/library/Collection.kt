package com.vidalwannabe.cicada.ui.compose.library

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextAlign
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.ui.LibraryScan
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.appPreferences
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.compose.*
import com.vidalwannabe.cicada.designsystem.layouts.PageMargin
import com.vidalwannabe.cicada.designsystem.layouts.LibrarySpacing
import com.vidalwannabe.cicada.designsystem.layouts.libraryGridColumns
import com.vidalwannabe.cicada.designsystem.navigation.LocalHeaderInset
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.menus.CicadaMenu
import com.vidalwannabe.cicada.designsystem.components.menus.MenuAction
import com.vidalwannabe.cicada.designsystem.components.indicators.MusicEmpty
import com.vidalwannabe.cicada.designsystem.components.rows.SelectionStyle
import com.vidalwannabe.cicada.designsystem.components.rows.SelectionMark
import com.vidalwannabe.cicada.designsystem.components.rows.DividerLine
import com.vidalwannabe.cicada.designsystem.components.rows.Disclosure
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicIconButton
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicTextButton

private val defaultLinks = linkedMapOf(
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
private val links = defaultLinks + linkedMapOf(
    Page.FAVORITES to R.drawable.ic_star,
    Page.FAVORITE_ARTISTS to R.drawable.ic_library_link_icon_artists,
    Page.FAVORITE_ALBUMS to R.drawable.ic_library_link_icon_album,
    Page.FAVORITE_PLAYLISTS to R.drawable.ic_library_link_icon_playlists,
    Page.RECENT to R.drawable.ic_timer_24dp,
    Page.RECENTLY_ADDED to R.drawable.ic_calendar_add,
    Page.ALBUM_ARTISTS to R.drawable.ic_library_link_icon_artists,
    Page.MOODS to R.drawable.ic_radio,
    Page.DECADES to R.drawable.ic_calendar
)

private val titles = mapOf(
    Page.FAVORITES to R.string.library_favorite_songs,
    Page.RECENT to R.string.home_recently_played,
    Page.MOODS to R.string.category_moods,
    Page.DECADES to R.string.category_decades
)

private const val LIBRARY_ORDER = "library_link_order"

internal fun libraryOrder(saved: String?): List<Page> {
    val byName = links.keys.associateBy { it.name }
    val restored = saved.orEmpty().split(',').mapNotNull(byName::get)
    return (restored + links.keys).distinct()
}

private const val LIBRARY_LINKS = "library_links"

@Composable
internal fun LibraryActions.Collection(recent: List<Store.Album>, active: Boolean, general: @Composable RowScope.() -> Unit) {
    val prefs = remember { activity.appPreferences() }
    val visible by preferenceValue(prefs, LIBRARY_LINKS) {
        prefs.getStringSet(LIBRARY_LINKS, null)?.intersect(links.keys.map { it.name }.toSet())
            ?.takeIf { it.isNotEmpty() } ?: defaultLinks.keys.map { it.name }.toSet()
    }
    var order by remember(prefs) { mutableStateOf(libraryOrder(prefs.getString(LIBRARY_ORDER, null))) }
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
        if (editing) {
            LinkEditor(order, visible, toggle = { page ->
                val next = if (page.name in visible) visible - page.name else visible + page.name
                if (next.isNotEmpty()) prefs.edit { putStringSet(LIBRARY_LINKS, next) }
            }, save = { reordered ->
                order = reordered
                prefs.edit { putString(LIBRARY_ORDER, reordered.joinToString(",") { it.name }) }
            })
        } else {
            AddedAlbums(if (Page.RECENTLY_ADDED.name in visible) emptyList() else recent) {
                LibraryUpdate()
                order.filter { it.name in visible }.forEach { page ->
                    LinkRow(page) { open(Route(page)) }
                }
            }
        }
    }
}

@Composable
private fun LibraryActions.LibraryUpdate() {
    val state = library.scan.collectAsStateWithLifecycle().value
    val running = state as? LibraryScan.Running
    val failed = state == LibraryScan.Failed
    androidx.compose.animation.AnimatedVisibility(
        visible = running != null || failed,
        enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
        exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
    ) {
        Column(
            Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 10.dp)
                .background(CicadaColors.control, RoundedCornerShape(8.dp))
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(if (failed) R.string.library_scan_failed else R.string.library_updating),
                style = musicTypography.bodyLarge, fontSize = 15.sp, textAlign = TextAlign.Center)
            if (failed) {
                MusicTextButton(R.string.home_menu_refresh) { activity.updateLibrary() }
            } else {
                Spacer(Modifier.height(8.dp))
                val bar = Modifier.fillMaxWidth(.87f).height(3.dp)
                val track = MaterialTheme.colorScheme.onSurface.copy(alpha = .1f)
                val progress = running?.progress
                if (progress == null) {
                    LinearProgressIndicator(bar, trackColor = track)
                } else {
                    val fraction by animateFloatAsState(progress, label = "library scan")
                    Box(bar.progressSemantics(progress).background(track)) {
                        Spacer(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight()
                            .background(MaterialTheme.colorScheme.primary))
                    }
                }
            }
        }
    }
}

@Composable
internal fun LibraryActions.AddedAlbums(recent: List<Store.Album>, header: (@Composable () -> Unit)? = null) {
    if (header == null && recent.isEmpty()) {
        MusicEmpty(R.drawable.ic_calendar_add, stringResource(R.string.music_library_empty),
            Modifier.padding(bottom = LocalPlayerInset.current))
        return
    }
    LazyVerticalGrid(GridCells.Fixed(libraryGridColumns()),
        contentPadding = PaddingValues(top = LocalHeaderInset.current, start = PageMargin, end = PageMargin, bottom = LocalPlayerInset.current + 12.dp),
        horizontalArrangement = Arrangement.spacedBy(LibrarySpacing.gridGap)) {
        if (header != null) item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                header()
                if (recent.isNotEmpty()) Text(stringResource(R.string.recently_added),
                    Modifier.padding(top = 24.dp, bottom = 6.dp), style = musicTypography.headlineSmall)
            }
        }
        items(recent) { album -> AlbumGridCard(album) }
    }
}

@Composable
private fun LinkRow(page: Page, checked: Boolean? = null, handle: Modifier? = null, onClick: () -> Unit) {
    val title = stringResource(page.categoryTitle ?: titles.getValue(page))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f).heightIn(min = 46.dp)
            .semantics { if (checked != null) selected = checked }
            .musicTap(scale = .985f, onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
            if (checked != null) SelectionMark(checked, Modifier.padding(end = SelectionStyle.gap))
            Icon(painterResource(links.getValue(page)), null, Modifier.size(27.dp), MaterialTheme.colorScheme.primary)
            Text(title, Modifier.weight(1f).padding(start = 10.dp), style = musicTypography.bodyLarge,
                fontSize = 19.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (handle == null) Disclosure()
        }
        if (handle != null) Box(handle.size(48.dp), Alignment.CenterEnd) {
            Icon(painterResource(R.drawable.ic_reorder), stringResource(R.string.library_reorder, title),
                Modifier.size(24.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    DividerLine(Modifier.padding(start = if (checked != null) 37.dp + SelectionStyle.mark + SelectionStyle.gap else 37.dp))
}

@Composable
private fun LinkEditor(order: List<Page>, visible: Set<String>, toggle: (Page) -> Unit, save: (List<Page>) -> Unit) {
    val scroll = rememberScrollState()
    val top = with(LocalDensity.current) { LocalHeaderInset.current.toPx() }
    val height = maxOf(50.dp, with(LocalDensity.current) { 26.sp.toDp() + 16.dp })
    val step = with(LocalDensity.current) { height.roundToPx().toFloat() }
    var dragged by remember { mutableStateOf<Page?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }
    val from = order.indexOf(dragged)
    val target by remember(from, step, order.size) {
        derivedStateOf { (from + (offset / step).roundToInt()).coerceIn(order.indices) }
    }
    val up = stringResource(R.string.library_move_up)
    val down = stringResource(R.string.library_move_down)

    fun move(start: Int, end: Int): Boolean {
        if (start == end || end !in order.indices) return false
        save(order.toMutableList().apply { add(end, removeAt(start)) })
        return true
    }

    LaunchedEffect(dragged, top) {
        if (dragged == null) return@LaunchedEffect
        while (true) {
            withFrameNanos { }
            val center = (from + .5f) * step + offset - scroll.value
            val delta = when {
                center < step -> center - step
                center + top > scroll.viewportSize - step -> center + top - scroll.viewportSize + step
                else -> 0f
            }
            if (delta != 0f) {
                val consumed = scroll.scrollBy(delta.coerceIn(-step, step) * .12f)
                offset = (offset + consumed).coerceIn(-from * step, (order.lastIndex - from) * step)
            }
        }
    }
    Column(Modifier.padding(bottom = LocalPlayerInset.current).verticalScroll(scroll).padding(top = LocalHeaderInset.current).padding(horizontal = PageMargin)) {
        order.forEachIndexed { index, page ->
            key(page) {
                val active = dragged == page
                val shift = when {
                    from < 0 -> 0f
                    index > from && index <= target -> -step
                    index < from && index >= target -> step
                    else -> 0f
                }
                val handle = Modifier.semantics {
                    customActions = buildList {
                        if (index > 0) add(CustomAccessibilityAction(up) { move(index, index - 1) })
                        if (index < order.lastIndex) add(CustomAccessibilityAction(down) { move(index, index + 1) })
                    }
                }.pointerInput(order, step) {
                    detectDragGestures(
                        onDragStart = { offset = 0f; dragged = page },
                        onDragCancel = { dragged = null },
                        onDragEnd = {
                            move(index, (index + (offset / step).roundToInt()).coerceIn(order.indices))
                            dragged = null
                        }
                    ) { change, distance ->
                        change.consume()
                        offset = (offset + distance.y).coerceIn(-index * step, (order.lastIndex - index) * step)
                    }
                }
                Column(Modifier.height(height).zIndex(if (active) 1f else 0f)
                    .graphicsLayer { translationY = if (active) offset else shift }
                    .background(MaterialTheme.colorScheme.background)) {
                    LinkRow(page, page.name in visible, handle) { toggle(page) }
                }
            }
        }
    }
}
