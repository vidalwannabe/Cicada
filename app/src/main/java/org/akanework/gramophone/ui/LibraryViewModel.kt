/*
 *     Copyright (C) 2024 Akane Foundation
 *
 *     Gramophone is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     Gramophone is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.akanework.gramophone.ui

import android.content.Context
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.akanework.gramophone.logic.utils.DatabaseUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.media3.common.MediaItem
import org.akanework.gramophone.logic.data.db.entity.PlaylistWithMediaItem
import org.akanework.gramophone.logic.utils.MediaStoreUtils
import org.akanework.gramophone.logic.utils.RecommendationFactory

/**
 * LibraryViewModel:
 *   A ViewModel that contains library information.
 * Used across the application.
 *
 * @author AkaneTan, nift4
 */
class LibraryViewModel : ViewModel() {
    val indexing = MutableLiveData<Int?>()

    private var refresh: kotlinx.coroutines.Job? = null

    fun refreshLibrary(context: Context, then: (() -> Unit)?) {
        val app = context.applicationContext
        val previous = refresh
        refresh = viewModelScope.launch {
            // Serialize cache access so a slower scan cannot replace a newer one.
            previous?.join()
            MediaStoreUtils.updateLibraryWithInCoroutine(this@LibraryViewModel, app) {}
            then?.invoke()
        }
    }

    fun indexInitially(context: Context) {
        if (indexing.value != null || mediaItemList.value != null) return
        val app = context.applicationContext
        indexing.value = 0
        viewModelScope.launch {
            try {
                MediaStoreUtils.updateLibraryWithInCoroutine(this@LibraryViewModel, app) {
                    indexing.postValue(it)
                }
            } finally {
                indexing.postValue(null)
            }
        }
    }

    val mediaItemList: MutableLiveData<List<MediaItem>> = MutableLiveData()
    val albumItemList: MutableLiveData<List<MediaStoreUtils.Album>> = MutableLiveData()
    val albumArtistItemList: MutableLiveData<List<MediaStoreUtils.Artist>> = MutableLiveData()
    val artistItemList: MutableLiveData<List<MediaStoreUtils.Artist>> = MutableLiveData()
    val genreItemList: MutableLiveData<List<MediaStoreUtils.Genre>> = MutableLiveData()
    val dateItemList: MutableLiveData<List<MediaStoreUtils.Date>> = MutableLiveData()
    val playlistList: MutableLiveData<List<MediaStoreUtils.Playlist>> = MutableLiveData()
    val folderStructure: MutableLiveData<MediaStoreUtils.FileNode> = MutableLiveData()
    val shallowFolderStructure: MutableLiveData<MediaStoreUtils.FileNode> = MutableLiveData()
    val allFolderSet: MutableLiveData<Set<String>> = MutableLiveData()
    val privatePlaylistList: MutableLiveData<List<PlaylistWithMediaItem>> = MutableLiveData()
    val privateAlbumList: MutableList<MediaStoreUtils.Album> = mutableListOf()
    val recommendList: MutableLiveData<RecommendationFactory.RecommendList> = MutableLiveData()
    var privatePlaylistId: Long = 0
    private val favoriteWrites = Mutex()

    fun addFavorites(ids: Set<Long>, application: Context, done: (Boolean) -> Unit) {
        viewModelScope.launch {
            done(favoriteWrites.withLock { DatabaseUtils.addFavorites(ids, this@LibraryViewModel, application) })
        }
    }

    fun setFavorite(id: Long, checked: Boolean, application: Context) {
        // Persist rapid taps in sequence even when the activity rotates mid-write.
        viewModelScope.launch {
            favoriteWrites.withLock {
                if (checked) DatabaseUtils.favouriteSong(id, this@LibraryViewModel, application)
                else DatabaseUtils.removeFavouriteSong(id, this@LibraryViewModel, application)
            }
        }
    }
}