package com.vidalwannabe.cicada.ui

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.vidalwannabe.cicada.logic.data.db.AppDatabase
import com.vidalwannabe.cicada.logic.data.db.entity.MediaItem
import com.vidalwannabe.cicada.logic.data.db.entity.Playlist
import com.vidalwannabe.cicada.logic.data.db.entity.PlaylistMediaItemCrossRef
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal val Store.Playlist.isLocal get() = id < -3L

/** Serialize edits with rescans. MediaStore playlists stay read-only. */
internal class LibraryPlaylists {
    val items = MutableLiveData<List<Store.Playlist>>()
    private val lock = Mutex()
    private var index = LibraryIndex()

    suspend fun refresh(context: Context, scanned: List<Store.Playlist>, snapshot: LibraryIndex) = lock.withLock {
        index = snapshot
        val local = try {
            withContext(Dispatchers.IO) {
                val dao = AppDatabase.getInstance(context).playlistDao()
                dao.localPlaylists().map { list ->
                    Store.Playlist(list.playlistId, list.name, dao.orderedTracks(list.playlistId)
                        .mapNotNullTo(mutableListOf()) { index.tracks[it.toString()] })
                }
            }
        } catch (error: android.database.SQLException) {
            android.util.Log.e("LibraryPlaylists", "Could not load local playlists", error)
            items.value.orEmpty().filter { it.isLocal }
        }
        items.value = local + scanned
    }

    suspend fun save(context: Context, id: Long?, name: String, trackIds: List<String>): Store.Playlist =
        lock.withLock {
            val current = items.value.orEmpty()
            val target = id ?: (current.minOfOrNull { it.id }?.coerceAtMost(-3L) ?: -3L) - 1L
            val existing = current.firstOrNull { it.id == target }
            require(target < -3 && (id == null || existing != null))
            require(name.isNotBlank() && (id != null || current.none { it.title.equals(name, true) }))
            val updated = withContext(Dispatchers.IO) {
                val db = AppDatabase.getInstance(context)
                val ids = trackIds.distinct().map { it.toLong() }
                val dao = db.playlistDao()
                db.runInTransaction {
                    if (id == null) dao.createLocal(Playlist(target, name, null))
                    db.mediaItemDao().addMediaItems(ids.map(::MediaItem))
                    db.mediaItemDao().addMemberships(ids.map { PlaylistMediaItemCrossRef(target, it) })
                }
                Store.Playlist(target, name, dao.orderedTracks(target)
                    .mapNotNullTo(mutableListOf()) { index.tracks[it.toString()] })
            }
            items.value = if (id == null) listOf(updated) + current
                else current.map { if (it.id == id) updated else it }
            updated
        }

    suspend fun update(context: Context, id: Long, name: String, trackIds: List<String>): Store.Playlist =
        lock.withLock {
            require(id < -3L)
            val current = items.value.orEmpty()
            require(current.any { it.id == id })
            require(name.isNotBlank() && current.none { it.id != id && it.title.equals(name, true) })
            val updated = withContext(Dispatchers.IO) {
                val db = AppDatabase.getInstance(context)
                val ids = trackIds.distinct().map { it.toLong() }
                val dao = db.playlistDao()
                db.runInTransaction {
                    dao.renameLocal(id, name)
                    db.mediaItemDao().clearPlaylist(id)
                    db.mediaItemDao().addMediaItems(ids.map(::MediaItem))
                    db.mediaItemDao().addMemberships(ids.map { PlaylistMediaItemCrossRef(id, it) })
                }
                Store.Playlist(id, name, dao.orderedTracks(id)
                    .mapNotNullTo(mutableListOf()) { index.tracks[it.toString()] })
            }
            items.value = current.map { if (it.id == id) updated else it }
            updated
        }

    suspend fun removeTrack(context: Context, id: Long, mediaId: String): Store.Playlist? =
        lock.withLock {
            require(id < -3L)
            val current = items.value.orEmpty()
            val existing = current.firstOrNull { it.id == id } ?: return@withLock null
            val trackId = mediaId.toLongOrNull() ?: return@withLock existing
            val updated = withContext(Dispatchers.IO) {
                val db = AppDatabase.getInstance(context)
                val dao = db.playlistDao()
                db.mediaItemDao().removeMediaItemFromPlaylist(id, trackId)
                Store.Playlist(id, existing.title, dao.orderedTracks(id)
                    .mapNotNullTo(mutableListOf()) { index.tracks[it.toString()] })
            }
            items.value = current.map { if (it.id == id) updated else it }
            updated
        }

    suspend fun delete(context: Context, id: Long) = lock.withLock {
        require(id < -3L)
        withContext(Dispatchers.IO) {
            // Deletes only the local Room playlist row and cross-ref memberships; audio files are never touched.
            AppDatabase.getInstance(context).playlistDao().removePlaylistById(id)
        }
        items.value = items.value.orEmpty().filterNot { it.id == id }
    }
}
