package org.akanework.gramophone

import org.akanework.gramophone.logic.utils.FlacReader
import org.akanework.gramophone.logic.utils.FlacTags
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FlacReaderTest {
    @Test fun releaseTypesRespectExplicitTagsAndSecondaryTypes() {
        assertEquals("single", FlacTags(listOf("type= Single ", "ALBUMTYPE=album")).releaseType("1"))
        assertEquals("compilation", FlacTags(listOf("MUSICBRAINZ_ALBUMTYPE=Album; Compilation")).releaseType(null))
        assertEquals("ep", FlacTags(listOf("TYPE=EP")).releaseType(null))
        assertEquals("compilation", FlacTags.EMPTY.releaseType("1"))
        assertNull(FlacTags.EMPTY.releaseType(null))
    }

    @get:Rule val folder = TemporaryFolder()

    @Test fun readsAllPerformersInFileOrderAndKeepsAlbumArtistSeparate() {
        val file = folder.newFile("sample.flac")
        javaClass.getResourceAsStream("/multiple-tags.flac")!!.use { file.writeBytes(it.readBytes()) }
        val info = requireNotNull(FlacReader.read(file))
        assertEquals(listOf("Kanye West", "The Weeknd", "Lil Baby"), info.tags.values("ARTIST"))
        assertEquals(listOf("Hip Hop", "Gospel"), info.tags.values("genre"))
        assertEquals("Kanye West", info.tags["ALBUMARTIST"])
        assertEquals("a=b", info.tags["CUSTOM"])
        assertEquals(5, info.tags.number("TRACKNUMBER"))
        assertEquals(44100, info.sampleRate)
        assertEquals(16, info.bitsPerSample)
        assertEquals(2, info.channels)
    }

    @Test fun preservesPunctuationAndRawDuplicatesWithoutDuplicatingLibraryEntries() {
        val tags = FlacTags(listOf(
            "ARTIST=Tyler, The Creator", "ARTIST=Simon & Garfunkel",
            "artist=tyler, the creator", "ARTIST=  "
        ))
        assertEquals(listOf("Tyler, The Creator", "Simon & Garfunkel"), tags.values("artist"))
        assertEquals(4, tags.fields.size)
    }

    @Test fun truncatedMetadataFallsBackToMediaStore() {
        val file = folder.newFile("broken.flac")
        file.writeBytes("fLaC".toByteArray() + byteArrayOf(0, 0, 0, 34))
        assertNull(FlacReader.read(file))
    }
}
