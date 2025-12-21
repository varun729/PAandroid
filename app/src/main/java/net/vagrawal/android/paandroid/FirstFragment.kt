package net.vagrawal.android.paandroid

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.provider.AlarmClock
import android.provider.Settings
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import net.vagrawal.android.paandroid.databinding.FragmentFirstBinding
import net.vagrawal.android.paandroid.notifications.NotificationEntry
import net.vagrawal.android.paandroid.notifications.NotificationStore
import net.vagrawal.android.paandroid.notifications.NotificationAccess

/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class FirstFragment : Fragment() {

    private var _binding: FragmentFirstBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!
    private val feedAdapter = FeedAdapter()
    private val storeListener: (List<NotificationEntry>) -> Unit = { list ->
        val groupedItems = list.groupBy { it.appPackage }
            .flatMap { (appPackage, entries) ->
                listOf(FeedItem.Header(appPackage)) + entries.map { FeedItem.Notification(it) }
            }
        // Ensure UI update happens on the main thread even if notifications arrive off-main
        binding.recyclerviewFeed.post {
            feedAdapter.submitList(groupedItems)
            updateUiForAccess()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentFirstBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.recyclerviewFeed.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = feedAdapter
        }
        NotificationStore.addListener(storeListener)
        setupButtonBehavior()
        updateUiForAccess()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        NotificationStore.removeListener(storeListener)
        _binding = null
    }

    override fun onResume() {
        super.onResume()
        // When returning from Settings, re-evaluate access state
        updateUiForAccess()
    }

    private fun setupButtonBehavior() {
        binding.buttonFirst.setOnClickListener {
            if (NotificationAccess.isNotificationAccessEnabled(requireContext())) {
                // Open the system alarm creation UI with a sensible default
                val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                    putExtra(AlarmClock.EXTRA_MESSAGE, getString(R.string.alarm_from_pa))
                }
                startActivity(intent)
            } else {
                // Open Notification Listener settings to grant access
                try {
                    startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                } catch (t: Throwable) {
                    val toast = Toast.makeText(requireContext(), R.string.unable_to_open_notification_access, Toast.LENGTH_LONG)
                    toast.show()
                }
            }
        }
    }

    private fun updateUiForAccess() {
        val enabled = NotificationAccess.isNotificationAccessEnabled(requireContext())
        if (enabled) {
            binding.buttonFirst.text = getString(R.string.set_alarm)
            // If we have no notifications yet, show the hint; else the listener will populate
            if (NotificationStore.snapshot().isEmpty()) {
                binding.textviewFirst.visibility = View.VISIBLE
                binding.textviewFirst.text = getString(R.string.no_notifications_yet)
                binding.recyclerviewFeed.visibility = View.GONE
            } else {
                binding.textviewFirst.visibility = View.GONE
                binding.recyclerviewFeed.visibility = View.VISIBLE
            }
        } else {
            binding.buttonFirst.text = getString(R.string.enable_notification_access)
            binding.textviewFirst.visibility = View.VISIBLE
            binding.textviewFirst.text = getString(R.string.notification_access_explainer)
            binding.recyclerviewFeed.visibility = View.GONE
        }
    }
}