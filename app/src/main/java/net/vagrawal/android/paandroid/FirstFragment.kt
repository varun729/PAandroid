package net.vagrawal.android.paandroid

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.provider.AlarmClock
import android.provider.Settings
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.runBlocking
import net.vagrawal.android.paandroid.ai.AIAgentService
import net.vagrawal.android.paandroid.databinding.FragmentFirstBinding
import net.vagrawal.android.paandroid.notifications.NotificationEntry
import net.vagrawal.android.paandroid.notifications.NotificationStore
import net.vagrawal.android.paandroid.notifications.NotificationAccess

/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class FirstFragment : Fragment() {

    private var _binding: FragmentFirstBinding? = null
    private var aiAgentService: AIAgentService? = null
    private var isBound = false

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            val binder = service as AIAgentService.AIAgentBinder
            aiAgentService = binder.getService()
            isBound = true
        }

        override fun onServiceDisconnected(arg0: ComponentName) {
            aiAgentService = null
            isBound = false
        }
    }

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!
    private val feedAdapter = FeedAdapter { aiAgentService }
    private val storeListener: (List<NotificationEntry>) -> Unit = { list ->
        // Ensure UI update happens on the main thread even if notifications arrive off-main
        binding.recyclerviewFeed.post {
            runBlocking {
                feedAdapter.submitNotifications(list)
                updateUiForAccess()
            }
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

    override fun onStart() {
        super.onStart()
        Intent(requireContext(), AIAgentService::class.java).also { intent ->
            requireContext().bindService(intent, connection, Context.BIND_AUTO_CREATE)
        }
    }

    override fun onStop() {
        super.onStop()
        if (isBound) {
            requireContext().unbindService(connection)
            isBound = false
        }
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