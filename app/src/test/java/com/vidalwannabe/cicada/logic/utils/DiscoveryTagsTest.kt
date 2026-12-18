package com.vidalwannabe.cicada.logic.utils

import java.io.DataOutputStream
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DiscoveryTagsTest {
    @get:Rule val folder = TemporaryFolder()
    private val id = "e97f805a-ab48-4c52-855e-07049142113d"

    @Test fun flacNormalizesIdsDatesAndFractionalTempo() {
        val tags = FlacTags(listOf("musicbrainz_trackid=${id.uppercase()}", "MUSICBRAINZ_ARTISTID=$id; other",
            "MUSICBRAINZ_ALBUMID=not a UUID", "ORIGINALDATE=1994-08-22", "BPM=108,5", "MOOD=Calm"))
        assertEquals(id, tags.id("MUSICBRAINZ_TRACKID"))
        assertEquals(id, tags.id("MUSICBRAINZ_ARTISTID"))
        assertNull(tags.id("MUSICBRAINZ_ALBUMID"))
        assertEquals(1994, tags.originalYear)
        assertEquals(108.5f, tags.bpm)
        assertEquals("Calm", tags["MOOD"])
        assertNull(FlacTags(listOf("BPM=NaN")).bpm)
        assertNull(FlacTags(listOf("ORIGINALDATE=unknown")).originalYear)
    }

    @Test fun id3ReadsPicardFieldsAndSkipsArtworkInBothVersions() {
        for (version in 3..4) {
            val audio = folder.newFile("track-$version.mp3")
            val frames = listOf(
                "APIC" to ByteArray(4096),
                "UFID" to "http://musicbrainz.org\u0000$id".toByteArray(),
                "TXXX" to "\u0003MusicBrainz Artist Id\u0000$id".toByteArray(),
                "TMOO" to "\u0003Calm".toByteArray(),
                "TBPM" to "\u0003123".toByteArray(),
                "TDOR" to "\u00031994".toByteArray()
            )
            fun synchsafe(n: Int) = ((n shr 7) shl 8) or (n and 127)
            DataOutputStream(audio.outputStream()).use { out ->
                out.writeBytes("ID3")
                out.writeByte(version)
                out.writeShort(0)
                out.writeInt(synchsafe(frames.sumOf { it.second.size + 10 }))
                frames.forEach { (name, bytes) ->
                    out.writeBytes(name)
                    out.writeInt(if (version == 4) synchsafe(bytes.size) else bytes.size)
                    out.writeShort(0)
                    out.write(bytes)
                }
            }
            val tags = FlacTags(requireNotNull(Id3Tags.read(audio)))
            assertEquals(id, tags.id("MUSICBRAINZ_TRACKID"))
            assertEquals(id, tags.id("MUSICBRAINZ_ARTISTID"))
            assertEquals(1994, tags.originalYear)
            assertEquals(123f, tags.bpm)
            assertEquals("Calm", tags["MOOD"])
            assertEquals(5, tags.fields.size)
        }
    }

    @Test fun malformedOrTruncatedId3IsIgnored() {
        val bad = folder.newFile("broken.mp3")
        bad.writeBytes("ID3".toByteArray() + byteArrayOf(4, 0, 0, 127, 127, 127, 127))
        assertTrue(Id3Tags.read(bad).isNullOrEmpty())
        bad.writeText("ID3")
        assertTrue(Id3Tags.read(bad).isNullOrEmpty())
    }
}
