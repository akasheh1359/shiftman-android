package com.example.core.notification

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.core.shift.ShiftCategory

/**
 * Handles creation and presentation of rich Persian notifications for "شیفت من".
 */
object ShiftNotificationManager {

    const val NOTIFICATION_ID_SHIFT_REMINDER = 1001
    const val NOTIFICATION_ID_TEST = 1002
    const val NOTIFICATION_ID_TASK_BASE = 2000

    /**
     * Posts a notification for an upcoming shift.
     */
    fun sendShiftReminderNotification(
        context: Context,
        title: String,
        message: String,
        shiftCategoryName: String = ShiftCategory.DAY.name
    ) {
        NotificationChannelManager.createNotificationChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_SHIFT_REMINDER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val category = try {
            ShiftCategory.fromName(shiftCategoryName)
        } catch (e: Exception) {
            ShiftCategory.DAY
        }

        val colorInt = when (category) {
            ShiftCategory.DAY -> 0xFF5F8A73.toInt()
            ShiftCategory.EVENING -> 0xFFB08A52.toInt()
            ShiftCategory.NIGHT -> 0xFF596875.toInt()
            ShiftCategory.REST -> 0xFF8A928D.toInt()
        }

        val notification = NotificationCompat.Builder(context, NotificationChannelManager.CHANNEL_ID_SHIFT_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setColor(colorInt)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        val notificationManager = ContextCompat.getSystemService(context, NotificationManager::class.java)
        notificationManager?.notify(NOTIFICATION_ID_SHIFT_REMINDER, notification)
    }

    /**
     * Posts a notification for a task / to-do reminder.
     */
    fun sendTaskReminderNotification(
        context: Context,
        taskId: Long,
        taskTitle: String,
        taskDescription: String,
        priority: String = "NORMAL"
    ) {
        NotificationChannelManager.createNotificationChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_to", "tasks")
        }

        val notificationId = (NOTIFICATION_ID_TASK_BASE + (taskId % 10000)).toInt()

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val priorityPrefix = when (priority.uppercase()) {
            "URGENT" -> "فوری • "
            "HIGH" -> "مهم • "
            else -> ""
        }
        val body = if (taskDescription.isNotBlank()) taskDescription else "زمان انجام این یادآوری فرا رسیده است."

        val notification = NotificationCompat.Builder(context, NotificationChannelManager.CHANNEL_ID_TASKS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("${priorityPrefix}یادآوری کار: $taskTitle")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setColor(0xFF245447.toInt())
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        val notificationManager = ContextCompat.getSystemService(context, NotificationManager::class.java)
        notificationManager?.notify(notificationId, notification)
    }

    /**
     * Sends an immediate test notification to verify notification delivery.
     */
    fun sendTestNotification(context: Context) {
        NotificationChannelManager.createNotificationChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_TEST,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val notification = NotificationCompat.Builder(context, NotificationChannelManager.CHANNEL_ID_SHIFT_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("شیفت‌نگار")
            .setContentText("اعلان‌ها با موفقیت فعال هستند.")
            .setStyle(NotificationCompat.BigTextStyle().bigText("سیستم یادآوری شیفت‌ها و رویدادهای کاری با موفقیت پیکربندی شد و فعال است."))
            .setColor(0xFF245447.toInt())
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()

        val notificationManager = ContextCompat.getSystemService(context, NotificationManager::class.java)
        notificationManager?.notify(NOTIFICATION_ID_TEST, notification)
    }
}
