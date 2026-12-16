package org.akanework.gramophone.ui.components.controls

import android.view.View
import androidx.appcompat.widget.PopupMenu
import androidx.media3.common.MediaItem
import com.google.android.material.dialog.MaterialAlertDialogBuilder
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
    val metadata = library.mediaItemList.value?.firstOrNull { it.mediaId == mediaId }?.mediaMetadata
        ?: track.mediaMetadata
    val genre = metadata.genre?.takeIf { it.isNotBlank() }
        ?: getString(R.string.unknown_genre)

    // A restored Media3 item can differ from the library item with the same ID.
    fun List<MediaStoreUtils.Item>?.positionOfTrack(name: String? = null): Int =
        this?.indexOfFirst { group ->
            (name == null || group.title.equals(name, ignoreCase = true)) &&
                group.songList.any { it.mediaId == mediaId }
        } ?: -1

    fun positionFor(action: Int, name: String? = null): Int = when (action) {
        R.id.album -> library.albumItemList.value.positionOfTrack()
        R.id.artist -> library.artistItemList.value.positionOfTrack(name)
        R.id.genres -> library.genreItemList.value.positionOfTrack(name)
        R.id.details -> library.mediaItemList.value?.indexOfFirst { it.mediaId == mediaId } ?: -1
        else -> -1
    }

    popup.inflate(R.menu.more_menu)
    popup.menu.findItem(R.id.play_next).isVisible = showPlayNext
    popup.menu.findItem(R.id.genres).title = getString(R.string.go_to_genre, genre)
    for (action in listOf(R.id.album, R.id.artist, R.id.genres, R.id.details)) {
        popup.menu.findItem(action).isEnabled = positionFor(action) >= 0
    }

    fun navigate(action: Int, name: String? = null) {
        val pager = supportFragmentManager.findFragmentById(R.id.container) as? ViewPagerFragment
        val page = pager?.childFragmentManager?.fragments
            ?.filterIsInstance<BaseWrapperFragment>()?.firstOrNull { it.isResumed }
            ?: return
        // The library may have refreshed while the popup was open.
        val position = positionFor(action, name)
        if (position < 0 || page.childFragmentManager.isStateSaved) {
            return
        }
        val destination = when (action) {
            R.id.artist -> ArtistSubFragment()
            R.id.details -> DetailDialogFragment()
            else -> GeneralSubFragment()
        }
        page.replaceFragment(destination) {
            putInt("Position", position)
            putInt("Item", action)
        }
        onNavigate()
    }

    popup.setOnMenuItemClickListener { item ->
        val action = item.itemId
        if (action == R.id.play_next) {
            playback.enqueueNext(listOf(track))
            return@setOnMenuItemClickListener true
        }
        val choices = when (action) {
            R.id.artist -> metadata.extras?.getStringArray("Artists")
            R.id.genres -> metadata.extras?.getStringArray("Genres")
            else -> null
        }
        if (choices != null && choices.size > 1) {
            MaterialAlertDialogBuilder(this)
                .setTitle(if (action == R.id.artist) R.string.category_artists else R.string.category_genres)
                .setItems(choices) { _, index -> navigate(action, choices[index]) }
                .show()
        } else {
            navigate(action)
        }
        true
    }
}
