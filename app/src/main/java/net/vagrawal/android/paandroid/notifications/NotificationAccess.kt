package net.vagrawal.android.paandroid.notifications

import android.content.ComponentName
import android.content.Context
import android.provider.Settings

/**
 * Utilities to detect whether our Notification Listener has been granted access.
 */
object NotificationAccess {
    /** Returns true if this app's NotificationListenerService is enabled in system settings. */
    fun isNotificationAccessEnabled(context: Context): Boolean {
        val cn = ComponentName(context, PANotificationListenerService::class.java)
        val target = cn.flattenToString()
        val enabled = try {
            Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            )
        } catch (_: Throwable) {
            null
        }
        return containsFlattenedComponent(enabled, target)
    }

    /** Visible for tests: checks if [enabledList] contains [flattenedComponent]. */
    internal fun containsFlattenedComponent(enabledList: String?, flattenedComponent: String): Boolean {
        if (enabledList.isNullOrEmpty()) return false
        // The list is a colon-separated set of flattened ComponentName strings.
        return enabledList.split(':').any { it.equals(flattenedComponent, ignoreCase = false) }
    }
}
