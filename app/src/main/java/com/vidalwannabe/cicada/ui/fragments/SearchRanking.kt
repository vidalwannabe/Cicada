package com.vidalwannabe.cicada.ui.fragments

internal enum class Match { EXACT, PREFIX, CONTAINS, RELATED, NONE }

internal fun CharSequence?.matchQuery(query: String): Match = when {
    this == null -> Match.NONE
    length == query.length && startsWith(query, ignoreCase = true) -> Match.EXACT
    startsWith(query, ignoreCase = true) -> Match.PREFIX
    contains(query, ignoreCase = true) -> Match.CONTAINS
    else -> Match.NONE
}

internal inline fun CharSequence?.matchQuery(query: String, related: () -> Boolean): Match {
    val direct = matchQuery(query)
    return if (direct == Match.NONE && related()) Match.RELATED else direct
}

internal data class RankedResults<T>(val items: List<T> = emptyList(), val best: Match = Match.NONE)

internal inline fun <T> List<T>.rankMatches(score: (T) -> Match): RankedResults<T> {
    // Keep library order within ties, without sorting the entire collection on each keystroke.
    val buckets = Match.entries.associateWith { mutableListOf<T>() }
    for (item in this) {
        val match = score(item)
        if (match != Match.NONE) buckets.getValue(match).add(item)
    }
    val best = buckets.entries.firstOrNull { it.value.isNotEmpty() }?.key ?: Match.NONE
    return RankedResults(buckets.values.flatten(), best)
}

/** Extending a query cannot add matches. Retain candidates in library order, since
 * an exact title can become a related result when the next character is typed. */
internal class SearchCandidates<T>(private val library: List<T>) {
    private data class Window<T>(val query: String, val items: List<T>)
    @Volatile private var previous = Window("", library)

    fun rank(query: String, score: (T) -> Match): RankedResults<T> {
        val last = previous
        val candidates = if (query.contains(last.query, ignoreCase = true)) last.items else library
        val ordered = ArrayList<T>()
        val result = candidates.rankMatches { item ->
            val match = score(item)
            if (match != Match.NONE) ordered.add(item)
            match
        }
        // A cancelled search must never publish a partially scanned list.
        previous = Window(query, ordered)
        return result
    }
}
