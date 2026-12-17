package org.akanework.gramophone.logic.utils

/** Delimiters are literal strings. Never split a tag on punctuation without an explicit preference. */
internal class TagSeparators(values: Collection<String>) {
    companion object {
        const val ARTISTS = "tag_separators_artists"
        const val GENRES = "tag_separators_genres"
    }

    private val delimiters = values.filterNot(String::isBlank).distinct()
        .sortedByDescending(String::length).toTypedArray()

    fun split(tags: List<String>): List<String> {
        val names = linkedMapOf<String, String>()
        for (raw in tags) {
            val parts = if (delimiters.isEmpty()) listOf(raw) else raw.split(*delimiters)
            for (part in parts) {
                val name = part.trim()
                if (name.isNotEmpty() && !name.equals("<unknown>", true)) {
                    names.putIfAbsent(name.lowercase(), name)
                }
            }
        }
        return names.values.toList()
    }
}
