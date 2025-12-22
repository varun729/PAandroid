package net.vagrawal.android.paandroid

import net.vagrawal.android.paandroid.notifications.NotificationEntry
import net.vagrawal.android.paandroid.notifications.NotificationStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NotificationStoreTest {

    @Before
    fun setUp() {
        NotificationStore.clear()
    }

    @Test
    fun comparator_sortsCorrectly() {
        val e1 = NotificationEntry(1L, "p1", "t1", "x1", 100L)
        val e2 = NotificationEntry(2L, "p2", "t2", "x2", 300L)
        val e3 = NotificationEntry(3L, "p3", "t3", "x3", 200L)

        val list = listOf(e1, e2, e3)
        val sorted = list.sortedWith(NotificationEntry.BY_POSTED_AT_DESCENDING)

        assertEquals(300L, sorted[0].postedAt)
        assertEquals(200L, sorted[1].postedAt)
        assertEquals(100L, sorted[2].postedAt)
    }

    @Test
    fun comparator_contentsEqual_returnsZero() {
        val e1 = NotificationEntry(1L, "p1", "t1", "x1", 100L)
        val e2 = NotificationEntry(2L, "p1", "t1", "x1", 100L)
        val e3 = NotificationEntry(3L, "p2", "t1", "x1", 100L)

        assertEquals(0, NotificationEntry.ARE_CONTENTS_THE_SAME.compare(e1, e2))
        assertTrue(NotificationEntry.ARE_CONTENTS_THE_SAME.compare(e1, e3) != 0)
    }

    @Test
    fun add_insertsNewestFirst() {
        NotificationStore.add("app.a", "t1", "x1", 1L)
        NotificationStore.add("app.b", "t2", "x2", 2L)

        val list = NotificationStore.snapshot()
        assertEquals(2, list.size)
        assertEquals("app.b", list[0].appPackage)
        assertTrue(list[0].id > list[1].id)
    }

    @Test
    fun clear_removesAll() {
        NotificationStore.add("app.a", null, null, 1L)
        NotificationStore.add("app.b", null, null, 2L)
        NotificationStore.clear()
        assertTrue(NotificationStore.snapshot().isEmpty())
    }

    @Test
    fun listener_receivesImmediateSnapshotAndUpdates() {
        var lastSize = -1
        val received = mutableListOf<List<net.vagrawal.android.paandroid.notifications.NotificationEntry>>()
        val listener: (List<net.vagrawal.android.paandroid.notifications.NotificationEntry>) -> Unit = {
            received.add(it)
            lastSize = it.size
        }

        NotificationStore.addListener(listener)
        // immediate callback with current state (empty)
        assertTrue(received.isNotEmpty())
        assertEquals(0, lastSize)

        NotificationStore.add("app.c", "t", "x", 3L)
        assertEquals(1, lastSize)

        NotificationStore.clear()
        assertEquals(0, lastSize)

        NotificationStore.removeListener(listener)
    }

    @Test
    fun eviction_cap_keepsNewestAndDropsOldest() {
        // Add more than the cap (300) to trigger eviction
        NotificationStore.clear()
        val total = 350
        for (i in 0 until total) {
            NotificationStore.add("app.$i", "t$i", "x$i", i.toLong())
        }
        val list = NotificationStore.snapshot()
        // Expect cap of 300
        assertEquals(300, list.size)
        // Newest first: last added has i=349
        assertEquals("app.349", list.first().appPackage)
        // Oldest retained should be i=50 (since 50 oldest dropped)
        assertEquals("app.50", list.last().appPackage)
    }
}
