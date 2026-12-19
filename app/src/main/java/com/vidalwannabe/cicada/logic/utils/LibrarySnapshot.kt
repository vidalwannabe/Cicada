package com.vidalwannabe.cicada.logic.utils

import android.content.Context
import android.os.Bundle
import android.util.AtomicFile
import android.util.Log
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.vidalwannabe.cicada.logic.appPreferences
import com.vidalwannabe.cicada.logic.hasImagePermission
import com.vidalwannabe.cicada.logic.hasScopedStorageWithMediaTypes
import com.vidalwannabe.cicada.logic.utils.MediaStoreUtils as Store
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File

/** Private, disposable cache. Never persist Android Parcels or bitmap data. */
internal class LibrarySnapshot(context: Context) {
    private val file = AtomicFile(File(context.cacheDir, "library-v1.bin"))
    val covers = mutableMapOf<String, FolderCover>()
    private val filters = with(context.appPreferences()) {
        snapshotKey(
            listOf(MusicFolders.PATHS, "folderFilter", TagSeparators.ARTISTS, TagSeparators.GENRES)
                .map { getStringSet(it, null).orEmpty() },
            getBoolean(MusicFolders.RECURSIVE, true), getInt("mediastore_filter", -1),
            if (hasScopedStorageWithMediaTypes()) context.hasImagePermission() else getBoolean("album_covers", false)
        )
    }

    fun restore(): Store.LibraryStoreClass? {
        if (!file.baseFile.exists()) return null
        return try {
            DataInputStream(file.openRead().buffered()).use { input ->
                if (input.readUTF() != filters) return null
                val store = input.readLibrary()
                repeat(input.count()) {
                    covers[input.readUTF()] = FolderCover(input.readLong(), input.text())
                }
                require(input.read() == -1)
                store
            }
        } catch (_: Exception) {
            covers.clear()
            Log.w("CicadaScan", "Invalid library cache")
            null
        }
    }

    fun save(store: Store.LibraryStoreClass) {
        if (store.songList.isEmpty()) {
            file.delete()
            return
        }
        try {
            val stream = file.startWrite()
            try {
                val output = DataOutputStream(stream.buffered())
                output.writeUTF(filters)
                output.writeLibrary(store)
                output.writeInt(covers.size)
                covers.forEach { (path, entry) ->
                    output.writeUTF(path)
                    output.writeLong(entry.modified)
                    output.text(entry.name)
                }
                output.flush()
                file.finishWrite(stream)
            } catch (failure: Exception) {
                file.failWrite(stream)
                throw failure
            }
        } catch (failure: Exception) {
            Log.w("CicadaScan", "Cache write skipped: ${failure.javaClass.simpleName}")
        }
    }
}

private fun DataOutputStream.text(value: CharSequence?) {
    writeBoolean(value != null)
    if (value != null) writeUTF(value.toString())
}
private fun DataInputStream.text() = if (readBoolean()) readUTF() else null
private fun DataOutputStream.id(value: Long?) {
    writeBoolean(value != null)
    if (value != null) writeLong(value)
}
private fun DataInputStream.id() = if (readBoolean()) readLong() else null
private fun DataInputStream.count() = readInt().also { require(it in 0..1_000_000) }

@Suppress("DEPRECATION")
private fun DataOutputStream.writeSong(song: MediaItem) {
    writeUTF(song.mediaId)
    text(song.localConfiguration?.uri?.toString())
    val m = song.mediaMetadata
    text(m.title)
    text(m.writer)
    text(m.compilation)
    text(m.composer)
    text(m.artist)
    text(m.albumTitle)
    text(m.albumArtist)
    text(m.artworkUri?.toString())
    text(m.genre)
    id(m.trackNumber?.toLong())
    id(m.discNumber?.toLong())
    id(m.recordingDay?.toLong())
    id(m.recordingMonth?.toLong())
    id(m.recordingYear?.toLong())
    id(m.releaseYear?.toLong())
    val extras = m.extras
    writeInt(extras?.size() ?: 0)
    extras?.keySet()?.forEach { key ->
        writeUTF(key)
        when (val value = extras[key]) {
            null, is String -> { writeByte(0); text(value as String?) }
            is Long -> { writeByte(1); writeLong(value) }
            is Int -> { writeByte(2); writeInt(value) }
            is Float -> { writeByte(3); writeFloat(value) }
            is Boolean -> { writeByte(4); writeBoolean(value) }
            is Array<*> -> { writeByte(5); writeInt(value.size); value.forEach { writeUTF(it as String) } }
            else -> error("Unknown metadata type")
        }
    }
}

private fun DataInputStream.readSong(): MediaItem {
    val song = MediaItem.Builder().setMediaId(readUTF()).setUri(text()?.toUri())
    val metadata = MediaMetadata.Builder().setIsBrowsable(false).setIsPlayable(true)
        .setTitle(text()).setWriter(text()).setCompilation(text()).setComposer(text())
        .setArtist(text()).setAlbumTitle(text()).setAlbumArtist(text())
        .setArtworkUri(text()?.toUri()).setGenre(text())
        .setTrackNumber(id()?.toInt()).setDiscNumber(id()?.toInt())
        .setRecordingDay(id()?.toInt()).setRecordingMonth(id()?.toInt())
        .setRecordingYear(id()?.toInt()).setReleaseYear(id()?.toInt())
    val extras = Bundle()
    repeat(count()) {
        val key = readUTF()
        when (readByte().toInt()) {
            0 -> extras.putString(key, text())
            1 -> extras.putLong(key, readLong())
            2 -> extras.putInt(key, readInt())
            3 -> extras.putFloat(key, readFloat())
            4 -> extras.putBoolean(key, readBoolean())
            5 -> extras.putStringArray(key, Array(count()) { readUTF() })
            else -> error("Unknown metadata type")
        }
    }
    return song.setMimeType(extras.getString("AudioMime"))
        .setMediaMetadata(metadata.setExtras(extras).build()).build()
}

// Store each track once. Playlist-only tracks can be outside the current folder filters.
private fun DataOutputStream.writeLibrary(store: Store.LibraryStoreClass) {
    val tracks = store.songList
    val positions = tracks.mapIndexed { i, song -> song.mediaId to i }.toMap()
    writeInt(tracks.size)
    tracks.forEach { writeSong(it) }
    fun items(groups: List<Store.Item>) {
        writeInt(groups.size)
        for (item in groups) {
            id(item.id)
            text(item.title)
            val songs = item.songList
            writeInt(songs.size)
            for (song in songs) {
                val index = positions[song.mediaId]
                writeInt(index ?: -1)
                if (index == null) writeSong(song)
            }
            when (item) {
                is Store.Album -> {
                    text(item.artist)
                    id(item.artistId)
                    id(item.albumYear?.toLong())
                    text(item.cover?.toString())
                }
                is Store.Artist -> {
                    writeInt(item.albumList.size)
                    item.albumList.forEach { id(it.id) }
                }
            }
        }
    }
    items(store.albumList)
    items(store.albumArtistList)
    items(store.artistList)
    items(store.genreList)
    items(store.dateList)
    items(store.playlistList.filterNot { it is Store.RecentlyAdded })
    writeInt(store.folders.size)
    store.folders.forEach { writeUTF(it) }
}

private fun DataInputStream.readLibrary(): Store.LibraryStoreClass {
    val root = Store.FileNode("storage")
    val shallow = Store.FileNode("shallow")
    val recent = java.util.PriorityQueue<Pair<Long, MediaItem>>(compareByDescending { it.first })
    val tracks = MutableList(count()) {
        val song = readSong()
        val path = requireNotNull(song.localConfiguration?.uri?.path)
        val extras = requireNotNull(song.mediaMetadata.extras)
        val album = if (extras.containsKey("AlbumId")) extras.getLong("AlbumId") else null
        Store.addToFolders(File(path), root, shallow, song, album)
        if (extras.containsKey("AddDate")) recent.add(extras.getLong("AddDate") to song)
        song
    }
    fun <T> groups(create: (Long?, String?, MutableList<MediaItem>) -> T) = MutableList(count()) {
        val key = id()
        val name = text()
        val songs = MutableList(count()) {
            val index = readInt()
            if (index == -1) readSong() else tracks[index]
        }
        create(key, name, songs)
    }
    val albums = groups<Store.Album> { key, name, songs ->
        Store.AlbumImpl(key, name, text(), id(), id()?.toInt(), text()?.toUri(), songs)
    }
    val byId = albums.associateBy { it.id }
    fun artists() = groups { key, name, songs ->
        Store.Artist(key, name, songs, MutableList(count()) { byId.getValue(id()) })
    }
    val albumArtists = artists()
    val artists = artists()
    val genres = groups { key, name, songs -> Store.Genre(key, name, songs) }
    val dates = groups { key, name, songs -> Store.Date(requireNotNull(key), name, songs) }
    val playlists = groups { key, name, songs -> Store.Playlist(requireNotNull(key), name, songs) }
    playlists.add(Store.RecentlyAdded(System.currentTimeMillis() / 1000 - 14 * 86400, recent))
    val folders = List(count()) { readUTF() }.toSet()
    return Store.LibraryStoreClass(tracks, albums, albumArtists, artists, genres, dates, playlists, root, shallow, folders)
}

/** Length prefixes keep a single folder containing a comma distinct from two folder names. */
internal fun snapshotKey(
    filters: List<Set<String>>, recursive: Boolean, duration: Int, imageAccess: Boolean
): String = buildString {
    append("$recursive:$duration:$imageAccess")
    for (values in filters) {
        append("|${values.size}|")
        for (value in values.sorted()) append("${value.length}:$value")
    }
}
