package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.notification.NotificationPreferences
import com.example.core.notification.ShiftNotificationScheduler
import com.example.core.notification.ShiftReminderLeadTime
import com.example.core.security.SecurityPreferences
import com.example.core.shift.ShiftPattern
import com.example.data.local.entities.CoworkerEntity
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.data.local.entities.ShiftReportEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.data.local.entities.TaskEntity
import com.example.data.repository.ShiftRepository
import com.example.ui.theme.AppFont
import com.example.ui.theme.FontSizeOption
import com.example.ui.theme.FontWeightPreset
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ShiftRepository.getInstance(application)
    private val notificationPreferences = NotificationPreferences.getInstance(application)
    private val securityPreferences = SecurityPreferences.getInstance(application)

    val isShiftReminderEnabled: StateFlow<Boolean> = notificationPreferences.isShiftReminderEnabled
    val shiftLeadTime: StateFlow<ShiftReminderLeadTime> = notificationPreferences.shiftLeadTime
    val isTaskReminderEnabled: StateFlow<Boolean> = notificationPreferences.isTaskReminderEnabled
    val isNoteReminderEnabled: StateFlow<Boolean> = notificationPreferences.isNoteReminderEnabled

    val userProfileName: StateFlow<String> = securityPreferences.userName
    val userPersonnelCode: StateFlow<String> = securityPreferences.personnelCode
    val isSecurityPinEnabled: StateFlow<Boolean> = securityPreferences.isPinEnabled
    val isBiometricAuthEnabled: StateFlow<Boolean> = securityPreferences.isBiometricEnabled
    val requireLockOnAppStart: StateFlow<Boolean> = securityPreferences.requireLockOnAppStart

    init {
        // Initial scheduling when ViewModel is created
        viewModelScope.launch {
            ShiftNotificationScheduler.scheduleNextShiftReminder(application)
            com.example.notification.NotificationScheduler.syncAll(application)
        }
    }

    val allPatterns: StateFlow<List<ShiftPattern>> = repository.allPatterns.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val activePattern: StateFlow<ShiftPattern?> = repository.activePattern.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val allOvertime: StateFlow<List<OvertimeEntity>> = repository.allOvertime.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allLeaves: StateFlow<List<LeaveEntity>> = repository.allLeaves.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allRest: StateFlow<List<RestEntity>> = repository.allRest.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allSwaps: StateFlow<List<ShiftSwapEntity>> = repository.allSwaps.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allNotes: StateFlow<List<NoteEntity>> = repository.allNotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allTasks: StateFlow<List<TaskEntity>> = repository.allTasks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allShiftReports: StateFlow<List<ShiftReportEntity>> = repository.allShiftReports.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allCoworkers: StateFlow<List<CoworkerEntity>> = repository.allCoworkers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val themePreferences = ThemePreferences.getInstance(application)
    val themeMode: StateFlow<ThemeMode> = themePreferences.themeMode
    val themeStyle: StateFlow<com.example.ui.theme.AppThemeStyle> = themePreferences.themeStyle
    val appFont: StateFlow<AppFont> = themePreferences.appFont
    val fontSizeOption: StateFlow<FontSizeOption> = themePreferences.fontSizeOption
    val fontWeightPreset: StateFlow<FontWeightPreset> = themePreferences.fontWeightPreset
    val hasCompletedOnboarding: StateFlow<Boolean> = themePreferences.hasCompletedOnboarding
    val isInitialShiftSetupDone: StateFlow<Boolean> = themePreferences.isInitialShiftSetupDone
    val selectedPresetId: StateFlow<String> = themePreferences.selectedPresetId
    val mainShiftType: StateFlow<com.example.core.shift.MainShiftType> = themePreferences.mainShiftType
    val shiftGroup: StateFlow<com.example.core.shift.ShiftGroup> = themePreferences.shiftGroup

    fun setThemeMode(mode: ThemeMode) {
        themePreferences.setThemeMode(mode)
        viewModelScope.launch {
            com.example.widget.WidgetThemeHelper.refreshAllWidgets(getApplication())
        }
    }

    fun setThemeStyle(style: com.example.ui.theme.AppThemeStyle) {
        themePreferences.setThemeStyle(style)
        viewModelScope.launch {
            com.example.widget.WidgetThemeHelper.refreshAllWidgets(getApplication())
        }
    }

    fun setAppFont(font: AppFont) {
        themePreferences.setAppFont(font)
    }

    fun setFontSizeOption(size: FontSizeOption) {
        themePreferences.setFontSizeOption(size)
    }

    fun setFontWeightPreset(preset: FontWeightPreset) {
        themePreferences.setFontWeightPreset(preset)
    }

    fun resetPersonalizationToDefaults() {
        themePreferences.resetPersonalizationToDefaults()
    }

    fun setHasCompletedOnboarding(completed: Boolean) {
        themePreferences.setHasCompletedOnboarding(completed)
    }

    fun setInitialShiftSetupDone(done: Boolean) {
        themePreferences.setInitialShiftSetupDone(done)
    }

    fun setShiftReminderEnabled(enabled: Boolean) {
        notificationPreferences.setShiftReminderEnabled(enabled)
        viewModelScope.launch {
            if (enabled) {
                ShiftNotificationScheduler.scheduleNextShiftReminder(getApplication())
            } else {
                ShiftNotificationScheduler.cancelShiftReminder(getApplication())
            }
        }
    }

    fun setShiftReminderLeadTime(leadTime: ShiftReminderLeadTime) {
        notificationPreferences.setShiftLeadTime(leadTime)
        viewModelScope.launch {
            if (notificationPreferences.isShiftReminderEnabled.value) {
                ShiftNotificationScheduler.scheduleNextShiftReminder(getApplication())
            }
        }
    }

    fun setTaskReminderEnabled(enabled: Boolean) {
        notificationPreferences.setTaskReminderEnabled(enabled)
        viewModelScope.launch {
            ShiftNotificationScheduler.rescheduleAll(getApplication())
        }
    }

    fun setNoteReminderEnabled(enabled: Boolean) {
        notificationPreferences.setNoteReminderEnabled(enabled)
    }

    fun sendTestNotification() {
        ShiftNotificationScheduler.triggerTestNotification(getApplication())
    }

    fun selectShiftSchedule(type: com.example.core.shift.MainShiftType, group: com.example.core.shift.ShiftGroup = com.example.core.shift.ShiftGroup.A) {
        viewModelScope.launch {
            repository.loadMainShiftSchedule(type, group)
            themePreferences.setMainShiftSchedule(type, group)
            ShiftNotificationScheduler.scheduleNextShiftReminder(getApplication())
        }
    }

    fun completeOnboarding(type: com.example.core.shift.MainShiftType, group: com.example.core.shift.ShiftGroup = com.example.core.shift.ShiftGroup.A) {
        viewModelScope.launch {
            repository.loadMainShiftSchedule(type, group)
            themePreferences.setMainShiftSchedule(type, group)
            themePreferences.setHasCompletedOnboarding(true)
            ShiftNotificationScheduler.scheduleNextShiftReminder(getApplication())
        }
    }

    fun completeOnboarding(preset: com.example.core.shift.GenericPresetType, selectedGroup: String = "A") {
        viewModelScope.launch {
            val type = preset.toMainShiftType()
            val group = com.example.core.shift.ShiftGroup.fromCode(selectedGroup)
            selectShiftSchedule(type, group)
            themePreferences.setHasCompletedOnboarding(true)
            ShiftNotificationScheduler.scheduleNextShiftReminder(getApplication())
        }
    }

    fun loadGenericPreset(preset: com.example.core.shift.GenericPresetType, selectedGroup: String = "A") {
        viewModelScope.launch {
            val type = preset.toMainShiftType()
            val group = com.example.core.shift.ShiftGroup.fromCode(selectedGroup)
            selectShiftSchedule(type, group)
            ShiftNotificationScheduler.scheduleNextShiftReminder(getApplication())
        }
    }

    fun renamePattern(id: Long, newShiftName: String, newLabel: String? = null) {
        viewModelScope.launch {
            repository.renamePattern(id, newShiftName, newLabel)
            ShiftNotificationScheduler.scheduleNextShiftReminder(getApplication())
        }
    }

    fun saveTask(task: TaskEntity) {
        viewModelScope.launch {
            val id = repository.insertOrUpdateTask(task)
            val updatedTask = if (task.id == 0L) task.copy(id = id) else task
            if (updatedTask.hasReminder && !updatedTask.isCompleted) {
                ShiftNotificationScheduler.scheduleTaskReminder(getApplication(), updatedTask)
            } else {
                ShiftNotificationScheduler.cancelTaskReminder(getApplication(), updatedTask.id)
            }
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            repository.deleteTask(id)
            ShiftNotificationScheduler.cancelTaskReminder(getApplication(), id)
        }
    }

    fun setTaskCompleted(id: Long, completed: Boolean) {
        viewModelScope.launch {
            repository.setTaskCompleted(id, completed)
            if (completed) {
                ShiftNotificationScheduler.cancelTaskReminder(getApplication(), id)
            } else {
                val task = repository.getAllTasksSync().find { it.id == id }
                if (task != null && task.hasReminder) {
                    ShiftNotificationScheduler.scheduleTaskReminder(getApplication(), task)
                }
            }
        }
    }

    fun setActivePattern(id: Long) {
        viewModelScope.launch {
            repository.setActivePattern(id)
            ShiftNotificationScheduler.scheduleNextShiftReminder(getApplication())
        }
    }

    fun savePattern(pattern: ShiftPattern) {
        viewModelScope.launch {
            val id = repository.insertOrUpdatePattern(pattern)
            if (pattern.isActive || allPatterns.value.isEmpty()) {
                repository.setActivePattern(id)
            }
            ShiftNotificationScheduler.scheduleNextShiftReminder(getApplication())
        }
    }

    fun deletePattern(pattern: ShiftPattern) {
        viewModelScope.launch {
            repository.deletePattern(pattern)
            ShiftNotificationScheduler.scheduleNextShiftReminder(getApplication())
        }
    }

    fun saveOvertime(item: OvertimeEntity) {
        val activeId = activePattern.value?.id ?: 0L
        val itemToSave = if (item.patternId == 0L && activeId != 0L) item.copy(patternId = activeId) else item
        viewModelScope.launch {
            repository.addOvertime(itemToSave)
        }
    }

    fun deleteOvertime(id: Long) {
        viewModelScope.launch {
            repository.deleteOvertime(id)
        }
    }

    fun saveLeave(item: LeaveEntity) {
        val activeId = activePattern.value?.id ?: 0L
        val itemToSave = if (item.patternId == 0L && activeId != 0L) item.copy(patternId = activeId) else item
        viewModelScope.launch {
            repository.addLeave(itemToSave)
        }
    }

    fun deleteLeave(id: Long) {
        viewModelScope.launch {
            repository.deleteLeave(id)
        }
    }

    fun saveRest(item: RestEntity) {
        val activeId = activePattern.value?.id ?: 0L
        val itemToSave = if (item.patternId == 0L && activeId != 0L) item.copy(patternId = activeId) else item
        viewModelScope.launch {
            repository.addRest(itemToSave)
        }
    }

    fun deleteRest(id: Long) {
        viewModelScope.launch {
            repository.deleteRest(id)
        }
    }

    fun saveSwap(item: ShiftSwapEntity) {
        val activeId = activePattern.value?.id ?: 0L
        val itemToSave = if (item.patternId == 0L && activeId != 0L) item.copy(patternId = activeId) else item
        viewModelScope.launch {
            repository.addSwap(itemToSave)
        }
    }

    fun deleteSwap(id: Long) {
        viewModelScope.launch {
            repository.deleteSwap(id)
        }
    }

    fun saveNote(date: String, text: String) {
        val activeId = activePattern.value?.id ?: 0L
        viewModelScope.launch {
            repository.saveNote(date, text, activeId)
        }
    }

    fun saveShiftReport(item: ShiftReportEntity) {
        val activeId = activePattern.value?.id ?: 0L
        val itemToSave = if (item.patternId == 0L && activeId != 0L) item.copy(patternId = activeId) else item
        viewModelScope.launch {
            repository.insertShiftReport(itemToSave)
        }
    }

    fun deleteShiftReport(id: Long) {
        viewModelScope.launch {
            repository.deleteShiftReportById(id)
        }
    }

    fun saveCoworker(coworker: CoworkerEntity) {
        viewModelScope.launch {
            repository.insertOrUpdateCoworker(coworker)
        }
    }

    fun saveCoworkerAndReturn(coworker: CoworkerEntity, onSaved: (CoworkerEntity) -> Unit) {
        viewModelScope.launch {
            val savedId = repository.insertOrUpdateCoworker(coworker)
            val saved = if (coworker.id == 0L) coworker.copy(id = savedId) else coworker
            onSaved(saved)
        }
    }

    fun deleteCoworker(id: Long) {
        viewModelScope.launch {
            repository.deleteCoworker(id)
        }
    }

    suspend fun createBackupJson(): String {
        return com.example.core.backup.BackupRestoreHelper.exportDatabaseToJson(repository)
    }

    suspend fun saveBackupToDownloads(context: android.content.Context): Result<String> {
        val json = createBackupJson()
        val itemCount = com.example.core.backup.BackupRestoreHelper.parseBackupSummary(json).getOrNull()?.totalItems ?: 0
        val result = com.example.core.backup.BackupRestoreHelper.saveBackupToDownloads(context, json)
        result.onSuccess { fileName ->
            com.example.core.backup.BackupRestoreHelper.recordLastBackup(
                context = context,
                fileName = fileName,
                locationLabel = "Downloads / ShiftMan",
                itemCount = itemCount
            )
        }
        return result
    }

    suspend fun saveBackupToUri(
        context: android.content.Context,
        uri: android.net.Uri,
        displayName: String = com.example.core.backup.BackupRestoreHelper.generateDefaultBackupFileName()
    ): Result<String> {
        val json = createBackupJson()
        val itemCount = com.example.core.backup.BackupRestoreHelper.parseBackupSummary(json).getOrNull()?.totalItems ?: 0
        val result = com.example.core.backup.BackupRestoreHelper.saveBackupToUri(context, uri, json, displayName)
        result.onSuccess { fileName ->
            com.example.core.backup.BackupRestoreHelper.recordLastBackup(
                context = context,
                fileName = fileName,
                locationLabel = "محل انتخابی کاربر",
                itemCount = itemCount
            )
        }
        return result
    }

    suspend fun restoreFromJson(json: String): Result<Int> {
        return com.example.core.backup.BackupRestoreHelper.restoreDatabaseFromJson(repository, json)
    }

    suspend fun autoRestoreFromLatest(context: android.content.Context): Result<Int> {
        val latest = com.example.core.backup.BackupRestoreHelper.findLatestBackupFile(context)
            ?: return Result.failure(Exception("هیچ فایل پشتیبانی در پوشه دانلودها یافت نشد."))
        return restoreFromJson(latest.second)
    }

    suspend fun getLatestBackupFileName(context: android.content.Context): String? {
        return com.example.core.backup.BackupRestoreHelper.findLatestBackupFile(context)?.first
    }

    suspend fun getLatestBackupFileWithContent(context: android.content.Context): Pair<String, String>? {
        return com.example.core.backup.BackupRestoreHelper.findLatestBackupFile(context)
    }
}
