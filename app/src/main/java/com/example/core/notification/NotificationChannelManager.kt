package com.example.core.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

/**
 * Manages standard Notification Channels for "شیفت من" with Persian metadata and high priority.
 */
object NotificationChannelManager {

    const val CHANNEL_ID_SHIFT_REMINDERS = "shift_man_reminders_channel"
    const val CHANNEL_ID_TASKS = "shift_man_tasks_channel"
    const val CHANNEL_ID_PERSISTENT = "shift_man_persistent_channel"

    /**
     * Creates and registers notification channels with Android system (API 26+).
     */
    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return

            // Channel 1: Shift Reminders
            val shiftChannel = NotificationChannel(
                CHANNEL_ID_SHIFT_REMINDERS,
                "یادآوری‌های شیفت‌نگار",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "یادآوری شیفت‌ها و رویدادهای کاری"
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
            }

            // Channel 2: Task & Note Reminders
            val taskChannel = NotificationChannel(
                CHANNEL_ID_TASKS,
                "یادآوری کارها و وظایف",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "یادآوری وظایف کاری و شخصی ثبت‌شده"
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
            }

            // Channel 3: Persistent Status Notification (Date & Shift)
            val persistentChannel = NotificationChannel(
                CHANNEL_ID_PERSISTENT,
                "اعلان دائمی تاریخ و شیفت",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "نمایش دائمی تاریخ شمسی و وضعیت شیفت کاری فعال در نوار وضعیت"
                enableVibration(false)
                enableLights(false)
                setShowBadge(false)
            }

            notificationManager.createNotificationChannel(shiftChannel)
            notificationManager.createNotificationChannel(taskChannel)
            notificationManager.createNotificationChannel(persistentChannel)
        }
    }
}
