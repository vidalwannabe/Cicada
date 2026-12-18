package com.vidalwannabe.cicada.ui.compose

import com.vidalwannabe.cicada.core.playback.Quality
import com.vidalwannabe.cicada.core.playback.qualityOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CoverLoaderTest {
    @Test fun localArtStopsAllFallbacks() = runBlocking {
        assertEquals("local", resolveCover({ "local" }, { error("alternate") },
            { error("embedded") }, { error("remote") }))
        assertEquals("track", resolveCover({ null }, { "track" },
            { error("embedded") }, { error("remote") }))
    }

    @Test fun filePicturePreventsAnOnlineLookup() = runBlocking {
        assertEquals("file", resolveCover({ null }, { null }, { "file" }, { error("remote") }))
    }

    @Test fun remoteIsLastAndOptional() = runBlocking {
        val calls = mutableListOf<String>()
        val art = resolveCover({ calls += "album"; null }, { calls += "track"; null },
            { calls += "file"; null }, { calls += "remote"; "art" })
        assertEquals("art", art)
        assertEquals(listOf("album", "track", "file", "remote"), calls)
        assertNull(resolveCover<String>({ null }, { null }, { null }, { null }))
    }

    @Test fun thumbnailsShareSizesWithoutLimitingPlayerArtwork() {
        assertEquals(224, thumbnailEdge(46))
        assertEquals(224, thumbnailEdge(224))
        assertEquals(448, thumbnailEdge(225))
        assertEquals(768, thumbnailEdge(615))
        assertNull(thumbnailEdge(769))
    }

    @Test fun badgesRequireSpecificFormats() {
        assertEquals(Quality.LOSSLESS, qualityOf("audio/FLAC"))
        assertEquals(Quality.LOSSLESS, qualityOf("audio/mp4", "alac"))
        assertEquals(Quality.ATMOS, qualityOf("audio/eac3-joc"))
        assertEquals(Quality.ATMOS, qualityOf(null, "ec+3"))
        assertNull(qualityOf("audio/eac3"))
        assertNull(qualityOf("audio/aac"))
        assertNull(qualityOf(null))
    }
}
