package com.vidalwannabe.cicada.core.playback

/** Keep legacy keys readable. Look up each queued item once, even for repeated songs. */
internal object QueueStorage {
    fun parse(values: Set<String>, order: String): List<String> {
        if (order.isEmpty()) return emptyList()
        if (order.startsWith("v2:")) {
            val sorted = values.sorted()
            return order.substring(3).split(',').map { sorted[it.toInt()] }
        }
        val index = HashMap<Int, String>(values.size)
        values.forEach { index.putIfAbsent(it.hashCode(), it) }
        return order.split(',').map { index.getValue(it.toInt()) }
    }

    fun dump(items: List<String>): Pair<Set<String>, String> {
        val values = items.toSet()
        val hashes = HashSet<Int>(values.size)
        if (values.all { hashes.add(it.hashCode()) }) {
            return values to items.joinToString(",") { it.hashCode().toString() }
        }
        // A hash collision needs unambiguous indexes independent of StringSet iteration order.
        val positions = values.sorted().withIndex().associate { it.value to it.index }
        return values to items.joinToString(",", prefix = "v2:") { positions.getValue(it).toString() }
    }
}
