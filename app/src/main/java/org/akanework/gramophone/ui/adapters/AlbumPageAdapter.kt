package org.akanework.gramophone.ui.adapters

import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.PopupMenu
import androidx.fragment.app.Fragment
import androidx.media3.common.MediaItem
import androidx.recyclerview.widget.RecyclerView
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.findBaseWrapperFragment
import org.akanework.gramophone.logic.utils.MediaStoreUtils
import org.akanework.gramophone.ui.MainActivity
import org.akanework.gramophone.ui.components.controls.configureTrackMenu
import org.akanework.gramophone.ui.fragments.ArtistSubFragment

private val MediaItem.disc get() = mediaMetadata.discNumber?.takeIf { it > 0 } ?: 1
private val MediaItem.number get() = mediaMetadata.trackNumber?.takeIf { it > 0 }

internal class AlbumPageAdapter(
    private val fragment: Fragment,
    private val album: MediaStoreUtils.Album
) : RecyclerView.Adapter<AlbumPageAdapter.Holder>() {
    private val activity = fragment.requireActivity() as MainActivity
    private val tracks = album.songList.sortedWith(compareBy<MediaItem> { it.disc }
        .thenBy { it.number ?: Int.MAX_VALUE })

    // Only track indices go into the queue. Disc headings never shift playback positions.
    private sealed class Row(val layout: Int) {
        object Header : Row(R.layout.album_header)
        class Disc(val number: Int) : Row(R.layout.recently_added)
        class Track(val index: Int) : Row(R.layout.album_track)
    }

    private val rows = buildList {
        add(Row.Header)
        val multiple = tracks.firstOrNull()?.disc != tracks.lastOrNull()?.disc
        tracks.forEachIndexed { index, item ->
            if (multiple && item.disc != tracks.getOrNull(index - 1)?.disc) add(Row.Disc(item.disc))
            add(Row.Track(index))
        }
    }

    class Holder(view: View) : RecyclerView.ViewHolder(view)

    override fun getItemCount() = rows.size
    override fun getItemViewType(position: Int) = rows[position].layout
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(LayoutInflater.from(parent.context).inflate(viewType, parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val view = holder.itemView
        when (val row = rows[position]) {
            Row.Header -> bindHeader(view)
            is Row.Disc -> (view as TextView).text = activity.getString(R.string.disc) + " " + row.number
            is Row.Track -> {
                val track = tracks[row.index]
                view.findViewById<TextView>(R.id.track_number).text = track.number?.toString() ?: "–"
                view.findViewById<TextView>(R.id.title).text = track.mediaMetadata.title
                view.findViewById<TextView>(R.id.artist).text = track.mediaMetadata.artist
                    ?: activity.getString(R.string.unknown_artist)
                view.setOnClickListener { activity.playback.playFrom(tracks, row.index) }
                view.findViewById<View>(R.id.more).setOnClickListener { anchor ->
                    val popup = PopupMenu(activity, anchor)
                    activity.configureTrackMenu(popup, track, showPlayNext = true)
                    popup.show()
                }
            }
        }
    }

    private fun bindHeader(view: View) {
        val names = tracks.firstNotNullOfOrNull {
            it.mediaMetadata.extras?.getStringArray("AlbumArtists")?.toList()
        } ?: listOfNotNull(album.artist)
        val links = SpannableStringBuilder()
        for (name in names) {
            if (links.isNotEmpty()) links.append(", ")
            val start = links.length
            links.append(name)
            links.setSpan(object : ClickableSpan() {
                override fun onClick(widget: View) = openArtist(name)
                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.isUnderlineText = false
                }
            }, start, links.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        val artist = view.findViewById<TextView>(R.id.artist)
        artist.movementMethod = LinkMovementMethod.getInstance()
        MediaCardBinding(view.findViewById(R.id.cover), view.findViewById(R.id.title), artist).bind(
            album.title ?: activity.getString(R.string.unknown_album),
            album.cover ?: tracks.firstOrNull()?.mediaMetadata?.artworkUri
        ) { links.ifEmpty { activity.getString(R.string.unknown_artist) } }
    }

    private fun openArtist(name: String) {
        val library = activity.libraryViewModel
        val artist = library.artistItemList.value.orEmpty().indexOfFirst { it.title.equals(name, true) }
        val position = if (artist >= 0) artist else
            library.albumArtistItemList.value.orEmpty().indexOfFirst { it.title.equals(name, true) }
        if (position >= 0) fragment.findBaseWrapperFragment()?.replaceFragment(ArtistSubFragment()) {
            putInt("Item", if (artist >= 0) R.id.artist else R.id.album_artist)
            putInt("Position", position)
        }
    }
}
