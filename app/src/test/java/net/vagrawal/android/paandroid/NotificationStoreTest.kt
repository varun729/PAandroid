package net.vagrawal.android.paandroid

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
}
