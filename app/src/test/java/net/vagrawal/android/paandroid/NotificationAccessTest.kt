package net.vagrawal.android.paandroid

import net.vagrawal.android.paandroid.notifications.NotificationAccess
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationAccessTest {

    @Test
    fun containsFlattenedComponent_handlesNullAndEmpty() {
        assertFalse(NotificationAccess.containsFlattenedComponent(null, "a/b"))
        assertFalse(NotificationAccess.containsFlattenedComponent("", "a/b"))
    }

    @Test
    fun containsFlattenedComponent_matchesExactComponentInList() {
        val ours = "net.vagrawal.android.paandroid/.notifications.PANotificationListenerService"
        val other = "com.example/.OtherService"
        val list = listOf(other, ours).joinToString(":")
        assertTrue(NotificationAccess.containsFlattenedComponent(list, ours))
    }

    @Test
    fun containsFlattenedComponent_noFalsePositiveOnSubstring() {
        val ours = "net.vagrawal.android.paandroid/.notifications.PANotificationListenerService"
        val similar = "net.vagrawal.android.paandroid/.notifications.PANotificationListenerServiceV2"
        val list = similar
        assertFalse(NotificationAccess.containsFlattenedComponent(list, ours))
    }
}
