package com.example.notification

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.core.calendar.Holidays
import com.example.core.calendar.JalaliDate
import com.example.core.notification.NotificationChannelManager
import com.example.core.notification.NotificationPreferences
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftSchedule
import com.example.data.repository.ShiftRepository
import kotlinx.coroutines.flow.firstOrNull

object NotificationHelper {

    fun buildQuickNotification(context: Context): Notification {
        NotificationChannelManager.createNotificationChannels(context)
        val prefs = NotificationPreferences.getInstance(context)

        val today = JalaliDate.today()
        val dayName = today.dayOfWeekName
        val dayNum = today.day.toString().toPersianDigits()
        val monthName = today.monthName

        val collapsedTitle = if (prefs.showDateInNotification.value) {
            "📅 $dayName $dayNum $monthName"
        } else {
            "شیفت من"
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, NotificationChannelManager.CHANNEL_ID_PERSISTENT)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(collapsedTitle)
            .setContentText("برنامه شیفت کاری")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setAutoCancel(false)
            .setContentIntent(pendingIntent)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    suspend fun buildPersistentNotification(context: Context): Notification {
        NotificationChannelManager.createNotificationChannels(context)
        val prefs = NotificationPreferences.getInstance(context)
        val repository = ShiftRepository.getInstance(context)

        val activePattern = repository.activePattern.firstOrNull()
        val (effectiveMainType, effectiveGroup) = ShiftCalculationEngine.detectMainShiftType(activePattern)

        val today = JalaliDate.today()
        val todayStatus = ShiftSchedule.getDayStatus(today, effectiveMainType, effectiveGroup)
        val nextDay = today.addDays(1)
        val nextStatus = ShiftSchedule.getDayStatus(nextDay, effectiveMainType, effectiveGroup)

        val holiday = if (prefs.showHolidaysInNotification.value) Holidays.getHoliday(today) else null

        // Format dates
        val dayName = today.dayOfWeekName
        val dayNum = today.day.toString().toPersianDigits()
        val monthName = today.monthName
        val yearNum = today.year.toString().toPersianDigits()

        val collapsedTitle = if (prefs.showDateInNotification.value) {
            "📅 $dayName $dayNum $monthName"
        } else {
            "شیفت من"
        }

        val collapsedText = if (prefs.showTodayShiftInNotification.value) {
            "${todayStatus.shiftType.icon} ${todayStatus.shiftType.title}"
        } else {
            "برنامه شیفت کاری"
        }

        // Expanded view details matching prompt specification
        val expandedTextBuilder = StringBuilder()
        if (prefs.showDateInNotification.value) {
            expandedTextBuilder.append("📅 $dayName $dayNum $monthName $yearNum\n")
        }
        if (holiday != null) {
            expandedTextBuilder.append("🎉 مناسبت: ${holiday.title}\n")
        }
        if (prefs.showTodayShiftInNotification.value) {
            expandedTextBuilder.append("${todayStatus.shiftType.icon} شیفت امروز: ${todayStatus.shiftType.title}\n")
        }
        if (prefs.showShiftTimeInNotification.value && todayStatus.shiftType.isWork) {
            expandedTextBuilder.append("⏰ ${todayStatus.shiftType.startTime} تا ${todayStatus.shiftType.endTime}\n")
        }
        if (prefs.showNextShiftInNotification.value) {
            expandedTextBuilder.append("➡ شیفت بعدی: ${nextStatus.shiftType.title}")
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bigStyle = NotificationCompat.BigTextStyle()
            .setBigContentTitle("شیفت من — $dayName $dayNum $monthName")
            .bigText(expandedTextBuilder.toString().trim())

        return NotificationCompat.Builder(context, NotificationChannelManager.CHANNEL_ID_PERSISTENT)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(collapsedTitle)
            .setContentText(collapsedText)
            .setStyle(bigStyle)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setAutoCancel(false)
            .setContentIntent(pendingIntent)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun String.toPersianDigits(): String {
        val persian = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
        return this.map { ch ->
            if (ch in '0'..'9') persian[ch - '0'] else ch
        }.joinToString("")
    }
}
