package net.vagrawal.android.paandroid.notifications

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class PANotificationListenerService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val n = sbn.notification
        val extras = n.extras
        val title = extras?.getCharSequence("android.title")?.toString()
        val text = extras?.getCharSequence("android.text")?.toString()
        NotificationStore.add(
            appPackage = sbn.packageName ?: "",
            title = title,
            text = text,
            postedAt = sbn.postTime
        )
    }
}
