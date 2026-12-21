package com.imaldi.dicoding_event_app.ui.setting

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.imaldi.dicoding_event_app.R
import com.imaldi.dicoding_event_app.databinding.FragmentSettingBinding
import com.imaldi.dicoding_event_app.ui.ViewModelFactory
import com.imaldi.dicoding_event_app.worker.DailyReminderWorker
import java.util.concurrent.TimeUnit

class SettingFragment : Fragment() {

    private var _binding: FragmentSettingBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SettingViewModel by viewModels {
        ViewModelFactory.getInstance(requireContext())
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                enableDailyReminder()
            } else {
                binding.switchDailyReminder.isChecked = false
                viewModel.saveDailyReminderSetting(false)
                Toast.makeText(
                    requireContext(),
                    R.string.notification_permission_denied,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.getThemeSetting().observe(viewLifecycleOwner) { isDarkModeActive ->
            if (binding.switchDarkMode.isChecked != isDarkModeActive) {
                binding.switchDarkMode.isChecked = isDarkModeActive
            }
        }

        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            viewModel.saveThemeSetting(isChecked)
        }

        viewModel.getDailyReminderSetting().observe(viewLifecycleOwner) { isReminderActive ->
            if (binding.switchDailyReminder.isChecked != isReminderActive) {
                binding.switchDailyReminder.isChecked = isReminderActive
            }
        }

        binding.switchDailyReminder.setOnCheckedChangeListener { buttonView, isChecked ->
            if (!buttonView.isPressed) return@setOnCheckedChangeListener
            if (isChecked) {
                handleEnableReminder()
            } else {
                disableDailyReminder()
            }
        }
    }

    private fun handleEnableReminder() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            enableDailyReminder()
        }
    }

    private fun enableDailyReminder() {
        viewModel.saveDailyReminderSetting(true)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(1, TimeUnit.DAYS)
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(requireContext()).enqueueUniquePeriodicWork(
            DailyReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private fun disableDailyReminder() {
        viewModel.saveDailyReminderSetting(false)
        WorkManager.getInstance(requireContext()).cancelUniqueWork(DailyReminderWorker.WORK_NAME)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
