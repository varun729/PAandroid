package net.vagrawal.android.paandroid

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import net.vagrawal.android.paandroid.databinding.ItemHeaderBinding
import net.vagrawal.android.paandroid.databinding.ItemNotificationBinding
import net.vagrawal.android.paandroid.notifications.NotificationEntry

sealed class FeedItem {
    data class Header(val appPackage: String) : FeedItem()
    data class Notification(val entry: NotificationEntry) : FeedItem()
}

class FeedAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items: List<FeedItem> = emptyList()

    fun submitList(newItems: List<FeedItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is FeedItem.Header -> VIEW_TYPE_HEADER
            is FeedItem.Notification -> VIEW_TYPE_NOTIFICATION
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_HEADER -> {
                val binding = ItemHeaderBinding.inflate(inflater, parent, false)
                HeaderViewHolder(binding)
            }
            VIEW_TYPE_NOTIFICATION -> {
                val binding = ItemNotificationBinding.inflate(inflater, parent, false)
                NotificationViewHolder(binding)
            }
            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is FeedItem.Header -> (holder as HeaderViewHolder).bind(item)
            is FeedItem.Notification -> (holder as NotificationViewHolder).bind(item)
        }
    }

    override fun getItemCount(): Int = items.size

    class HeaderViewHolder(private val binding: ItemHeaderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(header: FeedItem.Header) {
            binding.headerText.text = header.appPackage
        }
    }

    class NotificationViewHolder(private val binding: ItemNotificationBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(notification: FeedItem.Notification) {
            binding.notificationTitle.text = notification.entry.title ?: "No Title"
            binding.notificationText.text = notification.entry.text ?: ""
            binding.root.setOnClickListener {
                Toast.makeText(it.context, "Tapped notification from ${notification.entry.appPackage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        private const val VIEW_TYPE_HEADER = 0
        private const val VIEW_TYPE_NOTIFICATION = 1
    }
}
