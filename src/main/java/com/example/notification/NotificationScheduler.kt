package com.example.notification

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import com.example.core.notification.NotificationPreferences
import com.example.worker.WidgetUpdateWorker
import java.util.concurrent.TimeUnit

object NotificationScheduler {
    const val WORK_NAME_WIDGET_UPDATER = "shift_man_widget_and_notification_updater"

    fun syncAll(context: Context) {
        val prefs = NotificationPreferences.getInstance(context)
        if (prefs.isPersistentNotificationEnabled.value) {
            PersistentNotificationService.startOrUpdate(context)
        } else {
            PersistentNotificationService.stop(context)
        }

        if (prefs.autoUpdateNotification.value) {
            scheduleWidgetWorker(context)
        } else {
            cancelWidgetWorker(context)
        }
    }

    fun scheduleWidgetWorker(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()
        val request = PeriodicWorkRequest.Builder(
            WidgetUpdateWorker::class.java,
            15L,
            TimeUnit.MINUTES
        ).setConstraints(constraints).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME_WIDGET_UPDATER,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun cancelWidgetWorker(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME_WIDGET_UPDATER)
    }
}
