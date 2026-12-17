package org.akanework.gramophone.logic.utils

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.akanework.gramophone.logic.data.db.AppDatabase
import org.akanework.gramophone.logic.data.db.entity.MediaItem
import org.akanework.gramophone.logic.data.db.entity.PlaylistMediaItemCrossRef
import org.akanework.gramophone.logic.data.db.entity.Playlist
import org.akanework.gramophone.logic.data.db.entity.PlaylistWithMediaItem
import org.akanework.gramophone.ui.LibraryViewModel

object DatabaseUtils {

    suspend fun getPrivatePlaylist(
        libraryViewModel: LibraryViewModel,
        context: Context,
    ) {
        try {
            val internalList: MutableList<PlaylistWithMediaItem>
            var favouritePlaylistId: Long = 0
            withContext(Dispatchers.IO) {
                val database = AppDatabase.getInstance(context)
                val playlistDao = database.playlistDao()
                internalList = playlistDao.getAllPlaylists().toMutableList()
                val favouritePlaylist = internalList.find { it.playlist.name == "favourite" }
                if (favouritePlaylist == null) {
                    val newPlaylist = Playlist(0, "favourite", null)
                    playlistDao.addPlaylist(newPlaylist)
                    internalList.add(
                        PlaylistWithMediaItem(
                            newPlaylist,
                            mutableListOf()
                        )
                    )
                    favouritePlaylistId = 0
                } else {
                    favouritePlaylistId = favouritePlaylist.playlist.playlistId
                }
                withContext(Dispatchers.Main) {
                    libraryViewModel.privatePlaylistId = favouritePlaylistId
                    libraryViewModel.privatePlaylistList.value = internalList
                }
            }
        } catch (e: Exception) {
            Log.e("DatabaseUtils", "Error getting private playlist", e)
        }
    }

    suspend fun addFavorites(ids: Set<Long>, model: LibraryViewModel, context: Context): Boolean {
        val playlistId = model.privatePlaylistId
        return try {
            val updated = withContext(Dispatchers.IO) {
                val database = AppDatabase.getInstance(context)
                val dao = database.mediaItemDao()
                database.runInTransaction {
                    dao.addMediaItems(ids.map(::MediaItem))
                    dao.addMemberships(ids.map { PlaylistMediaItemCrossRef(playlistId, it) })
                }
                database.playlistDao().getPlaylistWithMediaItems(playlistId)
            }
            val playlists = model.privatePlaylistList
            playlists.value = playlists.value?.map {
                if (it.playlist.playlistId == playlistId) updated else it
            }
            true
        } catch (e: android.database.SQLException) {
            Log.e("DatabaseUtils", "Failed to save favorites", e)
            false
        }
    }

    suspend fun addSongToPlaylist(
        mediaItemId: Long,
        playlistId: Long,
        libraryViewModel: LibraryViewModel,
        context: Context,
    ) {
        try {
            withContext(Dispatchers.IO) {
                val database = AppDatabase.getInstance(context)
                val mediaItemDao = database.mediaItemDao()
                mediaItemDao.addMediaItem(MediaItem(mediaItemId))
                mediaItemDao.addMediaItemToPlaylist(playlistId, mediaItemId)
            }
            withContext(Dispatchers.Main) {
                val playlists = libraryViewModel.privatePlaylistList
                playlists.value = playlists.value?.map { playlist ->
                    if (playlist.playlist.playlistId == playlistId &&
                        playlist.mediaItems.none { it.mediaItemId == mediaItemId }) {
                        playlist.copy(mediaItems = (playlist.mediaItems + MediaItem(mediaItemId)).toMutableList())
                    } else playlist
                }
            }
        } catch (e: Exception) {
            Log.e("DatabaseUtils", "Error adding song to playlist", e)
        }
    }

    suspend fun removeFromPlaylist(
        mediaItemId: Long,
        playlistId: Long,
        libraryViewModel: LibraryViewModel,
        context: Context
    ) {
        try {
            withContext(Dispatchers.IO) {
                val database = AppDatabase.getInstance(context)
                val mediaItemDao = database.mediaItemDao()
                mediaItemDao.removeMediaItemFromPlaylist(playlistId, mediaItemId)
            }
            withContext(Dispatchers.Main) {
                val playlists = libraryViewModel.privatePlaylistList
                playlists.value = playlists.value?.map { playlist ->
                    if (playlist.playlist.playlistId == playlistId) {
                        playlist.copy(mediaItems = playlist.mediaItems.filterNot {
                            it.mediaItemId == mediaItemId
                        }.toMutableList())
                    } else playlist
                }
            }
        } catch (e: Exception) {
            Log.e("DatabaseUtils", "Error removing song from playlist", e)
        }
    }

    suspend fun favouriteSong(
        mediaItemId: Long,
        libraryViewModel: LibraryViewModel,
        context: Context
    ) {
        addSongToPlaylist(mediaItemId, libraryViewModel.privatePlaylistId, libraryViewModel, context)
    }

    suspend fun removeFavouriteSong(
        mediaItemId: Long,
        libraryViewModel: LibraryViewModel,
        context: Context
    ) {
        removeFromPlaylist(mediaItemId, libraryViewModel.privatePlaylistId, libraryViewModel, context)
    }

    fun checkIfFavourite(
        mediaItemId: Long,
        libraryViewModel: LibraryViewModel
    ) : Boolean {
        return isFavourite(mediaItemId, libraryViewModel)
    }

    fun isFavourite(
        mediaItemId: Long,
        libraryViewModel: LibraryViewModel
    ) : Boolean {
        return libraryViewModel.privatePlaylistList.value?.find {
            it.playlist.playlistId == libraryViewModel.privatePlaylistId
        }?.mediaItems?.any {
            it.mediaItemId == mediaItemId
        } == true
    }
}
