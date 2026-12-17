package org.akanework.gramophone.ui.components.queue

import org.junit.Assert.assertEquals
import org.junit.Test

class QueueSnapshotTest {
    @Test fun movingShuffledRowsPreservesDisplayedOrderAndPlayerIndices() {
        val orders = listOf(listOf(0, 1, 2, 3), listOf(2, 1, 3, 0), listOf(3, 2, 1, 0))
        for (order in orders) {
            for (from in order.indices) {
                for (to in order.indices) {
                    if (from == to) continue
                    val player = mutableListOf("a", "b", "c", "d")
                    val queue = QueueSnapshot(order.toMutableList(), player.toMutableList())
                    val expected = order.map { player[it] }.toMutableList()
                    expected.add(to, expected.removeAt(from))
                    val move = queue.move(from, to)
                    player.add(move.to, player.removeAt(move.from))
                    assertEquals(expected, order.indices.map { queue[it] })
                    assertEquals(expected, order.indices.map { player[queue.indexAt(it)] })
                    for (row in order.indices) assertEquals(row, queue.rowOf(queue.indexAt(row)))
                }
            }
        }
    }

    @Test fun changingPlaybackOrderMayKeepTheSameStorageIndex() {
        val queue = QueueSnapshot(mutableListOf(2, 0, 1), mutableListOf("a", "b", "c"))

        val move = queue.move(1, 0)

        assertEquals(QueueMove(0, 0), move)
        assertEquals(listOf("a", "c", "b"), (0 until queue.size).map { queue[it] })
    }

    @Test fun removeWhileShuffledAndRepeatTracks() {
        val queue = QueueSnapshot(mutableListOf(2, 0, 1), mutableListOf("a", "b", "a"))
        assertEquals(2, queue.remove(0))
        assertEquals(2, queue.size)
        assertEquals("a", queue[0])
        assertEquals("b", queue[1])
        assertEquals(0, queue.remove(0))
        assertEquals(0, queue.indexAt(0))
        assertEquals("b", queue[0])
    }
}
