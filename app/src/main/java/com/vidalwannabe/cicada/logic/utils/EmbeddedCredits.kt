package com.vidalwannabe.cicada.logic.utils

import android.os.Bundle

/** Do not duplicate long biographies in Media3 items or binder transactions.
 * The index only identifies a file with an embedded text. Read it on demand. */
internal enum class Note(val flag: String, vararg val fields: String) {
    ARTIST("HasArtistInfo", "ARTISTBIO", "ARTIST BIO", "ARTISTBIOGRAPHY", "BIOGRAPHY"),
    ALBUM("HasAlbumInfo", "ALBUMDESCRIPTION", "ALBUM DESCRIPTION", "ALBUMREVIEW", "REVIEW"),
    SONG("HasSongInfo", "DESCRIPTION", "TRACKDESCRIPTION", "SONG DESCRIPTION")
}

internal fun FlacTags.text(note: Note) = note.fields.firstNotNullOfOrNull { this[it] }

internal fun Bundle.indexCredits(tags: FlacTags) {
    if (tags.fields.isEmpty()) return
    for (note in Note.entries) if (tags[note.flag] == "1" || tags.text(note) != null) putBoolean(note.flag, true)
    (tags["LABEL"] ?: tags["ORGANIZATION"] ?: tags["PUBLISHER"])?.let { putString("Label", it.take(160)) }
    tags["MOOD"]?.let { putString("Mood", it.take(100)) }
    tags.id("MUSICBRAINZ_TRACKID")?.let { putString("RecordingMbid", it) }
    tags.id("MUSICBRAINZ_ARTISTID")?.let { putString("ArtistMbid", it) }
    tags.id("MUSICBRAINZ_ALBUMID")?.let { putString("AlbumMbid", it) }
    tags.id("MUSICBRAINZ_RELEASEGROUPID")?.let { putString("ReleaseGroupMbid", it) }
    tags.originalYear?.let { putInt("OriginalYear", it) }
    tags.bpm?.let { putFloat("Bpm", it) }
}
