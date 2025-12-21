package net.vagrawal.android.paandroid.ai

import net.vagrawal.android.paandroid.notifications.NotificationEntry
/**
 * AI Agent for processing notifications.
 */
object AIAgent {

    /**
     * Processes notifications:
     * 1. Formats notification text.
     * 2. Clusters notifications from the same app into fewer entries.
     */
    fun process(notifications: List<NotificationEntry>): List<NotificationEntry> {
        // Clustering logic: Group by app package
        val grouped = notifications.groupBy { it.appPackage }
        
        val result = mutableListOf<NotificationEntry>()
        
        for ((appPackage, entries) in grouped) {
            if (entries.size > 1) {
                // Combine entries for the same app
                // For now, let's just create a summary entry
                val combinedText = entries.joinToString("\n") { 
                    formatText(it.title, it.text)
                }
                
                // Use the latest notification's ID and timestamp for the summary
                val latest = entries.first() 
                result.add(latest.copy(
                    title = "Summary for $appPackage (${entries.size} notifications)",
                    text = combinedText
                ))
            } else {
                // Single notification, just format it
                val entry = entries.first()
                result.add(entry.copy(
                    text = formatText(entry.title, entry.text)
                ))
            }
        }
        
        // Return sorted by postedAt descending (newest first)
        return result.sortedByDescending { it.postedAt }
    }

    private fun formatText(title: String?, text: String?): String {
        return if (title != null) {
            "[$title]: ${text ?: ""}"
        } else {
            text ?: ""
        }
    }
    
    fun toActionJson(entry: NotificationEntry): String {
        // App Name, Sender Name, Message, Notification Time
        return """
        {
            "appName": "${entry.appPackage}",
            "senderName": "${entry.title ?: "Unknown"}",
            "message": "${entry.text ?: ""}",
            "notificationTime": ${entry.postedAt}
        }
        """.trimIndent()
    }
}
