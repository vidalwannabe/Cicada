package com.vidalwannabe.cicada.ui.compose.library

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.media3.common.MediaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.logic.appPreferences
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import com.vidalwannabe.cicada.ui.adapters.Sorter
import com.vidalwannabe.cicada.ui.adapters.Sorter.Type
import com.vidalwannabe.cicada.ui.adapters.orderForLibrary
import com.vidalwannabe.cicada.ui.compose.*
import androidx.compose.ui.platform.LocalFocusManager
import com.vidalwannabe.cicada.designsystem.layouts.PageMargin
import com.vidalwannabe.cicada.designsystem.layouts.LibrarySpacing
import com.vidalwannabe.cicada.designsystem.layouts.Layout
import com.vidalwannabe.cicada.designsystem.layouts.libraryGridColumns
import com.vidalwannabe.cicada.designsystem.layouts.LibraryFastScroll
import com.vidalwannabe.cicada.designsystem.navigation.NavigationPages
import com.vidalwannabe.cicada.designsystem.navigation.LocalBackLabel
import com.vidalwannabe.cicada.designsystem.navigation.LocalHeaderInset
import com.vidalwannabe.cicada.designsystem.foundation.musicTypography
import com.vidalwannabe.cicada.designsystem.foundation.CicadaColors
import com.vidalwannabe.cicada.designsystem.motion.musicTap
import com.vidalwannabe.cicada.designsystem.components.inputs.MusicField
import com.vidalwannabe.cicada.designsystem.components.menus.CicadaMenu
import com.vidalwannabe.cicada.designsystem.components.menus.MenuAction
import com.vidalwannabe.cicada.designsystem.components.rows.ListDivider
import com.vidalwannabe.cicada.designsystem.components.rows.Disclosure
import com.vidalwannabe.cicada.designsystem.components.buttons.MusicIconButton
import com.vidalwannabe.cicada.designsystem.components.buttons.PlayActions

internal const val FAVORITES_PLAYLIST_ID = -3L

@Composable
internal fun LibraryActions.CategoryPage(page: Page, back: () -> Unit, backEnabled: Boolean = true) {
    val title = page.categoryTitle ?: return
    if (page == Page.FILESYSTEM || page == Page.FOLDERS) {
        FolderBrowser(page == Page.FILESYSTEM, backEnabled, stringResource(title), back)
    } else CategoryBrowser(page, BrowserHeader(stringResource(title), back))
}

internal data class BrowserHeader(val title: String, val back: () -> Unit, val createPlaylist: Boolean = false)

@Composable
private fun LibraryActions.CategoryBrowser(page: Page, header: BrowserHeader) {
    when (page) {
        Page.SONGS -> SongBrowser(header, library.mediaItemList.observeValue().orEmpty(), preferenceId = 5)
        Page.ALBUMS -> GroupBrowser(header, library.albumItemList.observeValue().orEmpty(), 0,
            R.plurals.albums, Layout.GRID, withArtist = true)
        Page.ALBUM_ARTISTS -> GroupBrowser(header, library.albumArtistItemList.observeValue().orEmpty(),
            10, R.plurals.artists, Layout.ARTIST_LIST, albumArtist = true)
        Page.FAVORITE_ARTISTS -> GroupBrowser(header, savedArtists(), 11, R.plurals.artists, Layout.ARTIST_LIST)
        Page.FAVORITE_ALBUMS -> GroupBrowser(header, favoriteAlbums(), 12, R.plurals.albums, Layout.GRID, withArtist = true)
        Page.FAVORITE_PLAYLISTS -> GroupBrowser(header, savedPlaylists(), 13, R.plurals.items, Layout.GRID,
            openGroup = { open(if (it.id == FAVORITES_PLAYLIST_ID) Route(Page.FAVORITES) else it.route()) })
        Page.ARTISTS -> {
            val prefs = remember(activity) { activity.appPreferences() }
            var albumArtists by rememberSaveable {
                mutableStateOf(prefs.getBoolean("isDisplayingAlbumArtist", false))
            }
            val groups = if (albumArtists) library.albumArtistItemList else library.artistItemList
            GroupBrowser(header, groups.observeValue().orEmpty(), 1, R.plurals.artists, Layout.ARTIST_LIST,
                albumArtist = albumArtists, onAlbumArtist = { enabled ->
                    albumArtists = enabled
                    prefs.edit { putBoolean("isDisplayingAlbumArtist", enabled) }
                })
        }
        Page.YEARS -> GroupBrowser(header, library.dateItemList.observeValue().orEmpty(), 2,
            R.plurals.items, Layout.LIST)
        Page.GENRES -> GroupBrowser(header, library.genreItemList.observeValue().orEmpty(), 3,
            R.plurals.items, Layout.LIST)
        Page.PLAYLISTS -> {
            val playlists = library.playlistList.observeValue().orEmpty()
            val favorites = smartFavorites()
            val groups = remember(favorites, playlists) { listOf(favorites) + playlists }
            GroupBrowser(header.copy(createPlaylist = true), groups, 4, R.plurals.items, Layout.LIST, openGroup = { group ->
                open(if (group.id == FAVORITES_PLAYLIST_ID) Route(Page.FAVORITES) else group.route())
            })
        }
        else -> Unit
    }
}

@Composable
private fun LibraryActions.FolderBrowser(filesystem: Boolean, active: Boolean, title: String, back: () -> Unit) {
    val tree = if (filesystem) library.folderStructure.observeValue() else library.shallowFolderStructure.observeValue()
    val root = remember(tree, filesystem) {
        var node = tree
        // Skip common storage prefixes only while there is a single branch.
        if (filesystem) repeat(3) {
            val current = node ?: return@remember null
            if (current.songList.isEmpty() && current.folderList.size == 1) {
                node = current.folderList.values.first()
            }
        }
        node
    }
    var path by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    val selection = LocalSongSelection.current
    LaunchedEffect(path) { selection.close() }
    val destination = remember(root, path) { path.fold(root) { folder, name -> folder?.folderList?.get(name) } }
    LaunchedEffect(root, destination) {
        if (root != null && destination == null) path = arrayListOf()
    }
    val up = { path = path.dropLast(1) }
    BackHandler(active && path.isNotEmpty()) { up() }
    val positions = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    NavigationPages(path, { it.size }) { current ->
        val folder = remember(current, root) { current.fold(root) { f, name -> f?.folderList?.get(name) } } ?: root
        val tracks = folder?.songList.orEmpty()
        val children = remember(folder) {
            folder?.folderList?.entries?.sortedBy { it.value.folderName.lowercase() }.orEmpty()
        }
        val hasParent = current.isNotEmpty()
        val parentOffset = if (hasParent) 1 else 0
        val parentTitle = when (current.size) {
            0 -> LocalBackLabel.current
            1 -> title
            else -> current.dropLast(1).fold(root) { node, key -> node?.folderList?.get(key) }?.folderName
        }
        LibraryPage(if (hasParent) folder?.folderName ?: title else title, if (hasParent) up else back,
            backLabel = parentTitle) {
            positions.SaveableStateProvider("folder:" + current.joinToString("/")) {
                val state = rememberLazyGridState()
                Box(Modifier.fillMaxSize()) {
                    LazyVerticalGrid(GridCells.Fixed(1), state = state, contentPadding = PaddingValues(top = LocalHeaderInset.current, bottom = LocalPlayerInset.current + 10.dp)) {
                        if (hasParent) item { FolderRow(stringResource(R.string.upper_folder), null, up) }
                        items(children) { (key, child) ->
                            FolderRow(child.folderName, child.folderList.size + child.songList.size) {
                                path = current + key
                            }
                        }
                        items(tracks.size) { index -> TrackRow(tracks, index) }
                    }
                    LibraryFastScroll(state, parentOffset + children.size + tracks.size, columns = 1,
                        hint = { index ->
                            val offset = index - parentOffset
                            if (offset < 0) "-" else
                                children.getOrNull(offset)?.value?.folderName?.firstOrNull()?.toString()
                                    ?: tracks.getOrNull(offset - children.size)?.mediaMetadata?.title?.firstOrNull()?.toString()
                        },
                        modifier = Modifier.align(Alignment.CenterEnd).padding(top = LocalHeaderInset.current, bottom = LocalPlayerInset.current))
                }
            }
        }
    }
}

@Composable
private fun FolderRow(title: String, count: Int?, open: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = dimensionResource(R.dimen.list_height))
        .musicTap(scale = .99f, onClick = open).padding(horizontal = PageMargin),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val shape = RoundedCornerShape(4.dp)
        Box(Modifier.size(45.dp)
            .background(CicadaColors.control, shape)
            .border(1.dp, CicadaColors.outline, shape),
            contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.ic_folder), null, Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary)
        }
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(title, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (count != null) {
                Text(pluralStringResource(R.plurals.items, count, count), fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Disclosure()
    }
    ListDivider(59.dp)
}

@Composable
private fun LibraryActions.GroupBrowser(
    header: BrowserHeader,
    groups: List<Store.Item>,
    preferenceId: Int,
    plural: Int,
    defaultLayout: Layout,
    withArtist: Boolean = false,
    albumArtist: Boolean = false,
    onAlbumArtist: ((Boolean) -> Unit)? = null,
    openGroup: (Store.Item) -> Unit = { open(it.route(albumArtist)) }
) {
    val sorter = remember(withArtist) { Sorter(GroupSortHelper(withArtist), null) }
    OrderedLibrary(header, groups, sorter, Type.ByTitleAscending, defaultLayout, plural, preferenceId,
        onAlbumArtist = onAlbumArtist, albumArtist = albumArtist) { items, index, layout ->
        GroupRow(items[index], layout, albumArtist, showDivider = index < items.lastIndex) {
            openGroup(items[index])
        }
    }
}

@Composable
internal fun LibraryActions.SongBrowser(
    header: BrowserHeader,
    songs: List<MediaItem>,
    preferenceId: Int? = null,
    naturalOrder: Boolean = false
) {
    val sorter = remember(songs, preferenceId, naturalOrder) {
        val natural = if (naturalOrder) {
            val positions = songs.withIndex().groupBy { it.value }
                .mapValues { (_, values) -> values.first().index }
            Sorter.NaturalOrderHelper<MediaItem> { positions[it] ?: -1 }
        } else null
        Sorter(TrackSortHelper(), natural, rawOrderExposed = preferenceId != null)
    }
    val defaultOrder = when {
        naturalOrder -> Type.NaturalOrder
        preferenceId != null -> Type.NativeOrder
        else -> Type.ByTitleAscending
    }
    OrderedLibrary(header, songs, sorter, defaultOrder, Layout.COMPACT_LIST, R.plurals.songs, preferenceId,
        playAll = { items, shuffle -> playback.playAll(items, shuffle) }) { items, index, layout ->
        TrackRow(items, index, layout)
    }
}

private val sortLabels = linkedMapOf(
    Type.NaturalOrder to R.string.natural_order,
    Type.NativeOrder to R.string.sort_by_name,
    Type.ByTitleAscending to R.string.sort_by_name,
    Type.ByArtistAscending to R.string.sort_by_artist,
    Type.ByAlbumTitleAscending to R.string.sort_by_album,
    Type.BySizeDescending to R.string.sort_by_size,
    Type.ByAddDateDescending to R.string.sort_by_add_date,
    Type.ByModifiedDateDescending to R.string.sort_by_modified_date
)

private val layoutLabels = linkedMapOf(
    Layout.COMPACT_LIST to R.string.compact_list,
    Layout.LIST to R.string.list,
    Layout.GRID to R.string.grid
)

@Composable
private fun <T> LibraryActions.OrderedLibrary(
    header: BrowserHeader,
    source: List<T>,
    sorter: Sorter<T>,
    defaultOrder: Type,
    defaultLayout: Layout,
    plural: Int,
    preferenceId: Int?,
    playAll: ((List<T>, Boolean) -> Unit)? = null,
    albumArtist: Boolean = false,
    onAlbumArtist: ((Boolean) -> Unit)? = null,
    row: @Composable (List<T>, Int, Layout) -> Unit
) {
    val prefs = remember { activity.appPreferences() }
    val sortTypes = sorter.getSupportedTypes()
    var order by rememberSaveable {
        val saved = preferenceId?.let { prefs.getString("S$it", null) }
        mutableStateOf(sortTypes.firstOrNull { it != Type.None && it.name == saved } ?: defaultOrder)
    }
    var layout by rememberSaveable {
        val saved = preferenceId?.let { prefs.getString("L$it", null) }
        mutableStateOf(layoutLabels.keys.firstOrNull { it.name == saved } ?: defaultLayout)
    }
    val native = order == Type.NativeOrder || order == Type.NaturalOrder
    val ordered by produceState(if (native) source else emptyList(), source, order, sorter) {
        value = if (native) source else withContext(Dispatchers.Default) {
            source.toMutableList().apply {
                orderForLibrary(order, sorter.getComparator(order)) { sorter.sortingHelper.getTitle(it) == null }
            }
        }
    }
    val manager = LocalFocusManager.current
    var query by rememberSaveable { mutableStateOf("") }
    val base = if (native) source else ordered
    val items by produceState(base, base, query) {
        value = if (query.isBlank()) base else withContext(Dispatchers.Default) {
            val term = query.trim()
            base.filter { item ->
                sorter.sortingHelper.getTitle(item)?.contains(term, true) == true || when (item) {
                    is MediaItem -> item.mediaMetadata.artist?.contains(term, true) == true ||
                        item.mediaMetadata.albumTitle?.contains(term, true) == true
                    is Store.Album -> item.artist?.contains(term, true) == true
                    else -> false
                }
            }
        }
    }
    val selection = LocalSongSelection.current
    val grid = layout == Layout.GRID
    val columns = if (grid) libraryGridColumns() else 1
    val state = rememberLazyGridState()
    var previous by rememberSaveable { mutableStateOf(query) }
    LaunchedEffect(query) {
        if (previous != query) state.scrollToItem(0)
        previous = query
    }
    LibraryPage(header.title, header.back, actions = {
        if (header.createPlaylist) {
            val editor = LocalPlaylistEditor.current
            MusicIconButton(R.drawable.ic_music_plus, R.string.playlist_new, onClick = editor::create)
        }
        LibrarySortMenu(
            orders = sortLabels.filterKeys { it in sortTypes },
            order = order,
            onOrder = {
                order = it
                state.requestScrollToItem(0)
                if (preferenceId != null) prefs.edit { putString("S$preferenceId", it.name) }
            },
            layout = layout,
            onLayout = {
                layout = it
                if (preferenceId != null) prefs.edit { putString("L$preferenceId", it.name) }
            },
            albumArtist = albumArtist, onAlbumArtist = onAlbumArtist
        )
    }) {
      Box(Modifier.fillMaxSize().imePadding()) {
        LazyVerticalGrid(
            GridCells.Fixed(columns), state = state,
            contentPadding = PaddingValues(top = LocalHeaderInset.current, start = if (grid) PageMargin else 0.dp,
                end = if (grid) PageMargin else 0.dp, bottom = LocalPlayerInset.current + 10.dp),
            horizontalArrangement = Arrangement.spacedBy(if (grid) LibrarySpacing.gridGap else 0.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(Modifier.padding(horizontal = if (grid) 0.dp else PageMargin)) {
                    if (!selection.active) {
                        MusicField(query, { query = it }, stringResource(R.string.search_hint, header.title),
                            Modifier.padding(top = 6.dp, bottom = 12.dp), search = true, onSubmit = { manager.clearFocus() })
                        if (playAll != null) PlayActions(items.isNotEmpty(), Modifier.padding(bottom = 14.dp)) {
                            playAll(items, it)
                        }
                    }
                    if (items.isEmpty() && (source.isEmpty() || query.isNotBlank())) {
                        Text(stringResource(if (query.isBlank()) R.string.music_library_empty else R.string.search_no_match),
                            Modifier.align(Alignment.CenterHorizontally).padding(vertical = 36.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant, style = musicTypography.bodyLarge)
                    }
                }
            }
            items(items.size) { index ->
                row(items, index, layout)
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(pluralStringResource(plural, items.size, items.size),
                    Modifier.fillMaxWidth().padding(vertical = 22.dp), style = musicTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
        LibraryFastScroll(state, items.size + 1, columns,
            hint = { index -> items.getOrNull(index - 1)?.let { sorter.getFastScrollHintFor(it, order) } },
            modifier = Modifier.align(Alignment.CenterEnd).padding(top = LocalHeaderInset.current, bottom = LocalPlayerInset.current))
      }
    }
}

@Composable
private fun LibrarySortMenu(
    orders: Map<Type, Int>,
    order: Type,
    onOrder: (Type) -> Unit,
    layout: Layout,
    onLayout: (Layout) -> Unit,
    albumArtist: Boolean,
    onAlbumArtist: ((Boolean) -> Unit)?
) {
    var expanded by remember { mutableStateOf(false) }
    var layouts by remember { mutableStateOf(false) }
    Box {
        MusicIconButton(R.drawable.ic_apple_sort, R.string.library_sort, glyph = 19.dp) {
            expanded = true
            layouts = false
        }
        CicadaMenu(expanded, onDismissRequest = { expanded = false }) {
            if (layouts) {
                layoutLabels.entries.forEachIndexed { index, (value, label) ->
                    Choice(label, value == layout, showDivider = index < layoutLabels.size - 1) {
                        onLayout(value); expanded = false
                    }
                }
            } else {
                val showLayout = layout != Layout.ARTIST_LIST
                if (onAlbumArtist != null) {
                    Choice(R.string.album_artist, albumArtist) { onAlbumArtist(!albumArtist); expanded = false }
                }
                orders.entries.forEachIndexed { index, (value, label) ->
                    Choice(label, value == order, showDivider = showLayout || index < orders.size - 1) {
                        onOrder(value); expanded = false
                    }
                }
                if (showLayout) MenuAction(
                    text = { Text(stringResource(R.string.layout)) }, icon = R.drawable.ic_layout_type,
                    onClick = { layouts = true }, showDivider = false)
            }
        }
    }
}

@Composable
private fun Choice(label: Int, checked: Boolean, showDivider: Boolean = true, onClick: () -> Unit) {
    MenuAction(text = { Text(stringResource(label)) }, onClick = onClick, checked = checked, showDivider = showDivider)
}

private class GroupSortHelper(withArtist: Boolean) : Sorter.Helper<Store.Item>(
    setOf(Type.ByTitleAscending, Type.ByTitleDescending, Type.BySizeAscending, Type.BySizeDescending) +
        if (withArtist) setOf(Type.ByArtistAscending, Type.ByArtistDescending) else emptySet()
) {
    override fun getTitle(item: Store.Item) = item.title
    override fun getId(item: Store.Item) = item.id.toString()
    override fun getCover(item: Store.Item) = (item as? Store.Album)?.cover
        ?: item.songList.firstOrNull()?.mediaMetadata?.artworkUri
    override fun getArtist(item: Store.Item) = (item as? Store.Album)?.artist
    override fun getSize(item: Store.Item) = item.songList.size
}

private class TrackSortHelper : Sorter.Helper<MediaItem>(setOf(
    Type.ByTitleDescending, Type.ByTitleAscending, Type.ByArtistDescending, Type.ByArtistAscending,
    Type.ByAlbumTitleDescending, Type.ByAlbumTitleAscending, Type.ByAlbumArtistDescending,
    Type.ByAlbumArtistAscending, Type.ByAddDateDescending, Type.ByAddDateAscending,
    Type.ByModifiedDateDescending, Type.ByModifiedDateAscending
)) {
    override fun getTitle(item: MediaItem) = item.mediaMetadata.title.toString()
    override fun getId(item: MediaItem) = item.mediaId
    override fun getCover(item: MediaItem) = item.mediaMetadata.artworkUri
    override fun getArtist(item: MediaItem) = item.mediaMetadata.artist?.toString()
    override fun getAlbumTitle(item: MediaItem) = item.mediaMetadata.albumTitle?.toString().orEmpty()
    override fun getAlbumArtist(item: MediaItem) = item.mediaMetadata.albumArtist?.toString().orEmpty()
    override fun getAddDate(item: MediaItem) = item.mediaMetadata.extras?.getLong("AddDate") ?: 0
    override fun getModifiedDate(item: MediaItem) = item.mediaMetadata.extras?.getLong("ModifiedDate") ?: 0
}
