package com.example.core.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver triggered by AlarmManager to post shift and task reminder notifications.
 */
class ShiftAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return

        when (intent.action) {
            ACTION_SHIFT_REMINDER -> {
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "⏰ شیفت بعدی شما"
                val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "یادآوری شیفت کاری"
                val categoryName = intent.getStringExtra(EXTRA_SHIFT_CATEGORY) ?: "DAY"

                // 1. Send the current notification
                ShiftNotificationManager.sendShiftReminderNotification(
                    context = context,
                    title = title,
                    message = message,
                    shiftCategoryName = categoryName
                )

                // 2. Schedule the next shift in sequence
                CoroutineScope(Dispatchers.IO).launch {
                    ShiftNotificationScheduler.scheduleNextShiftReminder(context)
                }
            }

            ACTION_TASK_REMINDER -> {
                val taskId = intent.getLongExtra(EXTRA_TASK_ID, 0L)
                val taskTitle = intent.getStringExtra(EXTRA_TASK_TITLE) ?: "وظیفه کاری"
                val taskDesc = intent.getStringExtra(EXTRA_TASK_DESCRIPTION) ?: ""
                val taskPriority = intent.getStringExtra(EXTRA_TASK_PRIORITY) ?: "NORMAL"
                val repeatRule = intent.getStringExtra(EXTRA_TASK_REPEAT_RULE) ?: "NONE"

                ShiftNotificationManager.sendTaskReminderNotification(
                    context = context,
                    taskId = taskId,
                    taskTitle = taskTitle,
                    taskDescription = taskDesc,
                    priority = taskPriority
                )

                if (taskId > 0L && repeatRule != "NONE") {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val repo = com.example.data.repository.ShiftRepository.getInstance(context)
                            val task = repo.getAllTasksSync().find { it.id == taskId }
                            if (task != null && !task.isCompleted && task.hasReminder) {
                                val nextDate = ShiftNotificationScheduler.computeNextOccurrence(task.dueDate, task.repeatRule)
                                if (nextDate != null) {
                                    val updated = task.copy(dueDate = nextDate)
                                    repo.insertOrUpdateTask(updated)
                                    ShiftNotificationScheduler.scheduleTaskReminder(context, updated)
                                }
                            }
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            }

            ACTION_TEST_NOTIFICATION -> {
                ShiftNotificationManager.sendTestNotification(context)
            }
        }
    }

    companion object {
        const val ACTION_SHIFT_REMINDER = "com.example.ACTION_SHIFT_REMINDER"
        const val ACTION_TASK_REMINDER = "com.example.ACTION_TASK_REMINDER"
        const val ACTION_TEST_NOTIFICATION = "com.example.ACTION_TEST_NOTIFICATION"

        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_SHIFT_CATEGORY = "extra_shift_category"
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_TASK_TITLE = "extra_task_title"
        const val EXTRA_TASK_DESCRIPTION = "extra_task_description"
        const val EXTRA_TASK_PRIORITY = "extra_task_priority"
        const val EXTRA_TASK_REPEAT_RULE = "extra_task_repeat_rule"
    }
}

