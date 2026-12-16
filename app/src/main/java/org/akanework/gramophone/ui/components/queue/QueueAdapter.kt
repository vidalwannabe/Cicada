package org.akanework.gramophone.ui.components.queue

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.HapticFeedbackConstantsCompat
import androidx.core.view.ViewCompat
import androidx.media3.common.MediaItem
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import coil3.dispose
import coil3.load
import coil3.request.error
import coil3.request.placeholder
import com.google.android.material.button.MaterialButton
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.ui.coolCrossfade

internal class QueueAdapter(
    private val currentIndex: () -> Int,
    private val remove: (Int) -> Unit,
    private val select: (Int) -> Unit,
    private val move: (Int, Int) -> Unit
) : RecyclerView.Adapter<QueueAdapter.ViewHolder>() {

    // The same MediaItem can appear multiple times. A media hash isn't a stable row ID.
    private var playlist = QueueSnapshot<MediaItem>()
    private var ignoreCount = 0
    var isShuffleEvent = false
    private lateinit var mRecyclerView: RecyclerView

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        mRecyclerView = recyclerView
    }

    fun attachQueue(content: QueueSnapshot<MediaItem>) {
        // Pending move callbacks belong to the old Media3 timeline.
        ignoreCount = 0
        isShuffleEvent = true
        updatePlaylist(content)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updatePlaylist(content: QueueSnapshot<MediaItem>) {
        if (ignoreCount > 0) {
            ignoreCount--
            return
        }
        if (content != playlist) {
            playlist = content
            notifyDataSetChanged()
        }
        if (isShuffleEvent) {
            scrollToCurrent()
            isShuffleEvent = false
        }
    }

    fun scrollToCurrent() {
        val row = playlist.rowOf(currentIndex())
        if (row >= 0) mRecyclerView.scrollToPosition(row)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder = ViewHolder(
        LayoutInflater
            .from(parent.context)
            .inflate(R.layout.adapter_list_card_playlist, parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = playlist[position]
        holder.songName.text = item.mediaMetadata.title
        holder.songArtist.text = item.mediaMetadata.artist
        holder.songCover.load(item.mediaMetadata.artworkUri) {
            coolCrossfade(true)
            placeholder(R.drawable.ic_default_cover)
            error(R.drawable.ic_default_cover)
        }
        holder.closeButton.setOnClickListener { v ->
            val row = holder.bindingAdapterPosition
            if (row == RecyclerView.NO_POSITION) return@setOnClickListener
            holder.closeButton.setOnClickListener(null)
            holder.itemView.setOnClickListener(null)
            ViewCompat.performHapticFeedback(v, HapticFeedbackConstantsCompat.CONTEXT_CLICK)
            remove(playlist.remove(row))
            notifyItemRemoved(row)
        }
        holder.itemView.setOnClickListener {
            val row = holder.bindingAdapterPosition
            if (row == RecyclerView.NO_POSITION) return@setOnClickListener
            ViewCompat.performHapticFeedback(it, HapticFeedbackConstantsCompat.CONTEXT_CLICK)
            select(playlist.indexAt(row))
        }
    }

    override fun onViewRecycled(holder: ViewHolder) {
        super.onViewRecycled(holder)
        holder.songCover.dispose()
    }

    override fun getItemCount(): Int = playlist.size

    inner class ViewHolder(
        view: View,
    ) : RecyclerView.ViewHolder(view) {
        val songName: TextView = view.findViewById(R.id.title)
        val songArtist: TextView = view.findViewById(R.id.artist)
        val songCover: ImageView = view.findViewById(R.id.cover)
        val closeButton: MaterialButton = view.findViewById(R.id.close)
    }

    fun onRowMoved(from: Int, to: Int) {
        if (from !in 0 until playlist.size || to !in 0 until playlist.size || from == to) return
        val indices = playlist.move(from, to)
        ignoreCount++
        move(indices.from, indices.to)
        notifyItemMoved(from, to)
    }
}

internal class QueueMoveCallback(
    private val touchHelperContract: (Int, Int) -> Unit
) : ItemTouchHelper.Callback() {

    override fun isLongPressDragEnabled(): Boolean {
        return true
    }

    override fun isItemViewSwipeEnabled(): Boolean {
        return false
    }

    override fun getMovementFlags(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder
    ): Int {
        val dragFlag = ItemTouchHelper.UP or ItemTouchHelper.DOWN
        return makeMovementFlags(dragFlag, 0)
    }

    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean {
        touchHelperContract(viewHolder.bindingAdapterPosition, target.bindingAdapterPosition)
        return false
    }

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
        throw IllegalStateException()
    }
}
