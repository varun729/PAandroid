package net.vagrawal.android.paandroid.notifications

import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicLong

data class NotificationEntry(
    val id: Long,
    val appPackage: String,
    val title: String?,
    val text: String?,
    val postedAt: Long
)

/**
 * In-memory, thread-safe store for recent notifications. No persistence.
 */
object NotificationStore {
    private const val MAX_ENTRIES = 300
    private val nextId = AtomicLong(1L)
    private val entries = CopyOnWriteArrayList<NotificationEntry>()
    private val listeners = CopyOnWriteArrayList<(List<NotificationEntry>) -> Unit>()

    fun add(appPackage: String, title: String?, text: String?, postedAt: Long) {
        val entry = NotificationEntry(
            id = nextId.getAndIncrement(),
            appPackage = appPackage,
            title = title,
            text = text,
            postedAt = postedAt
        )
        entries.add(0, entry) // newest first
        // Enforce retention cap (keep newest MAX_ENTRIES)
        while (entries.size > MAX_ENTRIES) {
            // remove from the end (oldest)
            entries.removeAt(entries.size - 1)
        }
        notifyListeners()
    }

    fun clear() {
        entries.clear()
        notifyListeners()
    }

    fun snapshot(): List<NotificationEntry> = entries.toList()

    fun addListener(listener: (List<NotificationEntry>) -> Unit) {
        listeners.add(listener)
        // Immediately push current state
        listener(entries.toList())
    }

    fun removeListener(listener: (List<NotificationEntry>) -> Unit) {
        listeners.remove(listener)
    }

    private fun notifyListeners() {
        val snap = entries.toList()
        listeners.forEach { it.invoke(snap) }
    }
}
