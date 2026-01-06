package net.vagrawal.android.paandroid.notifications

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class PANotificationListenerService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn?.notification ?: return
        val extras = notification.extras ?: return

        val title = extras.getCharSequence("android.title")?.toString()
        val text = extras.getCharSequence("android.text")?.toString()
        val packageName = sbn.packageName ?: ""
        val postTime = sbn.postTime

        NotificationStore.add(
            appPackage = packageName,
            title = title,
            text = text,
            postedAt = postTime
        )
    }
}
