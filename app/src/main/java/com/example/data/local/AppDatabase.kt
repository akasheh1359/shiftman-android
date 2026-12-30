package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
import kotlinx.coroutines.flow.Flow

@Dao
interface ShiftPatternDao {
    @Query("SELECT * FROM shift_patterns ORDER BY id ASC")
    fun getAllPatterns(): Flow<List<ShiftPatternEntity>>

    @Query("SELECT * FROM shift_patterns ORDER BY id ASC")
    suspend fun getAllPatternsSync(): List<ShiftPatternEntity>

    @Query("SELECT * FROM shift_patterns WHERE isActive = 1 LIMIT 1")
    fun getActivePattern(): Flow<ShiftPatternEntity?>

    @Query("SELECT * FROM shift_patterns WHERE id = :id")
    suspend fun getPatternById(id: Long): ShiftPatternEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPattern(pattern: ShiftPatternEntity): Long

    @Update
    suspend fun updatePattern(pattern: ShiftPatternEntity)

    @Delete
    suspend fun deletePattern(pattern: ShiftPatternEntity)

    @Query("DELETE FROM shift_patterns")
    suspend fun deleteAllPatterns()

    @Query("UPDATE shift_patterns SET isActive = 0")
    suspend fun clearActiveStatus()

    @Query("UPDATE shift_patterns SET isActive = 1 WHERE id = :id")
    suspend fun setActivePattern(id: Long)

    @Query("SELECT COUNT(*) FROM shift_patterns")
    suspend fun getCount(): Int
}

@Dao
interface OvertimeDao {
    @Query("SELECT * FROM overtime_records ORDER BY date DESC")
    fun getAllOvertime(): Flow<List<OvertimeEntity>>

    @Query("SELECT * FROM overtime_records")
    suspend fun getAllOvertimeSync(): List<OvertimeEntity>

    @Query("SELECT * FROM overtime_records WHERE date LIKE :monthPrefix || '%'")
    fun getOvertimeForMonth(monthPrefix: String): Flow<List<OvertimeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOvertime(item: OvertimeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllOvertime(items: List<OvertimeEntity>)

    @Delete
    suspend fun deleteOvertime(item: OvertimeEntity)

    @Query("DELETE FROM overtime_records WHERE id = :id")
    suspend fun deleteOvertimeById(id: Long)

    @Query("DELETE FROM overtime_records")
    suspend fun deleteAllOvertime()
}

@Dao
interface LeaveDao {
    @Query("SELECT * FROM leave_records ORDER BY date DESC")
    fun getAllLeaves(): Flow<List<LeaveEntity>>

    @Query("SELECT * FROM leave_records")
    suspend fun getAllLeavesSync(): List<LeaveEntity>

    @Query("SELECT * FROM leave_records WHERE date LIKE :monthPrefix || '%'")
    fun getLeavesForMonth(monthPrefix: String): Flow<List<LeaveEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeave(item: LeaveEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllLeaves(items: List<LeaveEntity>)

    @Delete
    suspend fun deleteLeave(item: LeaveEntity)

    @Query("DELETE FROM leave_records WHERE id = :id")
    suspend fun deleteLeaveById(id: Long)

    @Query("DELETE FROM leave_records")
    suspend fun deleteAllLeaves()
}

@Dao
interface RestDao {
    @Query("SELECT * FROM rest_records ORDER BY date DESC")
    fun getAllRest(): Flow<List<RestEntity>>

    @Query("SELECT * FROM rest_records")
    suspend fun getAllRestSync(): List<RestEntity>

    @Query("SELECT * FROM rest_records WHERE date LIKE :monthPrefix || '%'")
    fun getRestForMonth(monthPrefix: String): Flow<List<RestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRest(item: RestEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllRest(items: List<RestEntity>)

    @Delete
    suspend fun deleteRest(item: RestEntity)

    @Query("DELETE FROM rest_records WHERE id = :id")
    suspend fun deleteRestById(id: Long)

    @Query("DELETE FROM rest_records")
    suspend fun deleteAllRest()
}

@Dao
interface ShiftSwapDao {
    @Query("SELECT * FROM shift_swap_records ORDER BY date DESC")
    fun getAllSwaps(): Flow<List<ShiftSwapEntity>>

    @Query("SELECT * FROM shift_swap_records")
    suspend fun getAllSwapsSync(): List<ShiftSwapEntity>

    @Query("SELECT * FROM shift_swap_records WHERE date LIKE :monthPrefix || '%'")
    fun getSwapsForMonth(monthPrefix: String): Flow<List<ShiftSwapEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSwap(item: ShiftSwapEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSwaps(items: List<ShiftSwapEntity>)

    @Delete
    suspend fun deleteSwap(item: ShiftSwapEntity)

    @Query("DELETE FROM shift_swap_records WHERE id = :id")
    suspend fun deleteSwapById(id: Long)

    @Query("DELETE FROM shift_swap_records")
    suspend fun deleteAllSwaps()
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM daily_notes ORDER BY date DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM daily_notes")
    suspend fun getAllNotesSync(): List<NoteEntity>

    @Query("SELECT * FROM daily_notes WHERE date = :date LIMIT 1")
    suspend fun getNoteForDate(date: String): NoteEntity?

    @Query("SELECT * FROM daily_notes WHERE date LIKE :monthPrefix || '%'")
    fun getNotesForMonth(monthPrefix: String): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(item: NoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllNotes(items: List<NoteEntity>)

    @Delete
    suspend fun deleteNote(item: NoteEntity)

    @Query("DELETE FROM daily_notes WHERE date = :date")
    suspend fun deleteNoteForDate(date: String)

    @Query("DELETE FROM daily_notes")
    suspend fun deleteAllNotes()
}

@Dao
interface DailyOverrideDao {
    @Query("SELECT * FROM daily_overrides")
    fun getAllOverrides(): Flow<List<DailyOverrideEntity>>

    @Query("SELECT * FROM daily_overrides")
    suspend fun getAllOverridesSync(): List<DailyOverrideEntity>

    @Query("SELECT * FROM daily_overrides WHERE date = :date LIMIT 1")
    suspend fun getOverrideForDate(date: String): DailyOverrideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOverride(item: DailyOverrideEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllOverrides(items: List<DailyOverrideEntity>)

    @Query("DELETE FROM daily_overrides WHERE date = :date")
    suspend fun deleteOverrideForDate(date: String)

    @Query("DELETE FROM daily_overrides")
    suspend fun deleteAllOverrides()
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks_reminders ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks_reminders")
    suspend fun getAllTasksSync(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks_reminders WHERE id = :id")
    suspend fun deleteTaskById(id: Long)

    @Query("UPDATE tasks_reminders SET isCompleted = :completed WHERE id = :id")
    suspend fun setTaskCompleted(id: Long, completed: Boolean)

    @Query("DELETE FROM tasks_reminders")
    suspend fun deleteAllTasks()
}

@Dao
interface ShiftReportDao {
    @Query("SELECT * FROM shift_reports ORDER BY date DESC, id DESC")
    fun getAllReports(): Flow<List<ShiftReportEntity>>

    @Query("SELECT * FROM shift_reports")
    suspend fun getAllReportsSync(): List<ShiftReportEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(item: ShiftReportEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllReports(items: List<ShiftReportEntity>)

    @Delete
    suspend fun deleteReport(item: ShiftReportEntity)

    @Query("DELETE FROM shift_reports WHERE id = :id")
    suspend fun deleteReportById(id: Long)

    @Query("DELETE FROM shift_reports")
    suspend fun deleteAllReports()
}

@Dao
interface CoworkerDao {
    @Query("SELECT * FROM coworkers ORDER BY fullName COLLATE NOCASE ASC, id DESC")
    fun getAllCoworkers(): Flow<List<CoworkerEntity>>

    @Query("SELECT * FROM coworkers ORDER BY fullName COLLATE NOCASE ASC, id DESC")
    suspend fun getAllCoworkersSync(): List<CoworkerEntity>

    @Query("SELECT * FROM coworkers WHERE id = :id LIMIT 1")
    suspend fun getCoworkerById(id: Long): CoworkerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoworker(coworker: CoworkerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCoworkers(coworkers: List<CoworkerEntity>)

    @Update
    suspend fun updateCoworker(coworker: CoworkerEntity)

    @Delete
    suspend fun deleteCoworker(coworker: CoworkerEntity)

    @Query("DELETE FROM coworkers WHERE id = :id")
    suspend fun deleteCoworkerById(id: Long)

    @Query("DELETE FROM coworkers")
    suspend fun deleteAllCoworkers()
}

@Database(
    entities = [
        ShiftPatternEntity::class,
        OvertimeEntity::class,
        LeaveEntity::class,
        RestEntity::class,
        ShiftSwapEntity::class,
        NoteEntity::class,
        DailyOverrideEntity::class,
        TaskEntity::class,
        ShiftReportEntity::class,
        CoworkerEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun shiftPatternDao(): ShiftPatternDao
    abstract fun overtimeDao(): OvertimeDao
    abstract fun leaveDao(): LeaveDao
    abstract fun restDao(): RestDao
    abstract fun shiftSwapDao(): ShiftSwapDao
    abstract fun noteDao(): NoteDao
    abstract fun dailyOverrideDao(): DailyOverrideDao
    abstract fun taskDao(): TaskDao
    abstract fun shiftReportDao(): ShiftReportDao
    abstract fun coworkerDao(): CoworkerDao

    companion object {
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `coworkers` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `fullName` TEXT NOT NULL,
                        `phone` TEXT NOT NULL,
                        `role` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "ALTER TABLE `tasks_reminders` ADD COLUMN `priority` TEXT NOT NULL DEFAULT 'NORMAL'"
                )
                db.execSQL(
                    "ALTER TABLE `tasks_reminders` ADD COLUMN `repeatRule` TEXT NOT NULL DEFAULT 'NONE'"
                )
            }
        }
    }
}

