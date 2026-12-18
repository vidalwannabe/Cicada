package com.vidalwannabe.cicada.logic.utils

internal object MusicFolders {
    const val PATHS = "music_folder_paths"
    const val RECURSIVE = "music_folder_recursive"

    fun includes(parent: String, roots: Set<String>, recursive: Boolean): Boolean =
        roots.isEmpty() || parent in roots ||
            (recursive && roots.any { parent.startsWith("$it/") })
}
