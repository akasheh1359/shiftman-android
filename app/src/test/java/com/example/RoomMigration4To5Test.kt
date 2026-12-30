package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.entities.CoworkerEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RoomMigration4To5Test {

    private fun createV4Database(context: Context, dbName: String) {
        context.deleteDatabase(dbName)
        val callback = object : SupportSQLiteOpenHelper.Callback(4) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `shift_patterns` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `companyName` TEXT NOT NULL, `shiftName` TEXT NOT NULL, `groupCode` TEXT NOT NULL, `startYear` INTEGER NOT NULL, `startMonth` INTEGER NOT NULL, `startDay` INTEGER NOT NULL, `cycleCodes` TEXT NOT NULL, `description` TEXT NOT NULL, `colorHex` INTEGER NOT NULL, `isActive` INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `overtime_records` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` TEXT NOT NULL, `startTime` TEXT NOT NULL, `endTime` TEXT NOT NULL, `durationMinutes` INTEGER NOT NULL, `description` TEXT NOT NULL, `patternId` INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `leave_records` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` TEXT NOT NULL, `isHourly` INTEGER NOT NULL, `startTime` TEXT NOT NULL, `endTime` TEXT NOT NULL, `durationMinutes` INTEGER NOT NULL, `description` TEXT NOT NULL, `patternId` INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `rest_records` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` TEXT NOT NULL, `startTime` TEXT NOT NULL, `endTime` TEXT NOT NULL, `durationMinutes` INTEGER NOT NULL, `description` TEXT NOT NULL, `patternId` INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `shift_swap_records` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` TEXT NOT NULL, `originalShift` TEXT NOT NULL, `newShift` TEXT NOT NULL, `coworkerName` TEXT NOT NULL, `coworkerPhone` TEXT NOT NULL, `description` TEXT NOT NULL, `patternId` INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `daily_notes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` TEXT NOT NULL, `text` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `patternId` INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `daily_overrides` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` TEXT NOT NULL, `shiftCode` TEXT NOT NULL, `note` TEXT NOT NULL, `patternId` INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `tasks_reminders` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `category` TEXT NOT NULL, `dueDate` TEXT NOT NULL, `dueTime` TEXT NOT NULL, `hasReminder` INTEGER NOT NULL, `isCompleted` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `shift_reports` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` TEXT NOT NULL, `title` TEXT NOT NULL, `colleagues` TEXT NOT NULL, `eventsDescription` TEXT NOT NULL, `incidentsDescription` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `patternId` INTEGER NOT NULL)")

                // Seed pre-migration records across legacy tables
                db.execSQL("INSERT INTO `overtime_records` (`date`, `startTime`, `endTime`, `durationMinutes`, `description`, `patternId`) VALUES ('1405-01-10', '15:00', '19:00', 240, 'اضافه‌کاری قدیمی', 1)")
                db.execSQL("INSERT INTO `shift_swap_records` (`date`, `originalShift`, `newShift`, `coworkerName`, `coworkerPhone`, `description`, `patternId`) VALUES ('1405-01-11', 'شیفت صبح', 'شیفت عصر', 'علی رضایی', '09121112233', 'تعویض قبلی', 1)")
                db.execSQL("INSERT INTO `daily_notes` (`date`, `text`, `createdAt`, `patternId`) VALUES ('1405-01-12', 'یادداشت محفوظ', 123456, 1)")
                db.execSQL("INSERT INTO `tasks_reminders` (`title`, `description`, `category`, `dueDate`, `dueTime`, `hasReminder`, `isCompleted`, `createdAt`) VALUES ('بررسی تجهیزات قدیمی', 'توضیح تستی', 'کاری', '1405/01/15', '09:30', 1, 0, 999999)")
            }

            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(callback)
            .build()
        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        helper.writableDatabase.close()
    }

    @Test
    fun `migration 4 to 5 preserves all legacy data adds coworkers table and defaults task fields`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_migration_4_5.db"
        createV4Database(context, dbName)

        // Open with Room v5 and MIGRATION_4_5
        val db = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_4_5)
            .allowMainThreadQueries()
            .build()

        try {
            // Legacy overtime preserved
            val overtime = db.overtimeDao().getAllOvertimeSync()
            assertEquals(1, overtime.size)
            assertEquals("اضافه‌کاری قدیمی", overtime.first().description)
            assertEquals(240, overtime.first().durationMinutes)

            // Legacy shift swap preserved
            val swaps = db.shiftSwapDao().getAllSwapsSync()
            assertEquals(1, swaps.size)
            assertEquals("علی رضایی", swaps.first().coworkerName)
            assertEquals("09121112233", swaps.first().coworkerPhone)

            // Legacy note preserved
            val notes = db.noteDao().getAllNotesSync()
            assertEquals(1, notes.size)
            assertEquals("یادداشت محفوظ", notes.first().text)

            // Legacy task preserved with safe default priority and repeatRule
            val tasks = db.taskDao().getAllTasksSync()
            assertEquals(1, tasks.size)
            assertEquals("بررسی تجهیزات قدیمی", tasks.first().title)
            assertEquals("NORMAL", tasks.first().priority)
            assertEquals("NONE", tasks.first().repeatRule)

            // New coworkers table supports full CRUD
            val insertedId = db.coworkerDao().insertCoworker(
                CoworkerEntity(fullName = "مریم محمدی", phone = "09351234567", role = "سرشیفت", notes = "واحد کنترل")
            )
            assertTrue(insertedId > 0L)

            val coworkers = db.coworkerDao().getAllCoworkersSync()
            assertEquals(1, coworkers.size)
            assertEquals("مریم محمدی", coworkers.first().fullName)

            db.coworkerDao().updateCoworker(coworkers.first().copy(role = "اپراتور ارشد"))
            assertEquals("اپراتور ارشد", db.coworkerDao().getCoworkerById(insertedId)?.role)

            db.coworkerDao().deleteCoworkerById(insertedId)
            assertTrue(db.coworkerDao().getAllCoworkersSync().isEmpty())
        } finally {
            db.close()
            context.deleteDatabase(dbName)
        }
    }
}
