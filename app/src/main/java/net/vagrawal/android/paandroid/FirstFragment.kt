package net.vagrawal.android.paandroid

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.provider.AlarmClock
import net.vagrawal.android.paandroid.databinding.FragmentFirstBinding
import net.vagrawal.android.paandroid.notifications.NotificationEntry
import net.vagrawal.android.paandroid.notifications.NotificationStore

/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class FirstFragment : Fragment() {

    private var _binding: FragmentFirstBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!
    private val storeListener: (List<NotificationEntry>) -> Unit = { list ->
        val text = buildString {
            list.forEach { e ->
                append("• ")
                append(e.appPackage)
                if (!e.title.isNullOrBlank()) {
                    append(": ")
                    append(e.title)
                }
                if (!e.text.isNullOrBlank()) {
                    append(" — ")
                    append(e.text)
                }
                append('\n')
            }
            if (isEmpty()) append(getString(R.string.no_notifications_yet))
        }
        // Ensure UI update happens on the main thread even if notifications arrive off-main
        binding.textviewFirst.post {
            binding.textviewFirst.text = text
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
        NotificationStore.addListener(storeListener)

        binding.buttonFirst.setOnClickListener {
            // Open the system alarm creation UI with a sensible default
            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_MESSAGE, getString(R.string.alarm_from_pa))
            }
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        NotificationStore.removeListener(storeListener)
        _binding = null
    }
}