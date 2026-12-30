package com.example.core.notification

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lead time options for shift notification reminder.
 */
enum class ShiftReminderLeadTime(val minutes: Int, val title: String) {
    MINUTES_15(15, "۱۵ دقیقه قبل"),
    MINUTES_30(30, "۳۰ دقیقه قبل"),
    MINUTES_60(60, "۱ ساعت قبل"),
    MINUTES_120(120, "۲ ساعت قبل"),
    MINUTES_180(180, "۳ ساعت قبل");

    companion object {
        fun fromMinutes(minutes: Int): ShiftReminderLeadTime {
            return entries.find { it.minutes == minutes } ?: MINUTES_60
        }
    }
}

/**
 * Persistent preferences for Notification & Reminder system in "شیفت من".
 */
class NotificationPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("shift_man_notification_prefs", Context.MODE_PRIVATE)

    private val _isShiftReminderEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_SHIFT_REMINDER_ENABLED, true)
    )
    val isShiftReminderEnabled: StateFlow<Boolean> = _isShiftReminderEnabled.asStateFlow()

    private val _shiftLeadTime = MutableStateFlow(
        ShiftReminderLeadTime.fromMinutes(prefs.getInt(KEY_SHIFT_LEAD_TIME_MINUTES, 60))
    )
    val shiftLeadTime: StateFlow<ShiftReminderLeadTime> = _shiftLeadTime.asStateFlow()

    private val _isTaskReminderEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_TASK_REMINDER_ENABLED, true)
    )
    val isTaskReminderEnabled: StateFlow<Boolean> = _isTaskReminderEnabled.asStateFlow()

    private val _isNoteReminderEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_NOTE_REMINDER_ENABLED, true)
    )
    val isNoteReminderEnabled: StateFlow<Boolean> = _isNoteReminderEnabled.asStateFlow()

    // Persistent Notification & Widget Preferences
    private val _isPersistentNotificationEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_PERSISTENT_NOTIFICATION_ENABLED, false)
    )
    val isPersistentNotificationEnabled: StateFlow<Boolean> = _isPersistentNotificationEnabled.asStateFlow()

    private val _showDateInNotification = MutableStateFlow(
        prefs.getBoolean(KEY_SHOW_DATE_IN_NOTIFICATION, true)
    )
    val showDateInNotification: StateFlow<Boolean> = _showDateInNotification.asStateFlow()

    private val _showTodayShiftInNotification = MutableStateFlow(
        prefs.getBoolean(KEY_SHOW_TODAY_SHIFT_IN_NOTIFICATION, true)
    )
    val showTodayShiftInNotification: StateFlow<Boolean> = _showTodayShiftInNotification.asStateFlow()

    private val _showNextShiftInNotification = MutableStateFlow(
        prefs.getBoolean(KEY_SHOW_NEXT_SHIFT_IN_NOTIFICATION, true)
    )
    val showNextShiftInNotification: StateFlow<Boolean> = _showNextShiftInNotification.asStateFlow()

    private val _showHolidaysInNotification = MutableStateFlow(
        prefs.getBoolean(KEY_SHOW_HOLIDAYS_IN_NOTIFICATION, true)
    )
    val showHolidaysInNotification: StateFlow<Boolean> = _showHolidaysInNotification.asStateFlow()

    private val _showShiftTimeInNotification = MutableStateFlow(
        prefs.getBoolean(KEY_SHOW_SHIFT_TIME_IN_NOTIFICATION, true)
    )
    val showShiftTimeInNotification: StateFlow<Boolean> = _showShiftTimeInNotification.asStateFlow()

    private val _autoUpdateNotification = MutableStateFlow(
        prefs.getBoolean(KEY_AUTO_UPDATE_NOTIFICATION, true)
    )
    val autoUpdateNotification: StateFlow<Boolean> = _autoUpdateNotification.asStateFlow()

    fun setShiftReminderEnabled(enabled: Boolean) {
        _isShiftReminderEnabled.value = enabled
        prefs.edit().putBoolean(KEY_SHIFT_REMINDER_ENABLED, enabled).apply()
    }

    fun setShiftLeadTime(leadTime: ShiftReminderLeadTime) {
        _shiftLeadTime.value = leadTime
        prefs.edit().putInt(KEY_SHIFT_LEAD_TIME_MINUTES, leadTime.minutes).apply()
    }

    fun setTaskReminderEnabled(enabled: Boolean) {
        _isTaskReminderEnabled.value = enabled
        prefs.edit().putBoolean(KEY_TASK_REMINDER_ENABLED, enabled).apply()
    }

    fun setNoteReminderEnabled(enabled: Boolean) {
        _isNoteReminderEnabled.value = enabled
        prefs.edit().putBoolean(KEY_NOTE_REMINDER_ENABLED, enabled).apply()
    }

    fun setPersistentNotificationEnabled(enabled: Boolean) {
        _isPersistentNotificationEnabled.value = enabled
        prefs.edit().putBoolean(KEY_PERSISTENT_NOTIFICATION_ENABLED, enabled).apply()
    }

    fun setShowDateInNotification(show: Boolean) {
        _showDateInNotification.value = show
        prefs.edit().putBoolean(KEY_SHOW_DATE_IN_NOTIFICATION, show).apply()
    }

    fun setShowTodayShiftInNotification(show: Boolean) {
        _showTodayShiftInNotification.value = show
        prefs.edit().putBoolean(KEY_SHOW_TODAY_SHIFT_IN_NOTIFICATION, show).apply()
    }

    fun setShowNextShiftInNotification(show: Boolean) {
        _showNextShiftInNotification.value = show
        prefs.edit().putBoolean(KEY_SHOW_NEXT_SHIFT_IN_NOTIFICATION, show).apply()
    }

    fun setShowHolidaysInNotification(show: Boolean) {
        _showHolidaysInNotification.value = show
        prefs.edit().putBoolean(KEY_SHOW_HOLIDAYS_IN_NOTIFICATION, show).apply()
    }

    fun setShowShiftTimeInNotification(show: Boolean) {
        _showShiftTimeInNotification.value = show
        prefs.edit().putBoolean(KEY_SHOW_SHIFT_TIME_IN_NOTIFICATION, show).apply()
    }

    fun setAutoUpdateNotification(auto: Boolean) {
        _autoUpdateNotification.value = auto
        prefs.edit().putBoolean(KEY_AUTO_UPDATE_NOTIFICATION, auto).apply()
    }

    companion object {
        private const val KEY_SHIFT_REMINDER_ENABLED = "key_shift_reminder_enabled"
        private const val KEY_SHIFT_LEAD_TIME_MINUTES = "key_shift_lead_time_minutes"
        private const val KEY_TASK_REMINDER_ENABLED = "key_task_reminder_enabled"
        private const val KEY_NOTE_REMINDER_ENABLED = "key_note_reminder_enabled"

        private const val KEY_PERSISTENT_NOTIFICATION_ENABLED = "key_persistent_notification_enabled"
        private const val KEY_SHOW_DATE_IN_NOTIFICATION = "key_show_date_in_notification"
        private const val KEY_SHOW_TODAY_SHIFT_IN_NOTIFICATION = "key_show_today_shift_in_notification"
        private const val KEY_SHOW_NEXT_SHIFT_IN_NOTIFICATION = "key_show_next_shift_in_notification"
        private const val KEY_SHOW_HOLIDAYS_IN_NOTIFICATION = "key_show_holidays_in_notification"
        private const val KEY_SHOW_SHIFT_TIME_IN_NOTIFICATION = "key_show_shift_time_in_notification"
        private const val KEY_AUTO_UPDATE_NOTIFICATION = "key_auto_update_notification"

        @Volatile
        private var INSTANCE: NotificationPreferences? = null

        fun getInstance(context: Context): NotificationPreferences {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: NotificationPreferences(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
