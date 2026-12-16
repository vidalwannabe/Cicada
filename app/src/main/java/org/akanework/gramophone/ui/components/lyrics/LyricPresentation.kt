package org.akanework.gramophone.ui.components.lyrics

internal const val LYRIC_DEFAULT_SIZE = .98f

// RecyclerView partial update payloads.
internal const val LYRIC_REMOVE_HIGHLIGHT = 0
internal const val LYRIC_SET_HIGHLIGHT = 1
internal const val LYRIC_REMOVE_BLUR = 2
internal const val LYRIC_SET_BLUR = 3
internal const val LYRIC_UPDATE_PROGRESS = 4
internal const val LYRIC_REMOVE_ANIMATOR = 5

// RecyclerView holder types.
internal const val LYRIC_COMMON = 1000
internal const val LYRIC_COMMON_TRANSLATION = 1001
internal const val LYRIC_SYLLABLE = 1002
internal const val LYRIC_SYLLABLE_TRANSLATION = 1003
internal const val LYRIC_CONTENT = 1004
internal const val LYRIC_EMPTY = 1005
