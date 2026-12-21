package com.imaldi.dicoding_event_app.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.imaldi.dicoding_event_app.R
import com.imaldi.dicoding_event_app.data.Result as DataResult
import com.imaldi.dicoding_event_app.data.remote.response.EventItem
import com.imaldi.dicoding_event_app.di.Injection
import com.imaldi.dicoding_event_app.ui.detail.DetailActivity
import kotlinx.coroutines.flow.first

class DailyReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): androidx.work.ListenableWorker.Result {
        val preferences = Injection.provideSettingPreferences(applicationContext)
        val isReminderEnabled = preferences.getDailyReminderSetting().first()
        if (!isReminderEnabled) {
            return androidx.work.ListenableWorker.Result.success()
        }

        val repository = Injection.provideRepository(applicationContext)
        return when (val result = repository.getEvents(active = -1, limit = 1)) {
            is DataResult.Success -> {
                val nearestEvent = result.data.firstOrNull()
                if (nearestEvent != null) {
                    showNotification(nearestEvent)
                }
                androidx.work.ListenableWorker.Result.success()
            }
            is DataResult.Error -> androidx.work.ListenableWorker.Result.retry()
            is DataResult.Loading -> androidx.work.ListenableWorker.Result.success()
        }
    }

    private fun showNotification(event: EventItem) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                applicationContext.getString(R.string.daily_reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        val detailIntent = Intent(applicationContext, DetailActivity::class.java).apply {
            putExtra(DetailActivity.EXTRA_EVENT_ID, event.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            event.id,
            detailIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_upcoming)
            .setContentTitle(event.name)
            .setContentText(
                applicationContext.getString(R.string.reminder_event_message, event.beginTime)
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val WORK_NAME = "daily_event_reminder_work"
        private const val CHANNEL_ID = "daily_event_reminder_channel"
        private const val NOTIFICATION_ID = 1001
    }
}
