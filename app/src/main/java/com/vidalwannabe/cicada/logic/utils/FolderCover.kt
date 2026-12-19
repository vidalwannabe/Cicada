package com.vidalwannabe.cicada.logic.utils

import java.io.File

/** Cache negative lookups too. A directory timestamp changes when a file is added, renamed or removed. */
internal data class FolderCover(val modified: Long, val name: String?) {
    fun validAt(stamp: Long) = stamp > 0 && stamp == modified
}

internal fun bestCover(files: Array<File>): File? {
    var best: File? = null
    var highest = 2
    for (file in files) {
        val format = when (file.extension) {
            "jpg" -> 4
            "png" -> 3
            "jpeg" -> 2
            "bmp", "tiff", "tif", "webp" -> 1
            else -> continue
        }
        val name = file.nameWithoutExtension
        val score = format + when {
            name == "albumart" -> 24
            name == "cover" -> 20
            name.startsWith("albumart") -> 16
            name.startsWith("cover") -> 12
            name.contains("albumart") -> 8
            name.contains("cover") -> 4
            else -> 0
        }
        if (score > highest) {
            best = file
            highest = score
        }
    }
    return best
}
