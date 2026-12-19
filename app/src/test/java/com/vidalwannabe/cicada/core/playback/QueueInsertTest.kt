package com.vidalwannabe.cicada.core.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class QueueInsertTest {
    @Test
    fun emptyItemsAlwaysReturnNone() {
        assertSame(QueueInsert.None, QueueInsert.plan(0, -1, emptyList<String>(), next = true))
        assertSame(QueueInsert.None, QueueInsert.plan(3, 1, emptyList<String>(), next = false))
    }

    @Test
    fun emptyQueueReplacesAndPreservesOrder() {
        val batch = listOf("a", "b", "c")
        assertEquals(QueueInsert.Replace(batch), QueueInsert.plan(0, -1, batch, next = true))
        assertEquals(QueueInsert.Replace(batch), QueueInsert.plan(0, 0, batch, next = false))
    }

    @Test
    fun enqueueNextInsertsRightAfterCurrentAndPreservesBatchOrder() {
        val batch = listOf("x", "y", "z")
        assertEquals(QueueInsert.InsertAt(2, batch), QueueInsert.plan(5, 1, batch, next = true))
        assertEquals(QueueInsert.InsertAt(5, batch), QueueInsert.plan(5, 4, batch, next = true))
        assertEquals(QueueInsert.InsertAt(0, batch), QueueInsert.plan(5, -1, batch, next = true))
    }

    @Test
    fun enqueueLastAppendsAndPreservesBatchOrder() {
        val batch = listOf("first", "second", "third")
        assertEquals(QueueInsert.Append(batch), QueueInsert.plan(4, 0, batch, next = false))
        assertEquals(QueueInsert.Append(batch), QueueInsert.plan(4, 3, batch, next = false))
    }
}
