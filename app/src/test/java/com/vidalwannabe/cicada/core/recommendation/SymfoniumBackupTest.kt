package com.vidalwannabe.cicada.core.recommendation

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.*
import org.junit.Test

class SymfoniumBackupTest {
    private val uri = "content://com.android.externalstorage.documents/tree/song"
    private val json = """[{"songs":[{"externalId":"$uri","file":"Music/A.flac","isFavorite":true,
        "playCount":2,"skipCount":1,"resumePoint":17,"userRating":10,"favDate":"2026-11-10 00:00:00"}],
        "artists":[{"externalId":"joao/","isFavorite":true}],
        "albums":[{"externalId":"Live/abc","isFavorite":true}],
        "history":[{"externalId":"$uri","played":true,"date":1000,"duration":33},
        {"externalId":"$uri","skipped":true,"date":2000,"duration":1},
        {"externalId":"lost","played":true,"date":3000,"duration":30}]}]"""
    private fun archive(entry: String = "user_data.json") = ByteArrayOutputStream().apply {
        ZipOutputStream(this).use { zip ->
            for ((name, text) in listOf("providers.enc" to "opaque", "settings.enc" to "opaque",
                "playlists.json" to "not read", entry to json)) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(text.toByteArray())
                zip.closeEntry()
            }
        }
    }.toByteArray().inputStream()

    private fun match() = matchSymfonium(readSymfonium(archive()),
        listOf("/storage/emulated/0/Music/A.flac" to "12"),
        listOf("Live" to "a", "Live" to "b"), listOf("João"))

    @Test fun onlyMatchesUniqueLocalItems() {
        val data = match()
        assertEquals("2026-11-10 00:00:00", data.songs[12L])
        assertEquals(setOf("joão"), data.artists.keys)
        assertTrue(data.albums.isEmpty())
        assertEquals(1, data.missing[ImportPart.ALBUMS])
        assertEquals(17, data.tracks["12"]?.resumeSeconds)
    }

    @Test fun separatesEventsAndPreservesSessionAcrossImports() {
        val data = match()
        assertEquals(data.history, match().history)
        assertEquals(1, data.missing[ImportPart.HISTORY])
        assertEquals(33000L, data.events(setOf(ImportPart.HISTORY, ImportPart.PLAYS)).single().millis)
        assertTrue(data.events(setOf(ImportPart.SKIPS, ImportPart.HISTORY)).single().skipped)
        assertTrue(data.events(setOf(ImportPart.PLAYS)).isEmpty())
    }

    @Test fun duplicateImportsPreserveLocalPlays() {
        assertEquals(9, mergedPlays(7, 0, 2))
        assertEquals(9, mergedPlays(9, 2, 2))
        assertEquals(10, mergedPlays(9, 2, 3))
        assertEquals(10, mergedPlays(10, 3, 1))
    }

    @Test(expected = ProtectedBackup::class)
    fun rejectsProtectedUserData() { readSymfonium(archive("user_data.enc")) }
}
