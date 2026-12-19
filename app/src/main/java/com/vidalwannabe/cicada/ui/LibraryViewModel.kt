/*
 *     Copyright (C) 2024 Akane Foundation
 *
 *     Cicada is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     Cicada is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.vidalwannabe.cicada.ui

import android.content.Context
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import com.vidalwannabe.cicada.logic.utils.DatabaseUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.media3.common.MediaItem
import com.vidalwannabe.cicada.logic.data.db.entity.PlaylistWithMediaItem
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils

internal sealed interface LibraryScan {
    data object Idle : LibraryScan
    data class Running(val progress: Float? = null) : LibraryScan
    data object Failed : LibraryScan
}

/**
 * LibraryViewModel:
 *   A ViewModel that contains library information.
 * Used across the application.
 *
 * @author AkaneTan, nift4
 */
class LibraryViewModel : ViewModel() {
    internal var index = LibraryIndex()
    internal val scan = MutableStateFlow<LibraryScan>(LibraryScan.Idle)
    internal val analysisProgress = MutableLiveData<Int?>()

    private var refresh: kotlinx.coroutines.Job? = null

    fun refreshLibrary(context: Context, then: (() -> Unit)?) {
        val app = context.applicationContext
        val previous = refresh
        refresh = viewModelScope.launch {
            // Serialize cache access so a slower scan cannot replace a newer one.
            previous?.join()
            scan.value = LibraryScan.Running()
            try {
                MediaStoreUtils.updateLibraryWithInCoroutine(this@LibraryViewModel, app)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                android.util.Log.w("CicadaScan", "Scan failed: ${failure.javaClass.simpleName}")
                scan.value = LibraryScan.Failed
                return@launch
            }
            scan.value = LibraryScan.Idle
            then?.invoke()
        }
    }

    fun indexInitially(context: Context) {
        if (refresh?.isActive != true && mediaItemList.value == null) refreshLibrary(context, null)
    }

    val mediaItemList: MutableLiveData<List<MediaItem>> = MutableLiveData()
    val albumItemList: MutableLiveData<List<MediaStoreUtils.Album>> = MutableLiveData()
    val albumArtistItemList: MutableLiveData<List<MediaStoreUtils.Artist>> = MutableLiveData()
    val artistItemList: MutableLiveData<List<MediaStoreUtils.Artist>> = MutableLiveData()
    val genreItemList: MutableLiveData<List<MediaStoreUtils.Genre>> = MutableLiveData()
    val dateItemList: MutableLiveData<List<MediaStoreUtils.Date>> = MutableLiveData()
    internal val playlists = LibraryPlaylists()
    val playlistList get() = playlists.items
    val folderStructure: MutableLiveData<MediaStoreUtils.FileNode> = MutableLiveData()
    val shallowFolderStructure: MutableLiveData<MediaStoreUtils.FileNode> = MutableLiveData()
    val allFolderSet: MutableLiveData<Set<String>> = MutableLiveData()
    val privatePlaylistList: MutableLiveData<List<PlaylistWithMediaItem>> = MutableLiveData()
    var privatePlaylistId: Long = 0
    private val favoriteWrites = Mutex()

    fun addFavorites(ids: Set<Long>, application: Context, done: (Boolean) -> Unit) {
        viewModelScope.launch {
            done(mergeFavorites(ids, application))
        }
    }

    internal suspend fun mergeFavorites(ids: Set<Long>, application: Context) =
        favoriteWrites.withLock { DatabaseUtils.addFavorites(ids, this, application) }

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