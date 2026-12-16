package org.akanework.gramophone.ui.fragments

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
