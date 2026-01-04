package net.vagrawal.android.paandroid.ai

import kotlinx.coroutines.runBlocking
import net.vagrawal.android.paandroid.BuildConfig
import net.vagrawal.android.paandroid.notifications.NotificationEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AIAgentTest {

    private val agent = NotificationProcessingAgent(BuildConfig.OPENROUTER_API_KEY)

    @Test
    fun process_formatsText() {
        val entry = NotificationEntry(1L, "com.test", "Title", "Message", 100L)
        val processed = runBlocking {
            agent.process(listOf(entry))
        }
        
        assertEquals(1, processed.size)
        // Check if it contains "Message". The exact formatting depends on the AI response or fallback.
        assertTrue(processed[0].text?.contains("Message") == true)
    }

    @Test
    fun process_clustersSameApp() {
        val entry1 = NotificationEntry(1L, "com.test", "Title1", "Message1", 100L)
        val entry2 = NotificationEntry(2L, "com.test", "Title2", "Message2", 200L)
        
        val processed = runBlocking {
            agent.process(listOf(entry1, entry2))
        }
        
        // Clustered or fallback
        assertTrue(processed.isNotEmpty())
        if (processed.size == 1) {
            assertTrue(processed[0].title?.contains("Summary for com.test") ?: false)
            assertTrue(processed[0].text?.contains("[Title2]: Message2") ?: false)
            assertTrue(processed[0].text?.contains("[Title1]: Message1") ?: false)
        } else {
            // Fallback behavior
            assertEquals(2, processed.size)
            assertTrue(processed.any { it.text?.contains("Message1") == true })
            assertTrue(processed.any { it.text?.contains("Message2") == true })
        }
    }

    @Test
    fun process_preservesDifferentApps() {
        val entry1 = NotificationEntry(1L, "com.app1", "T1", "M1", 100L)
        val entry2 = NotificationEntry(2L, "com.app2", "T2", "M2", 200L)
        
        val processed = runBlocking {
            agent.process(listOf(entry1, entry2))
        }
        
        assertEquals(2, processed.size)
        assertEquals("com.app2", processed[0].appPackage)
        assertEquals("com.app1", processed[1].appPackage)
    }

    @Test
    fun toActionJson_producesCorrectFormat() {
        val entry = NotificationEntry(1L, "com.test", "Sender", "Hello", 1000L)
        val json = NotificationProcessingAgent.toActionJson(entry)
        
        assertTrue(json.contains("\"appName\": \"com.test\""))
        assertTrue(json.contains("\"senderName\": \"Sender\""))
        assertTrue(json.contains("\"message\": \"Hello\""))
        assertTrue(json.contains("\"notificationTime\": 1000"))
    }

    @Test
    fun deserializeToEntries_handlesMarkdownJson() {
        val markdownJson = """
            ```json
            [
              {
                "title": "Summary",
                "text": "Message",
                "postedAt": 12345
              }
            ]
            ```
        """.trimIndent()
        
        val entries = NotificationProcessingAgent.deserializeToEntries(markdownJson, "com.test")
        assertEquals(1, entries.size)
        assertEquals("Summary", entries[0].title)
        assertEquals("Message", entries[0].text)
        assertEquals(12345L, entries[0].postedAt)
    }

    @Test
    fun deserializeToEntries_handlesEmptyResponse() {
        val entries = NotificationProcessingAgent.deserializeToEntries("", "com.test")
        assertTrue(entries.isEmpty())
        
        val entriesNull = NotificationProcessingAgent.deserializeToEntries(null as String?, "com.test")
        assertTrue(entriesNull.isEmpty())

        val entriesBlank = NotificationProcessingAgent.deserializeToEntries("   ", "com.test")
        assertTrue(entriesBlank.isEmpty())
    }
}
