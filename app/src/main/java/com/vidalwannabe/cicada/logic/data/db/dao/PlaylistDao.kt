package com.vidalwannabe.cicada.logic.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.vidalwannabe.cicada.logic.data.db.entity.PLAYLIST_TABLE_NAME
import com.vidalwannabe.cicada.logic.data.db.entity.Playlist
import com.vidalwannabe.cicada.logic.data.db.entity.PlaylistWithMediaItem

@Dao
interface PlaylistDao {
    /**
     * Add a new playlist.
     */
    @Transaction
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun addPlaylist(playlist: Playlist)

    /**
     * Delete playlist.
     */
    @Transaction
    @Delete
    fun removePlaylist(playlist: Playlist): Int

    /**
     * Delete playlist with playlist ID.
     */
    @Transaction
    @Query("DELETE FROM `$PLAYLIST_TABLE_NAME` WHERE ${Playlist.PLAYLIST_ID_COLUMN} = :playlistId")
    fun removePlaylistById(playlistId: Long): Int

    // Negative IDs below the built-in lists are reserved for Cicada playlists.
    @Query("SELECT * FROM playlistTable WHERE playlistId < -3 ORDER BY playlistId")
    fun localPlaylists(): List<Playlist>

    @Query("SELECT mediaItemId FROM playlistMediaItemCrossRef WHERE playlistId = :id ORDER BY rowid")
    fun orderedTracks(id: Long): List<Long>

    @Insert
    fun createLocal(playlist: Playlist)

    @Query("UPDATE `$PLAYLIST_TABLE_NAME` SET `${Playlist.NAME_COLUMN}` = :name WHERE `${Playlist.PLAYLIST_ID_COLUMN}` = :playlistId")
    fun renameLocal(playlistId: Long, name: String): Int


    @Transaction
    @Query("SELECT * FROM `$PLAYLIST_TABLE_NAME` WHERE playlistId >= -3")
    fun getBuiltInPlaylists(): List<PlaylistWithMediaItem>

    /**
     * Get playlist and its song with given playlist ID.
     */
    @Transaction
    @Query("SELECT * FROM `$PLAYLIST_TABLE_NAME` WHERE `${Playlist.PLAYLIST_ID_COLUMN}` = :playlistId")
    fun getPlaylistWithMediaItems(playlistId: Long): PlaylistWithMediaItem
}