package com.example.data.repository

import android.content.Context
import androidx.room.Room
import com.example.core.calendar.JalaliDate
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftType
import com.example.data.local.AppDatabase
import com.example.data.local.entities.CoworkerEntity
import com.example.data.local.entities.DailyOverrideEntity
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.data.local.entities.ShiftPatternEntity
import com.example.data.local.entities.ShiftReportEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.data.local.entities.TaskEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class ShiftRepository(private val database: AppDatabase) {

    private val patternDao = database.shiftPatternDao()
    private val overtimeDao = database.overtimeDao()
    private val leaveDao = database.leaveDao()
    private val restDao = database.restDao()
    private val swapDao = database.shiftSwapDao()
    private val noteDao = database.noteDao()
    private val overrideDao = database.dailyOverrideDao()
    private val taskDao = database.taskDao()
    private val reportDao = database.shiftReportDao()
    private val coworkerDao = database.coworkerDao()

    val allPatterns: Flow<List<ShiftPattern>> = patternDao.getAllPatterns().map { list ->
        list.map { it.toDomain() }
    }

    val activePattern: Flow<ShiftPattern?> = patternDao.getActivePattern().map { it?.toDomain() }

    val allOvertime: Flow<List<OvertimeEntity>> = overtimeDao.getAllOvertime()
    val allLeaves: Flow<List<LeaveEntity>> = leaveDao.getAllLeaves()
    val allRest: Flow<List<RestEntity>> = restDao.getAllRest()
    val allSwaps: Flow<List<ShiftSwapEntity>> = swapDao.getAllSwaps()
    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()
    val allOverrides: Flow<List<DailyOverrideEntity>> = overrideDao.getAllOverrides()
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()
    val allShiftReports: Flow<List<ShiftReportEntity>> = reportDao.getAllReports()
    val allCoworkers: Flow<List<CoworkerEntity>> = coworkerDao.getAllCoworkers()

    // Backup & Sync queries
    suspend fun getAllPatternsSync(): List<ShiftPatternEntity> = patternDao.getAllPatternsSync()
    suspend fun getAllOvertimeSync(): List<OvertimeEntity> = overtimeDao.getAllOvertimeSync()
    suspend fun getAllLeavesSync(): List<LeaveEntity> = leaveDao.getAllLeavesSync()
    suspend fun getAllRestSync(): List<RestEntity> = restDao.getAllRestSync()
    suspend fun getAllSwapsSync(): List<ShiftSwapEntity> = swapDao.getAllSwapsSync()
    suspend fun getAllNotesSync(): List<NoteEntity> = noteDao.getAllNotesSync()
    suspend fun getAllOverridesSync(): List<DailyOverrideEntity> = overrideDao.getAllOverridesSync()
    suspend fun getAllTasksSync(): List<TaskEntity> = taskDao.getAllTasksSync()
    suspend fun getAllShiftReportsSync(): List<ShiftReportEntity> = reportDao.getAllReportsSync()
    suspend fun getAllCoworkersSync(): List<CoworkerEntity> = coworkerDao.getAllCoworkersSync()

    suspend fun insertPatternEntitySync(entity: ShiftPatternEntity): Long = patternDao.insertPattern(entity)
    suspend fun deleteAllPatternsSync() = patternDao.deleteAllPatterns()

    suspend fun insertShiftReport(report: ShiftReportEntity): Long = reportDao.insertReport(report)
    suspend fun insertAllShiftReportsSync(reports: List<ShiftReportEntity>) = reportDao.insertAllReports(reports)
    suspend fun deleteShiftReportById(id: Long) = reportDao.deleteReportById(id)
    suspend fun deleteAllShiftReportsSync() = reportDao.deleteAllReports()

    suspend fun replaceAllOvertimeSync(list: List<OvertimeEntity>) {
        overtimeDao.deleteAllOvertime()
        overtimeDao.insertAllOvertime(list)
    }

    suspend fun replaceAllLeavesSync(list: List<LeaveEntity>) {
        leaveDao.deleteAllLeaves()
        leaveDao.insertAllLeaves(list)
    }

    suspend fun replaceAllRestSync(list: List<RestEntity>) {
        restDao.deleteAllRest()
        restDao.insertAllRest(list)
    }

    suspend fun replaceAllSwapsSync(list: List<ShiftSwapEntity>) {
        swapDao.deleteAllSwaps()
        swapDao.insertAllSwaps(list)
    }

    suspend fun replaceAllNotesSync(list: List<NoteEntity>) {
        noteDao.deleteAllNotes()
        noteDao.insertAllNotes(list)
    }

    suspend fun replaceAllOverridesSync(list: List<DailyOverrideEntity>) {
        overrideDao.deleteAllOverrides()
        overrideDao.insertAllOverrides(list)
    }

    suspend fun replaceAllTasksSync(list: List<TaskEntity>) {
        taskDao.deleteAllTasks()
        taskDao.insertAllTasks(list)
    }

    suspend fun insertOrUpdatePattern(pattern: ShiftPattern): Long {
        val entity = ShiftPatternEntity.fromDomain(pattern)
        val id = if (pattern.id == 0L) {
            patternDao.insertPattern(entity)
        } else {
            patternDao.updatePattern(entity)
            pattern.id
        }
        if (pattern.isActive) {
            setActivePattern(id)
        }
        return id
    }

    suspend fun deletePattern(pattern: ShiftPattern) {
        val entity = ShiftPatternEntity.fromDomain(pattern)
        patternDao.deletePattern(entity)
        if (pattern.isActive) {
            val remaining = patternDao.getAllPatternsSync()
            if (remaining.isNotEmpty()) {
                setActivePattern(remaining.first().id)
            }
        }
    }

    suspend fun setActivePattern(id: Long) {
        patternDao.clearActiveStatus()
        patternDao.setActivePattern(id)
    }

    suspend fun getPatternById(id: Long): ShiftPattern? {
        return patternDao.getPatternById(id)?.toDomain()
    }

    // Overtime
    suspend fun addOvertime(item: OvertimeEntity): Long = overtimeDao.insertOvertime(item)
    suspend fun deleteOvertime(id: Long) = overtimeDao.deleteOvertimeById(id)

    // Leaves
    suspend fun addLeave(item: LeaveEntity): Long = leaveDao.insertLeave(item)
    suspend fun deleteLeave(id: Long) = leaveDao.deleteLeaveById(id)

    // Rest
    suspend fun addRest(item: RestEntity): Long = restDao.insertRest(item)
    suspend fun deleteRest(id: Long) = restDao.deleteRestById(id)

    // Swaps
    suspend fun addSwap(item: ShiftSwapEntity): Long = swapDao.insertSwap(item)
    suspend fun deleteSwap(id: Long) = swapDao.deleteSwapById(id)

    // Notes
    suspend fun saveNote(date: String, text: String, patternId: Long = 0): Long {
        if (text.isBlank()) {
            noteDao.deleteNoteForDate(date)
            return 0
        }
        return noteDao.insertNote(NoteEntity(date = date, text = text, patternId = patternId))
    }
    suspend fun getNote(date: String): NoteEntity? = noteDao.getNoteForDate(date)
    suspend fun deleteNote(date: String) = noteDao.deleteNoteForDate(date)

    // Overrides
    suspend fun saveOverride(date: String, shiftCode: String, note: String = "") {
        overrideDao.insertOverride(DailyOverrideEntity(date = date, shiftCode = shiftCode, note = note))
    }
    suspend fun deleteOverride(date: String) {
        overrideDao.deleteOverrideForDate(date)
    }

    // Tasks & Reminders
    suspend fun insertOrUpdateTask(task: TaskEntity): Long {
        return if (task.id == 0L) {
            taskDao.insertTask(task)
        } else {
            taskDao.updateTask(task)
            task.id
        }
    }

    suspend fun deleteTask(id: Long) {
        taskDao.deleteTaskById(id)
    }

    suspend fun setTaskCompleted(id: Long, completed: Boolean) {
        taskDao.setTaskCompleted(id, completed)
    }

    // Coworkers & Contacts
    suspend fun insertOrUpdateCoworker(coworker: CoworkerEntity): Long {
        return if (coworker.id == 0L) {
            coworkerDao.insertCoworker(coworker)
        } else {
            coworkerDao.updateCoworker(coworker)
            coworker.id
        }
    }

    suspend fun deleteCoworker(id: Long) {
        coworkerDao.deleteCoworkerById(id)
    }

    suspend fun replaceAllCoworkersSync(list: List<CoworkerEntity>) {
        coworkerDao.deleteAllCoworkers()
        coworkerDao.insertAllCoworkers(list)
    }

    /**
     * Seeds default generic shift patterns if database is empty.
     */
    suspend fun seedInitialDataIfEmpty() {
        if (patternDao.getCount() == 0) {
            loadMainShiftSchedule(com.example.core.shift.MainShiftType.IRREGULAR_THREE_SHIFT, com.example.core.shift.ShiftGroup.A)
        }
    }

    suspend fun loadMainShiftSchedule(type: com.example.core.shift.MainShiftType, group: com.example.core.shift.ShiftGroup = com.example.core.shift.ShiftGroup.A) {
        val patterns = com.example.core.shift.GenericShiftPresetsFactory.generatePatternsForMainType(type, group)
        patternDao.clearActiveStatus()
        val existing = patternDao.getAllPatternsSync()
        for (p in existing) {
            if (p.companyName != "سفارشی" && p.companyName != "الگوی سفارشی") {
                patternDao.deletePattern(p)
            }
        }
        var activeId = 0L
        for (p in patterns) {
            val entity = ShiftPatternEntity.fromDomain(p)
            val insertedId = patternDao.insertPattern(entity)
            if (p.isActive) {
                activeId = insertedId
            }
        }
        if (activeId > 0) {
            setActivePattern(activeId)
        } else if (patterns.isNotEmpty()) {
            val all = patternDao.getAllPatternsSync()
            all.firstOrNull()?.let { setActivePattern(it.id) }
        }
    }

    suspend fun loadGenericPreset(preset: com.example.core.shift.GenericPresetType, selectedGroup: String = "A") {
        val type = preset.toMainShiftType()
        val group = com.example.core.shift.ShiftGroup.fromCode(selectedGroup)
        loadMainShiftSchedule(type, group)
    }

    suspend fun renamePattern(id: Long, newShiftName: String, newLabel: String? = null) {
        val current = patternDao.getPatternById(id) ?: return
        val updated = current.copy(
            shiftName = newShiftName,
            companyName = newLabel ?: current.companyName
        )
        patternDao.updatePattern(updated)
    }

    companion object {
        @Volatile
        private var instance: ShiftRepository? = null

        fun getInstance(context: Context): ShiftRepository {
            return instance ?: synchronized(this) {
                instance ?: run {
                    val db = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "shift_man.db"
                    ).addMigrations(AppDatabase.MIGRATION_4_5).build()
                    val repo = ShiftRepository(db)
                    CoroutineScope(Dispatchers.IO).launch {
                        repo.seedInitialDataIfEmpty()
                    }
                    instance = repo
                    repo
                }
            }
        }
    }
}
