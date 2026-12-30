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
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftCategory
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
        val yearNum = today.year.toString().toPersianDigits()

        val collapsedTitle = if (prefs.showDateInNotification.value) {
            "\u200F$dayName $dayNum $monthName $yearNum"
        } else {
            "\u200Fشیفت‌نگار"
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
            .setSmallIcon(R.drawable.ic_notification)
            .setSubText("\u200Fشیفت‌نگار")
            .setContentTitle(collapsedTitle)
            .setContentText("\u200Fدر حال بروزرسانی اطلاعات شیفت...")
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

        // Persian formatted dates with Persian numerals
        val dayName = today.dayOfWeekName
        val dayNum = today.day.toString().toPersianDigits()
        val monthName = today.monthName
        val yearNum = today.year.toString().toPersianDigits()
        val fullDateText = "\u200F$dayName $dayNum $monthName $yearNum"

        // Prominent title: today's full Persian date
        val collapsedTitle = if (prefs.showDateInNotification.value) {
            fullDateText
        } else {
            "\u200Fشیفت‌نگار"
        }

        // Today's shift information
        val todayShift = todayStatus.shiftType
        val collapsedText = if (!prefs.showTodayShiftInNotification.value) {
            "\u200Fبرنامه شیفت کاری"
        } else if (!todayShift.isWork) {
            "\u200Fامروز: استراحت 🏖"
        } else {
            if (prefs.showShiftTimeInNotification.value && todayShift.startTime.isNotEmpty() && todayShift.endTime.isNotEmpty()) {
                val timeRange = "${todayShift.startTime.toPersianDigits()} تا ${todayShift.endTime.toPersianDigits()}"
                "\u200Fامروز: ${todayShift.title} ($timeRange)"
            } else {
                "\u200Fامروز: ${todayShift.title} ${todayShift.icon}"
            }
        }

        // Expanded view details
        val expandedLines = mutableListOf<String>()

        // 1. Today shift line
        if (prefs.showTodayShiftInNotification.value) {
            if (!todayShift.isWork) {
                expandedLines.add("\u200F• امروز: استراحت 🏖")
            } else {
                val timePart = if (prefs.showShiftTimeInNotification.value && todayShift.startTime.isNotEmpty() && todayShift.endTime.isNotEmpty()) {
                    " (${todayShift.startTime.toPersianDigits()} الی ${todayShift.endTime.toPersianDigits()})"
                } else ""
                expandedLines.add("\u200F• امروز: ${todayShift.title} ${todayShift.icon}$timePart")
            }
        }

        // 2. Tomorrow shift line
        if (prefs.showNextShiftInNotification.value) {
            val nextShift = nextStatus.shiftType
            if (!nextShift.isWork) {
                expandedLines.add("\u200F• فردا: استراحت 🏖")
            } else {
                val nextTimePart = if (prefs.showShiftTimeInNotification.value && nextShift.startTime.isNotEmpty() && nextShift.endTime.isNotEmpty()) {
                    " (${nextShift.startTime.toPersianDigits()} الی ${nextShift.endTime.toPersianDigits()})"
                } else ""
                expandedLines.add("\u200F• فردا: ${nextShift.title} ${nextShift.icon}$nextTimePart")
            }
        }

        // 3. Holiday / Occasion
        if (holiday != null) {
            expandedLines.add("\u200F• مناسبت: ${holiday.title} 🎉")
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

        // Clean, structured BigTextStyle
        val bigStyle = NotificationCompat.BigTextStyle()
            .setBigContentTitle(fullDateText)
            .setSummaryText("\u200Fشیفت‌نگار")
            .bigText(expandedLines.joinToString("\n"))

        // Color accent matching today's shift
        val shiftAccentColor = when (todayShift.category) {
            ShiftCategory.DAY -> 0xFF2563EB.toInt()
            ShiftCategory.EVENING -> 0xFFD97706.toInt()
            ShiftCategory.NIGHT -> 0xFF7C3AED.toInt()
            ShiftCategory.REST -> 0xFF059669.toInt()
        }

        return NotificationCompat.Builder(context, NotificationChannelManager.CHANNEL_ID_PERSISTENT)
            .setSmallIcon(R.drawable.ic_notification)
            .setSubText("\u200Fشیفت‌نگار")
            .setContentTitle(collapsedTitle)
            .setContentText(collapsedText)
            .setStyle(bigStyle)
            .setColor(shiftAccentColor)
            .setColorized(false)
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
