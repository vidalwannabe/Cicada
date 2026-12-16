package org.akanework.gramophone

import org.akanework.gramophone.logic.utils.LocalLyrics
import org.akanework.gramophone.logic.utils.LrcUtils
import org.akanework.gramophone.logic.utils.TtmlLyrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class LocalLyricsTest {
    @get:Rule val folder = TemporaryFolder()

    @Test fun matchingTtmlTakesPrecedenceAndEmptyTtmlFallsBackToLrc() {
        val audio = folder.newFile("01. Song.flac")
        folder.newFile("01. Song.LRC").writeText("\uFEFF[01:23]Line")
        val ttml = folder.newFile("01. Song.ttml")
        ttml.writeText("""<tt><body><div><p begin="1.25s" dur="2s">First</p></div></body></tt>""")
        val first = LocalLyrics.load(audio, false)!!.single()
        assertEquals("First", first.content)
        assertEquals(1250L, first.startTimestamp)
        assertEquals(3250L, first.endTimestamp)
        ttml.writeText("<tt><body/></tt>")
        val line = LocalLyrics.load(audio, false)!!.single()
        assertEquals("Line", line.content)
        assertEquals(83000L, line.startTimestamp)
    }

    @Test fun unrelatedFilenamesAreIgnoredAndFolderAccessCanSupplyMissingLyrics() {
        val audio = folder.newFile("Song.mp3")
        folder.newFile("Song 2.lrc").writeText("[00:01]Other song")
        assertNull(LocalLyrics.load(audio, true))
        val lyrics = LocalLyrics.load(audio, true) { extension ->
            if (extension == "lrc") "[00:02.45] From folder ".byteInputStream() else null
        }
        assertEquals("From folder", lyrics!!.single().content)
        assertEquals(2450L, lyrics.single().startTimestamp)
    }

    @Test fun timedWordsKeepSpacesAndTranslationsSeparate() {
        val lines = TtmlLyrics.parse(
            """<tt xmlns="http://www.w3.org/ns/ttml" xmlns:ttm="http://www.w3.org/ns/ttml#metadata">
                <body><div>
                <p begin="00:01:02.100" ttm:agent="v1"><span begin="1:02.1" end="1:03">One</span> <span begin="63s" end="64500ms">two</span><span ttm:role="x-translation">Um dois</span></p>
                <p begin="65s" ttm:agent="v2">Three<br/>four</p>
                </div></body></tt>""", true
        )
        assertEquals("One two", lines.first().content)
        assertEquals("Um dois", lines.first().translationContent)
        assertEquals(62100L, lines.first().startTimestamp)
        assertEquals(listOf(Triple(3, 62100L, 63000L), Triple(7, 63000L, 64500L)), lines.first().wordTimestamps)
        assertEquals("Three\nfour", lines.last().content)
        assertEquals(LrcUtils.Label.Voice2, lines.last().label)
    }

    @Test(expected = IllegalArgumentException::class)
    fun noExternalXmlResources() {
        TtmlLyrics.parse("""<!DOCTYPE tt SYSTEM "external.dtd"><tt/>""", true)
    }
}
