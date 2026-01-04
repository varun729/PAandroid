package net.vagrawal.android.paandroid.ai

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import net.vagrawal.android.paandroid.BuildConfig
import net.vagrawal.android.paandroid.notifications.NotificationEntry

class AIAgentService : Service() {

    private val binder = AIAgentBinder()
    private lateinit var agent: NotificationProcessingAgent

    override fun onCreate() {
        super.onCreate()
        agent = NotificationProcessingAgent(BuildConfig.OPENROUTER_API_KEY)
    }

    inner class AIAgentBinder : Binder() {
        fun getService(): AIAgentService = this@AIAgentService
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    /**
     * Processes notifications using the AI agent.
     */
    suspend fun processNotifications(notifications: List<NotificationEntry>): List<NotificationEntry> {
        return agent.process(notifications)
    }

    /**
     * Helper to get action JSON for an entry.
     */
    fun getActionJson(entry: NotificationEntry): String {
        return NotificationProcessingAgent.toActionJson(entry)
    }
}
