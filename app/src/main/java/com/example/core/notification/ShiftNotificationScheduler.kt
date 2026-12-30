package com.example.core.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.core.calendar.JalaliDate
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftPattern
import com.example.data.local.entities.TaskEntity
import com.example.data.repository.ShiftRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * Central scheduling engine for shift and task reminders using Android AlarmManager.
 * Strictly respects the single source of truth for shift calculations (ShiftCalculationEngine / ShiftSchedule).
 */
object ShiftNotificationScheduler {

    const val REQUEST_CODE_SHIFT_REMINDER = 90001
    const val REQUEST_CODE_TEST = 90002
    const val REQUEST_CODE_TASK_BASE = 91000

    /**
     * Reschedules both shift reminder and all upcoming active task reminders.
     */
    suspend fun rescheduleAll(context: Context) = withContext(Dispatchers.IO) {
        scheduleNextShiftReminder(context)
        rescheduleAllTasks(context)
    }

    /**
     * Finds and schedules the next upcoming work shift reminder based on current settings and calendar.
     */
    suspend fun scheduleNextShiftReminder(context: Context) = withContext(Dispatchers.IO) {
        val prefs = NotificationPreferences.getInstance(context)
        if (!prefs.isShiftReminderEnabled.value) {
            cancelShiftReminder(context)
            return@withContext
        }

        val repository = ShiftRepository.getInstance(context)
        val patterns = repository.getAllPatternsSync()
        val activePatternEntity = patterns.firstOrNull { it.isActive } ?: patterns.firstOrNull()
        val activePattern: ShiftPattern? = activePatternEntity?.toDomain()

        if (activePattern == null) {
            cancelShiftReminder(context)
            return@withContext
        }

        val leadMinutes = prefs.shiftLeadTime.value.minutes
        val nowMillis = System.currentTimeMillis()
        val today = JalaliDate.today()

        // Scan ahead up to 14 days to find the earliest upcoming shift whose reminder trigger is in future
        for (dayOffset in 0L..14L) {
            val targetDate = today.addDays(dayOffset)
            val shift = ShiftCalculationEngine.calculateShiftForDate(activePattern, targetDate)

            // We only alert for actual work shifts (Day, Evening, Night) or shifts with start times
            if (shift.isWork || shift.startTime.isNotBlank()) {
                val startTimeStr = if (shift.startTime.isNotBlank()) shift.startTime else when (shift.category) {
                    ShiftCategory.DAY -> "07:00"
                    ShiftCategory.EVENING -> "15:00"
                    ShiftCategory.NIGHT -> "23:00"
                    ShiftCategory.REST -> ""
                }

                if (startTimeStr.isBlank()) continue

                val timeParts = startTimeStr.split(":")
                val hour = timeParts.getOrNull(0)?.toIntOrNull() ?: 7
                val minute = timeParts.getOrNull(1)?.toIntOrNull() ?: 0

                val gregorianDate = JalaliDate.toGregorian(targetDate)
                val shiftStartDateTime = LocalDateTime.of(gregorianDate, LocalTime.of(hour, minute))
                val shiftStartMillis = shiftStartDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

                val triggerMillis = shiftStartMillis - (leadMinutes * 60 * 1000L)

                // Must be at least 5 seconds in the future
                if (triggerMillis > nowMillis + 5000L) {
                    // Compose Persian dynamic message
                    val formattedTime = "%02d:%02d".format(hour, minute)
                    val message = when (dayOffset) {
                        0L -> "امروز ساعت $formattedTime وارد شیفت «${shift.title}» می‌شوید."
                        1L -> "شیفت «${shift.title}» شما فردا ساعت $formattedTime شروع می‌شود."
                        else -> "شیفت «${shift.title}» شما در تاریخ ${targetDate.formatPersian(false)} ساعت $formattedTime شروع می‌شود."
                    }

                    scheduleAlarm(
                        context = context,
                        requestCode = REQUEST_CODE_SHIFT_REMINDER,
                        triggerAtMillis = triggerMillis,
                        action = ShiftAlarmReceiver.ACTION_SHIFT_REMINDER,
                        extras = mapOf(
                            ShiftAlarmReceiver.EXTRA_TITLE to "⏰ شیفت بعدی شما",
                            ShiftAlarmReceiver.EXTRA_MESSAGE to message,
                            ShiftAlarmReceiver.EXTRA_SHIFT_CATEGORY to shift.category.name
                        )
                    )
                    return@withContext
                }
            }
        }
    }

    /**
     * Cancels the active shift reminder alarm.
     */
    fun cancelShiftReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ShiftAlarmReceiver::class.java).apply {
            action = ShiftAlarmReceiver.ACTION_SHIFT_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_SHIFT_REMINDER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )
        alarmManager.cancel(pendingIntent)
    }

    /**
     * Normalizes Persian and Arabic digits to ASCII digits.
     */
    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append(('0' + (ch - '۰')))
                in '٠'..'٩' -> sb.append(('0' + (ch - '٠')))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Computes the next Jalali due date (format YYYY/MM/DD) for recurring tasks.
     */
    fun computeNextOccurrence(dueDate: String, repeatRule: String): String? {
        val rule = repeatRule.uppercase()
        if (rule == "NONE" || rule.isBlank()) return null
        return try {
            val parts = normalizeDigits(dueDate).trim().split("/", "-")
            if (parts.size < 3) return null
            val current = JalaliDate(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
            val next = when (rule) {
                "DAILY" -> current.addDays(1)
                "WEEKLY" -> current.addDays(7)
                "MONTHLY" -> {
                    val nextYear = if (current.month == 12) current.year + 1 else current.year
                    val nextMonth = if (current.month == 12) 1 else current.month + 1
                    val maxDay = JalaliDate.daysInMonth(nextYear, nextMonth)
                    JalaliDate(nextYear, nextMonth, current.day.coerceAtMost(maxDay))
                }
                else -> return null
            }
            "%04d/%02d/%02d".format(next.year, next.month, next.day)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Schedules an alarm for a specific task.
     */
    fun scheduleTaskReminder(context: Context, task: TaskEntity) {
        val prefs = NotificationPreferences.getInstance(context)
        if (!prefs.isTaskReminderEnabled.value || !task.hasReminder || task.isCompleted) {
            cancelTaskReminder(context, task.id)
            return
        }

        try {
            val dateParts = normalizeDigits(task.dueDate).trim().split("/", "-")
            if (dateParts.size < 3) return
            val jalaliDate = JalaliDate(dateParts[0].toInt(), dateParts[1].toInt(), dateParts[2].toInt())
            val gregorianDate = JalaliDate.toGregorian(jalaliDate)

            val timeParts = normalizeDigits(task.dueTime).trim().split(":")
            val hour = (timeParts.getOrNull(0)?.toIntOrNull() ?: 12).coerceIn(0, 23)
            val minute = (timeParts.getOrNull(1)?.toIntOrNull() ?: 0).coerceIn(0, 59)

            val taskDateTime = LocalDateTime.of(gregorianDate, LocalTime.of(hour, minute))
            val taskMillis = taskDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val now = System.currentTimeMillis()
            val preferredTrigger = taskMillis - (15 * 60 * 1000L) // 15 mins before
            val triggerMillis = when {
                preferredTrigger > now + 5000L -> preferredTrigger
                taskMillis > now + 5000L -> taskMillis
                else -> return
            }

            val requestCode = (REQUEST_CODE_TASK_BASE + (task.id % 10000)).toInt()
            scheduleAlarm(
                context = context,
                requestCode = requestCode,
                triggerAtMillis = triggerMillis,
                action = ShiftAlarmReceiver.ACTION_TASK_REMINDER,
                extras = mapOf(
                    ShiftAlarmReceiver.EXTRA_TASK_ID to task.id.toString(),
                    ShiftAlarmReceiver.EXTRA_TASK_TITLE to task.title,
                    ShiftAlarmReceiver.EXTRA_TASK_DESCRIPTION to task.description,
                    ShiftAlarmReceiver.EXTRA_TASK_PRIORITY to task.priority,
                    ShiftAlarmReceiver.EXTRA_TASK_REPEAT_RULE to task.repeatRule
                )
            )
        } catch (_: Exception) {
            // Ignore invalid date/time format gracefully
        }
    }

    /**
     * Cancels the alarm for a task.
     */
    fun cancelTaskReminder(context: Context, taskId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val requestCode = (REQUEST_CODE_TASK_BASE + (taskId % 10000)).toInt()
        val intent = Intent(context, ShiftAlarmReceiver::class.java).apply {
            action = ShiftAlarmReceiver.ACTION_TASK_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )
        alarmManager.cancel(pendingIntent)
    }

    /**
     * Reschedules all active uncompleted tasks.
     */
    private suspend fun rescheduleAllTasks(context: Context) {
        val repository = ShiftRepository.getInstance(context)
        val tasks = repository.getAllTasksSync()
        for (task in tasks) {
            if (task.hasReminder && !task.isCompleted) {
                scheduleTaskReminder(context, task)
            } else {
                cancelTaskReminder(context, task.id)
            }
        }
    }

    /**
     * Triggers a test notification immediately.
     */
    fun triggerTestNotification(context: Context) {
        ShiftNotificationManager.sendTestNotification(context)
    }

    private fun scheduleAlarm(
        context: Context,
        requestCode: Int,
        triggerAtMillis: Long,
        action: String,
        extras: Map<String, String> = emptyMap()
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ShiftAlarmReceiver::class.java).apply {
            this.action = action
            for ((k, v) in extras) {
                if (k == ShiftAlarmReceiver.EXTRA_TASK_ID) {
                    putExtra(k, v.toLongOrNull() ?: 0L)
                } else {
                    putExtra(k, v)
                }
            }
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (e: SecurityException) {
            // Fallback to inexact or standard
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }
}
