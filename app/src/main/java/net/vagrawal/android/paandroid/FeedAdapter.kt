package net.vagrawal.android.paandroid

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import net.vagrawal.android.paandroid.ai.AIAgentService
import net.vagrawal.android.paandroid.ai.NotificationProcessingAgent
import net.vagrawal.android.paandroid.databinding.ItemHeaderBinding
import net.vagrawal.android.paandroid.databinding.ItemNotificationBinding
import net.vagrawal.android.paandroid.notifications.NotificationEntry

sealed class FeedItem {
    data class Header(val appPackage: String, val isCollapsed: Boolean) : FeedItem()
    data class Notification(val entry: NotificationEntry) : FeedItem()
}

class FeedAdapter(private val aiAgentServiceProvider: () -> AIAgentService?) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var rawNotifications: List<NotificationEntry> = emptyList()
    private var displayItems: List<FeedItem> = emptyList()
    private val collapsedPackages = mutableSetOf<String>()

    suspend fun submitNotifications(notifications: List<NotificationEntry>) {
        val service = aiAgentServiceProvider()
        rawNotifications = if (service != null) {
            service.processNotifications(notifications)
        } else {
            // Fallback if service is not yet bound
            notifications
        }
        updateDisplayItems()
    }

    private fun updateDisplayItems() {
        displayItems = rawNotifications.groupBy { it.appPackage }
            .flatMap { (appPackage, entries) ->
                val isCollapsed = collapsedPackages.contains(appPackage)
                val header = FeedItem.Header(appPackage, isCollapsed)
                if (isCollapsed) {
                    listOf(header)
                } else {
                    listOf(header) + entries.map { FeedItem.Notification(it) }
                }
            }
        notifyDataSetChanged()
    }

    private fun toggleCollapsed(appPackage: String) {
        if (collapsedPackages.contains(appPackage)) {
            collapsedPackages.remove(appPackage)
        } else {
            collapsedPackages.add(appPackage)
        }
        updateDisplayItems()
    }

    override fun getItemViewType(position: Int): Int {
        return when (displayItems[position]) {
            is FeedItem.Header -> VIEW_TYPE_HEADER
            is FeedItem.Notification -> VIEW_TYPE_NOTIFICATION
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_HEADER -> {
                val binding = ItemHeaderBinding.inflate(inflater, parent, false)
                HeaderViewHolder(binding) { appPackage -> toggleCollapsed(appPackage) }
            }
            VIEW_TYPE_NOTIFICATION -> {
                val binding = ItemNotificationBinding.inflate(inflater, parent, false)
                NotificationViewHolder(binding, aiAgentServiceProvider)
            }
            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = displayItems[position]) {
            is FeedItem.Header -> (holder as HeaderViewHolder).bind(item)
            is FeedItem.Notification -> (holder as NotificationViewHolder).bind(item)
        }
    }

    override fun getItemCount(): Int = displayItems.size

    class HeaderViewHolder(
        private val binding: ItemHeaderBinding,
        private val onHeaderClick: (String) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(header: FeedItem.Header) {
            val suffix = if (header.isCollapsed) " [+]" else " [-]"
            binding.headerText.text = "${header.appPackage}$suffix"
            binding.root.setOnClickListener {
                onHeaderClick(header.appPackage)
            }
        }
    }

    class NotificationViewHolder(
        private val binding: ItemNotificationBinding,
        private val aiAgentServiceProvider: () -> AIAgentService?
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(notification: FeedItem.Notification) {
            binding.notificationTitle.text = notification.entry.title ?: "No Title"
            binding.notificationText.text = notification.entry.text ?: ""
            binding.root.setOnClickListener {
                val service = aiAgentServiceProvider()
                val json = if (service != null) {
                    service.getActionJson(notification.entry)
                } else {
                    NotificationProcessingAgent.toActionJson(notification.entry)
                }
                Toast.makeText(it.context, "Action JSON: $json", Toast.LENGTH_LONG).show()
            }
        }
    }

    companion object {
        private const val VIEW_TYPE_HEADER = 0
        private const val VIEW_TYPE_NOTIFICATION = 1
    }
}
