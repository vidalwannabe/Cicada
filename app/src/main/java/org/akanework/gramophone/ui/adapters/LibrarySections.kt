package org.akanework.gramophone.ui.adapters

import android.os.Parcelable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.media3.common.MediaItem
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.dpToPx
import org.akanework.gramophone.logic.enableEdgeToEdgePaddingListener
import org.akanework.gramophone.logic.findBaseWrapperFragment
import org.akanework.gramophone.logic.utils.PlayCounts
import org.akanework.gramophone.logic.ui.MyRecyclerView
import org.akanework.gramophone.logic.utils.MediaStoreUtils
import org.akanework.gramophone.ui.LibraryViewModel
import org.akanework.gramophone.ui.fragments.ArtistSubFragment
import org.akanework.gramophone.ui.fragments.GeneralSubFragment
import kotlin.random.Random

internal fun Fragment.genreSections(
    library: LibraryViewModel,
    tracks: List<MediaItem>,
    seed: Long
): ConcatAdapter {
    val added = tracks.associate { it.mediaId to (it.mediaMetadata.extras?.getLong("AddDate") ?: 0L) }
    // Albums and artists can span genres. Only matching tracks count towards recency.
    fun <T : MediaStoreUtils.Item> inGenre(items: List<T>?) = items.orEmpty().mapNotNull { item ->
        val latest = item.songList.asSequence().mapNotNull { added[it.mediaId] }.maxOrNull()
        latest?.let { item to it }
    }

    val albums = inGenre(library.albumItemList.value)
        .sortedWith(compareByDescending<Pair<MediaStoreUtils.Album, Long>> { it.first.albumYear }
            .thenByDescending { it.second })
        .map { it.first }
    val artists = inGenre(library.artistItemList.value).sortedByDescending { it.second }.map { it.first }
    val artistCards = LibraryCards(artists) { artist ->
        val position = library.artistItemList.value?.indexOf(artist) ?: -1
        if (position >= 0) findBaseWrapperFragment()?.replaceFragment(ArtistSubFragment()) {
            putInt("Item", R.id.artist)
            putInt("Position", position)
        }
    }

    return ConcatAdapter(
        HeaderAdapter(R.string.category_songs), songRow(tracks.shuffled(Random(seed))),
        HeaderAdapter(R.string.category_albums), albumRow(library, albums),
        HeaderAdapter(R.string.category_artists), HorizontalRow(artistCards)
    )
}

internal fun MyRecyclerView.applyDetailInsets() {
    val clearance = 32.dpToPx(context)
    val navigation = resources.getDimensionPixelSize(R.dimen.bottom_sheet_height)
    enableEdgeToEdgePaddingListener { insets ->
        // The player can already include both the app navigation bar and system insets.
        val system = ViewCompat.getRootWindowInsets(this)
            ?.getInsets(WindowInsetsCompat.Type.navigationBars())?.bottom ?: 0
        val bottom = maxOf(insets.bottom, system + navigation) + clearance
        setPadding(paddingLeft, paddingTop, paddingRight, bottom)
    }
}

private fun Fragment.songRow(tracks: List<MediaItem>) = HorizontalRow(
    SongAdapter(this, tracks, canSort = true, helper = null,
        ownsView = false, isSubFragment = true, rawOrderExposed = true),
    songRows = tracks.size.coerceIn(1, 5)
)

private fun Fragment.albumRow(library: LibraryViewModel, albums: List<MediaStoreUtils.Album>): HorizontalRow {
    val albumCards = LibraryCards(albums) { album ->
        val position = library.albumItemList.value?.indexOf(album) ?: -1
        if (position >= 0) findBaseWrapperFragment()?.replaceFragment(GeneralSubFragment()) {
            putInt("Item", R.id.album)
            putInt("Position", position)
        }
    }
    return HorizontalRow(albumCards)
}

internal fun Fragment.artistSections(
    library: LibraryViewModel,
    artist: MediaStoreUtils.Artist
): ConcatAdapter {
    val sections = ConcatAdapter()
    if (artist.songList.isNotEmpty()) {
        val counts = PlayCounts.preferences(requireContext()).all
        val songs = artist.songList.sortedByDescending { counts[it.mediaId] as? Int ?: 0 }
        sections.addAdapter(HeaderAdapter(R.string.most_played))
        sections.addAdapter(songRow(songs))
    }
    val titles = linkedMapOf(
        "album" to R.string.category_albums, "single" to R.string.category_singles,
        "compilation" to R.string.category_compilations, "ep" to R.string.category_eps,
        "live" to R.string.category_live, "soundtrack" to R.string.category_soundtracks
    )
    val releases = artist.albumList.distinct().groupBy { album ->
        album.songList.firstNotNullOfOrNull { it.mediaMetadata.extras?.getString("ReleaseType") } ?: "album"
    }
    for (type in titles.keys + releases.keys.sorted()) {
        val albums = releases[type] ?: continue
        val latest = albums.sortedWith(compareByDescending<MediaStoreUtils.Album> { album ->
            album.songList.firstNotNullOfOrNull { it.mediaMetadata.extras?.getString("ReleaseDate") }
                ?: album.albumYear?.toString()
        }.thenByDescending { album ->
            album.songList.maxOfOrNull { it.mediaMetadata.extras?.getLong("AddDate") ?: 0L }
        })
        val title = titles[type]?.let { HeaderAdapter(it) }
            ?: HeaderAdapter(0, customTitle = type.replaceFirstChar { it.titlecase() })
        sections.addAdapter(title)
        sections.addAdapter(albumRow(library, latest))
    }
    return sections
}

private class HorizontalRow(
    private val content: RecyclerView.Adapter<*>,
    private val songRows: Int = 0
) : RecyclerView.Adapter<HorizontalRow.Holder>() {
    private var scrollState: Parcelable? = null

    class Holder(val row: MyRecyclerView) : RecyclerView.ViewHolder(row)

    override fun getItemCount() = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val row = MyRecyclerView(parent.context)
        val height = if (songRows > 0) {
            row.layoutManager = GridLayoutManager(parent.context, songRows, RecyclerView.HORIZONTAL, false)
            if (content.itemCount > songRows) {
                row.setPaddingRelative(0, 0, 32.dpToPx(parent.context), 0)
                row.clipToPadding = false
            }
            row.resources.getDimensionPixelSize(R.dimen.list_height) * songRows
        } else {
            row.layoutManager = LinearLayoutManager(parent.context, RecyclerView.HORIZONTAL, false)
            val inset = 20.dpToPx(parent.context)
            row.setPadding(inset, 0, inset, 0)
            row.clipToPadding = false
            ViewGroup.LayoutParams.WRAP_CONTENT
        }
        row.layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height)
        return Holder(row)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.row.adapter = content
        scrollState?.let { holder.row.layoutManager?.onRestoreInstanceState(it) }
    }

    override fun onViewRecycled(holder: Holder) {
        scrollState = holder.row.layoutManager?.onSaveInstanceState()
        holder.row.adapter = null
    }
}

private class LibraryCards<T : MediaStoreUtils.Item>(
    private val items: List<T>,
    private val open: (T) -> Unit
) : RecyclerView.Adapter<LibraryCards.Holder>() {
    class Holder(parent: ViewGroup) : RecyclerView.ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.homepage_recommend_card, parent, false)
    ) {
        val card = MediaCardBinding(
            itemView.findViewById(R.id.cover),
            itemView.findViewById(R.id.title),
            itemView.findViewById(R.id.subtitle)
        )
    }

    override fun getItemCount() = items.size
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(parent)

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context
        val album = item as? MediaStoreUtils.Album
        val fallback = if (album == null) R.drawable.ic_default_cover_artist else R.drawable.ic_default_cover
        val unknown = if (album == null) R.string.unknown_artist else R.string.unknown_album
        val cover = album?.cover ?: item.songList.firstOrNull()?.mediaMetadata?.artworkUri
        holder.card.bind(item.title ?: context.getString(unknown), cover, fallback) {
            if (album != null) album.artist ?: context.getString(R.string.unknown_artist)
            else context.resources.getQuantityString(R.plurals.songs, item.songList.size, item.songList.size)
        }
        holder.itemView.setOnClickListener { open(item) }
    }
}
