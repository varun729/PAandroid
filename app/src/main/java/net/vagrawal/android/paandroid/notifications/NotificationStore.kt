package net.vagrawal.android.paandroid.notifications

import kotlinx.serialization.Serializable
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicLong

@Serializable
data class NotificationEntry(
    val id: Long,
    val appPackage: String,
    val title: String?,
    val text: String?,
    val postedAt: Long
) {
    companion object {
        val BY_POSTED_AT_DESCENDING = compareByDescending<NotificationEntry> { it.postedAt }
        val ARE_CONTENTS_THE_SAME = Comparator<NotificationEntry> { e1, e2 ->
            if (e1.appPackage == e2.appPackage &&
                e1.title == e2.title &&
                e1.text == e2.text
            ) 0 else -1
        }
    }
}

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
        if (entries.any { NotificationEntry.ARE_CONTENTS_THE_SAME.compare(it, entry) == 0 }) return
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
