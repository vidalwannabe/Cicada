package org.akanework.gramophone.ui.components.queue

/**
 * Playback order can differ from storage order when shuffle is enabled.
 * All row operations receive display positions and return player indices.
 */
internal data class QueueSnapshot<T>(
    private val order: MutableList<Int> = mutableListOf(),
    private val items: MutableList<T> = mutableListOf()
) {
    val size get() = order.size

    fun indexAt(row: Int): Int = order[row]
    fun rowOf(index: Int): Int = order.indexOf(index)
    operator fun get(row: Int): T = items[indexAt(row)]

    fun remove(row: Int): Int {
        val index = order.removeAt(row)
        order.replaceAll { if (it > index) it - 1 else it }
        items.removeAt(index)
        return index
    }

    fun move(fromRow: Int, toRow: Int): QueueMove {
        val item = this[fromRow]
        val from = remove(fromRow)
        // Put the item immediately after its new predecessor in playback order.
        val to = if (toRow > 0) order[toRow - 1] + 1 else 0
        order.replaceAll { if (it >= to) it + 1 else it }
        order.add(toRow, to)
        items.add(to, item)
        return QueueMove(from, to)
    }
}

internal data class QueueMove(val from: Int, val to: Int)
