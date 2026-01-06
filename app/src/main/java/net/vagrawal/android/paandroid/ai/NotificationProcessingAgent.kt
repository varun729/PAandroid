package net.vagrawal.android.paandroid.ai

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.functionalStrategy
import ai.koog.agents.core.dsl.extension.asAssistantMessage
import ai.koog.agents.core.dsl.extension.requestLLM
import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.prompt.executor.clients.openrouter.OpenRouterModels
import ai.koog.prompt.executor.llms.all.simpleOpenRouterExecutor
import net.vagrawal.android.paandroid.notifications.NotificationEntry
import org.json.JSONArray

/**
 * AI Agent for processing notifications.
 */
class NotificationProcessingAgent(private val apiKey: String) {

    private fun createAgent() = AIAgent<Pair<String, List<NotificationEntry>>, List<NotificationEntry>>(
        promptExecutor = simpleOpenRouterExecutor(apiKey),
        llmModel = OpenRouterModels.GPT4oMini,
        systemPrompt = "You are a helpful assistant that summarizes notifications by combining similar notifications together into a single notification. The notifications are stored as JSON objects with three keys - title, text, and postedAt (timestamp). When you receive a list of these JSON objects to summarize, you will find similar ones and combine then into a single JSON entry and summarize that entry. The combined entry should use the timestamp of the most recent time stamp. You should respond with a list of the summarized JSON objects. DO NOT wrap the JSON in markdown code blocks. Just return the raw JSON array.",
        strategy = functionalStrategy { input ->
            val appPackage = input.first
            val combinedAppNotifications = serializeMiniEntries(input.second)

            val response = requestLLM(combinedAppNotifications).asAssistantMessage().content

            deserializeToEntries(response, appPackage)
        },
    )

    private val cache = mutableMapOf<Int, List<NotificationEntry>>()

    /**
     * Processes notifications:
     * 1. Formats notification text.
     * 2. Clusters notifications from the same app into fewer entries.
     */
    suspend fun process(notifications: List<NotificationEntry>): List<NotificationEntry> {
        // Clustering logic: Group by app package
        val grouped = notifications.groupBy { it.appPackage }
        
        val result = mutableListOf<NotificationEntry>()
        
        for ((appPackage, entries) in grouped) {
            try {
                val cacheKey = (appPackage + entries.hashCode()).hashCode()
                val summarizedEntries = cache.getOrPut(cacheKey) {
                    createAgent().run(Pair(appPackage, entries))
                }

                for (entry in summarizedEntries) {
                    result.add(entry)
                }
            } catch (e: Exception) {
                // Fallback if AI fails or in tests where it might return invalid JSON
                for (entry in entries) {
                    result.add(
                        entry.copy(
                            text = "[AGENT FAILED] [${e.message}] [${entry.title}]: ${entry.text}"
                        )
                    )
                }
            }
        }
        
        // Return sorted by postedAt descending (newest first)
        return result.sortedByDescending { it.postedAt }
    }

    companion object {
        fun serializeMiniEntries(
            @LLMDescription("List of notification entries to serialize.")
            entries: List<NotificationEntry>
        ): String {
            return entries.joinToString(prefix = "[", postfix = "]", separator = ",") { entry ->
                val escapedTitle = entry.title?.replace("\"", "\\\"") ?: ""
                val escapedText = entry.text?.replace("\"", "\\\"") ?: ""
                """{"title":"$escapedTitle","text":"$escapedText","postedAt":${entry.postedAt}}"""
            }
        }

        fun deserializeToEntries(
            @LLMDescription("Serialized list of mini-notification entries.")
            json: String?,
            @LLMDescription("Name of the application package.")
            appPackage: String
        ): List<NotificationEntry> {
            val list = mutableListOf<NotificationEntry>()
            
            // Handle empty or blank response
            if (json.isNullOrBlank()) {
                return emptyList()
            }

            // Strip markdown code blocks if present
            val cleanJson = json.trim().let {
                if (it.startsWith("```")) {
                    it.removeSurrounding("```json", "```")
                        .removeSurrounding("```", "```")
                        .trim()
                } else {
                    it
                }
            }

            val jsonArray = JSONArray(cleanJson)

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    NotificationEntry(
                        id = -1L, // Placeholder ID
                        appPackage = appPackage,
                        title = obj.optString("title"),
                        text = obj.optString("text"),
                        postedAt = obj.optLong("postedAt")
                    )
                )
            }
            return list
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
}
