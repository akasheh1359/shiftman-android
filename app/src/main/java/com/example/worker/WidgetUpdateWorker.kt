package com.example.worker

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.notification.PersistentNotificationService
import com.example.widget.CalendarWidget
import com.example.widget.MultiDayWidget
import com.example.widget.NextShiftWidget
import com.example.widget.SalaryWidget
import com.example.widget.TodayShiftWidget

class WidgetUpdateWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            TodayShiftWidget().updateAll(appContext)
            NextShiftWidget().updateAll(appContext)
            MultiDayWidget().updateAll(appContext)
            CalendarWidget().updateAll(appContext)
            SalaryWidget().updateAll(appContext)

            PersistentNotificationService.startOrUpdate(appContext)

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}
