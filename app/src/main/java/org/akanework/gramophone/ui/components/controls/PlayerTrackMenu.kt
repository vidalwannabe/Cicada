package org.akanework.gramophone.ui.components.controls

import android.view.View
import androidx.appcompat.widget.PopupMenu
import androidx.media3.common.MediaItem
import org.akanework.gramophone.R
import org.akanework.gramophone.logic.utils.MediaStoreUtils
import org.akanework.gramophone.ui.MainActivity
import org.akanework.gramophone.ui.fragments.ArtistSubFragment
import org.akanework.gramophone.ui.fragments.BaseWrapperFragment
import org.akanework.gramophone.ui.fragments.DetailDialogFragment
import org.akanework.gramophone.ui.fragments.GeneralSubFragment
import org.akanework.gramophone.ui.fragments.ViewPagerFragment

internal fun MainActivity.showPlayerTrackMenu(anchor: View, track: MediaItem, minimize: () -> Unit) {
    val popup = PopupMenu(anchor.context, anchor)
    configureTrackMenu(popup, track, showPlayNext = false, onNavigate = minimize)
    popup.show()
}

internal fun MainActivity.configureTrackMenu(
    popup: PopupMenu,
    track: MediaItem,
    showPlayNext: Boolean,
    onNavigate: () -> Unit = {}
) {
    val library = libraryViewModel
    val mediaId = track.mediaId
    val genre = track.mediaMetadata.genre?.takeIf { it.isNotBlank() }
        ?: getString(R.string.unknown_genre)

    // A restored Media3 item can differ from the library item with the same ID.
    fun List<MediaStoreUtils.Item>?.positionOfTrack(): Int =
        this?.indexOfFirst { group -> group.songList.any { it.mediaId == mediaId } } ?: -1

    fun positionFor(action: Int): Int = when (action) {
        R.id.album -> library.albumItemList.value.positionOfTrack()
        R.id.artist -> library.artistItemList.value.positionOfTrack()
        R.id.genres -> library.genreItemList.value.positionOfTrack()
        R.id.details -> library.mediaItemList.value?.indexOfFirst { it.mediaId == mediaId } ?: -1
        else -> -1
    }

    popup.inflate(R.menu.more_menu)
    popup.menu.findItem(R.id.play_next).isVisible = showPlayNext
    popup.menu.findItem(R.id.genres).title = getString(R.string.go_to_genre, genre)
    for (action in listOf(R.id.album, R.id.artist, R.id.genres, R.id.details)) {
        popup.menu.findItem(action).isEnabled = positionFor(action) >= 0
    }

    popup.setOnMenuItemClickListener { item ->
        if (item.itemId == R.id.play_next) {
            playback.enqueueNext(listOf(track))
            return@setOnMenuItemClickListener true
        }
        val pager = supportFragmentManager.findFragmentById(R.id.container) as? ViewPagerFragment
        val page = pager?.childFragmentManager?.fragments
            ?.filterIsInstance<BaseWrapperFragment>()?.firstOrNull { it.isResumed }
            ?: return@setOnMenuItemClickListener false
        // The library may have refreshed while the popup was open.
        val position = positionFor(item.itemId)
        if (position < 0 || page.childFragmentManager.isStateSaved) {
            return@setOnMenuItemClickListener false
        }
        val destination = when (item.itemId) {
            R.id.artist -> ArtistSubFragment()
            R.id.details -> DetailDialogFragment()
            else -> GeneralSubFragment()
        }
        page.replaceFragment(destination) {
            putInt("Position", position)
            putInt("Item", item.itemId)
        }
        onNavigate()
        true
    }
}
