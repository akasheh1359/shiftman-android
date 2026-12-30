package com.example.core.backup

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.core.calendar.JalaliDate
import com.example.data.local.entities.DailyOverrideEntity
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.data.local.entities.ShiftPatternEntity
import com.example.data.local.entities.ShiftReportEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.data.local.entities.TaskEntity
import com.example.data.repository.ShiftRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupRestoreHelper {

    /**
     * Exports full database contents into a structured JSON string.
     */
    suspend fun exportDatabaseToJson(repository: ShiftRepository): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("app", "ShiftMan")
        root.put("version", "1.0.0")
        root.put("exportTimestamp", System.currentTimeMillis())
        root.put("exportJalaliDate", JalaliDate.today().toIsoString())
        root.put("exportFormattedDate", JalaliDate.today().formatPersian(true))

        // 1. Shift Patterns
        val patterns = repository.getAllPatternsSync()
        val patternsArray = JSONArray()
        for (p in patterns) {
            val obj = JSONObject()
            obj.put("id", p.id)
            obj.put("companyName", p.companyName)
            obj.put("shiftName", p.shiftName)
            obj.put("groupCode", p.groupCode)
            obj.put("startYear", p.startYear)
            obj.put("startMonth", p.startMonth)
            obj.put("startDay", p.startDay)
            obj.put("cycleCodes", p.cycleCodes)
            obj.put("description", p.description)
            obj.put("colorHex", p.colorHex)
            obj.put("isActive", p.isActive)
            patternsArray.put(obj)
        }
        root.put("shift_patterns", patternsArray)

        // 2. Overtime
        val overtimeList = repository.getAllOvertimeSync()
        val overtimeArray = JSONArray()
        for (o in overtimeList) {
            val obj = JSONObject()
            obj.put("id", o.id)
            obj.put("date", o.date)
            obj.put("startTime", o.startTime)
            obj.put("endTime", o.endTime)
            obj.put("durationMinutes", o.durationMinutes)
            obj.put("description", o.description)
            obj.put("patternId", o.patternId)
            overtimeArray.put(obj)
        }
        root.put("overtime_records", overtimeArray)

        // 3. Leaves
        val leaveList = repository.getAllLeavesSync()
        val leaveArray = JSONArray()
        for (l in leaveList) {
            val obj = JSONObject()
            obj.put("id", l.id)
            obj.put("date", l.date)
            obj.put("isHourly", l.isHourly)
            obj.put("startTime", l.startTime)
            obj.put("endTime", l.endTime)
            obj.put("durationMinutes", l.durationMinutes)
            obj.put("description", l.description)
            obj.put("patternId", l.patternId)
            leaveArray.put(obj)
        }
        root.put("leave_records", leaveArray)

        // 4. Rest
        val restList = repository.getAllRestSync()
        val restArray = JSONArray()
        for (r in restList) {
            val obj = JSONObject()
            obj.put("id", r.id)
            obj.put("date", r.date)
            obj.put("startTime", r.startTime)
            obj.put("endTime", r.endTime)
            obj.put("durationMinutes", r.durationMinutes)
            obj.put("description", r.description)
            obj.put("patternId", r.patternId)
            restArray.put(obj)
        }
        root.put("rest_records", restArray)

        // 5. Swaps
        val swapList = repository.getAllSwapsSync()
        val swapArray = JSONArray()
        for (s in swapList) {
            val obj = JSONObject()
            obj.put("id", s.id)
            obj.put("date", s.date)
            obj.put("originalShift", s.originalShift)
            obj.put("newShift", s.newShift)
            obj.put("coworkerName", s.coworkerName)
            obj.put("coworkerPhone", s.coworkerPhone)
            obj.put("description", s.description)
            obj.put("patternId", s.patternId)
            swapArray.put(obj)
        }
        root.put("shift_swap_records", swapArray)

        // 6. Daily Notes
        val noteList = repository.getAllNotesSync()
        val noteArray = JSONArray()
        for (n in noteList) {
            val obj = JSONObject()
            obj.put("id", n.id)
            obj.put("date", n.date)
            obj.put("text", n.text)
            obj.put("createdAt", n.createdAt)
            obj.put("patternId", n.patternId)
            noteArray.put(obj)
        }
        root.put("daily_notes", noteArray)

        // 7. Daily Overrides
        val overrideList = repository.getAllOverridesSync()
        val overrideArray = JSONArray()
        for (ov in overrideList) {
            val obj = JSONObject()
            obj.put("date", ov.date)
            obj.put("shiftCode", ov.shiftCode)
            obj.put("note", ov.note)
            obj.put("patternId", ov.patternId)
            overrideArray.put(obj)
        }
        root.put("daily_overrides", overrideArray)

        // 8. Tasks & Reminders
        val taskList = repository.getAllTasksSync()
        val taskArray = JSONArray()
        for (t in taskList) {
            val obj = JSONObject()
            obj.put("id", t.id)
            obj.put("title", t.title)
            obj.put("description", t.description)
            obj.put("category", t.category)
            obj.put("dueDate", t.dueDate)
            obj.put("dueTime", t.dueTime)
            obj.put("hasReminder", t.hasReminder)
            obj.put("isCompleted", t.isCompleted)
            obj.put("createdAt", t.createdAt)
            taskArray.put(obj)
        }
        root.put("tasks_reminders", taskArray)

        // 9. Shift Reports Logbook
        val reportList = repository.getAllShiftReportsSync()
        val reportArray = JSONArray()
        for (rp in reportList) {
            val obj = JSONObject()
            obj.put("id", rp.id)
            obj.put("date", rp.date)
            obj.put("title", rp.title)
            obj.put("colleagues", rp.colleagues)
            obj.put("eventsDescription", rp.eventsDescription)
            obj.put("incidentsDescription", rp.incidentsDescription)
            obj.put("createdAt", rp.createdAt)
            obj.put("patternId", rp.patternId)
            reportArray.put(obj)
        }
        root.put("shift_reports", reportArray)

        root.toString(2)
    }

    /**
     * Writes the JSON string directly into the public Downloads directory of the phone.
     */
    suspend fun saveBackupToDownloads(context: Context, jsonString: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val today = JalaliDate.today()
            val timeStamp = SimpleDateFormat("HHmm", Locale.getDefault()).format(Date())
            val fileName = "ShiftMan_Backup_${today.year}_${String.format(Locale.US, "%02d", today.month)}_${String.format(Locale.US, "%02d", today.day)}_$timeStamp.json"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/ShiftMan")
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { stream ->
                        stream.write(jsonString.toByteArray(Charsets.UTF_8))
                        stream.flush()
                    }
                }
            }

            // Also write an extra physical copy in public / app external storage so auto-restore can scan it
            val publicDownloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (publicDownloadsDir.exists() || publicDownloadsDir.mkdirs()) {
                val shiftManFolder = File(publicDownloadsDir, "ShiftMan")
                if (!shiftManFolder.exists()) shiftManFolder.mkdirs()
                val targetFile = File(shiftManFolder, fileName)
                FileOutputStream(targetFile).use { fos ->
                    fos.write(jsonString.toByteArray(Charsets.UTF_8))
                }
                val rootTarget = File(publicDownloadsDir, fileName)
                FileOutputStream(rootTarget).use { fos ->
                    fos.write(jsonString.toByteArray(Charsets.UTF_8))
                }
            }

            // Fallback app external files
            val appDownloadDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            if (appDownloadDir != null) {
                val appTarget = File(appDownloadDir, fileName)
                FileOutputStream(appTarget).use { fos ->
                    fos.write(jsonString.toByteArray(Charsets.UTF_8))
                }
            }

            Result.success(fileName)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Scans phone downloads directories to find the latest ShiftMan backup file.
     * Returns Pair(fileName, jsonContent) or null.
     */
    suspend fun findLatestBackupFile(context: Context): Pair<String, String>? = withContext(Dispatchers.IO) {
        try {
            val candidateFiles = mutableListOf<File>()

            val publicDownloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (publicDownloads.exists()) {
                publicDownloads.listFiles()?.filter {
                    it.isFile && it.name.startsWith("ShiftMan_Backup", ignoreCase = true) && it.name.endsWith(".json", ignoreCase = true)
                }?.let { candidateFiles.addAll(it) }

                val shiftManFolder = File(publicDownloads, "ShiftMan")
                if (shiftManFolder.exists()) {
                    shiftManFolder.listFiles()?.filter {
                        it.isFile && it.name.endsWith(".json", ignoreCase = true)
                    }?.let { candidateFiles.addAll(it) }
                }
            }

            val appDownloadDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            if (appDownloadDir?.exists() == true) {
                appDownloadDir.listFiles()?.filter {
                    it.isFile && it.name.startsWith("ShiftMan_Backup", ignoreCase = true) && it.name.endsWith(".json", ignoreCase = true)
                }?.let { candidateFiles.addAll(it) }
            }

            if (candidateFiles.isEmpty()) return@withContext null

            // Get most recently modified
            val latestFile = candidateFiles.maxByOrNull { it.lastModified() } ?: return@withContext null
            val content = latestFile.readText(Charsets.UTF_8)
            Pair(latestFile.name, content)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Restores all tables and settings from the provided JSON string.
     * Returns the total count of items restored.
     */
    suspend fun restoreDatabaseFromJson(repository: ShiftRepository, jsonString: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(jsonString)
            var totalRestored = 0

            // 1. Shift Patterns
            if (root.has("shift_patterns")) {
                val patternsArray = root.getJSONArray("shift_patterns")
                if (patternsArray.length() > 0) {
                    repository.deleteAllPatternsSync()
                    var activeIdToSet: Long = 0L
                    for (i in 0 until patternsArray.length()) {
                        val obj = patternsArray.getJSONObject(i)
                        val entity = ShiftPatternEntity(
                            id = 0, // auto-generate
                            companyName = obj.optString("companyName", "شیفت من"),
                            shiftName = obj.optString("shiftName", "شیفت کاری"),
                            groupCode = obj.optString("groupCode", "A"),
                            startYear = obj.optInt("startYear", 1403),
                            startMonth = obj.optInt("startMonth", 1),
                            startDay = obj.optInt("startDay", 1),
                            cycleCodes = obj.optString("cycleCodes", "DAY,REST"),
                            description = obj.optString("description", ""),
                            colorHex = obj.optLong("colorHex", 0xFF3F51B5),
                            isActive = obj.optBoolean("isActive", false)
                        )
                        val insertedId = repository.insertPatternEntitySync(entity)
                        if (entity.isActive || (activeIdToSet == 0L && i == 0)) {
                            activeIdToSet = insertedId
                        }
                        totalRestored++
                    }
                    if (activeIdToSet > 0) {
                        repository.setActivePattern(activeIdToSet)
                    }
                }
            }

            // 2. Overtime
            if (root.has("overtime_records")) {
                val array = root.getJSONArray("overtime_records")
                val list = mutableListOf<OvertimeEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        OvertimeEntity(
                            id = 0,
                            date = obj.getString("date"),
                            startTime = obj.optString("startTime", "16:00"),
                            endTime = obj.optString("endTime", "20:00"),
                            durationMinutes = obj.optInt("durationMinutes", 240),
                            description = obj.optString("description", ""),
                            patternId = obj.optLong("patternId", 0L)
                        )
                    )
                    totalRestored++
                }
                repository.replaceAllOvertimeSync(list)
            }

            // 3. Leaves
            if (root.has("leave_records")) {
                val array = root.getJSONArray("leave_records")
                val list = mutableListOf<LeaveEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        LeaveEntity(
                            id = 0,
                            date = obj.getString("date"),
                            isHourly = obj.optBoolean("isHourly", false),
                            startTime = obj.optString("startTime", ""),
                            endTime = obj.optString("endTime", ""),
                            durationMinutes = obj.optInt("durationMinutes", 480),
                            description = obj.optString("description", ""),
                            patternId = obj.optLong("patternId", 0L)
                        )
                    )
                    totalRestored++
                }
                repository.replaceAllLeavesSync(list)
            }

            // 4. Rest
            if (root.has("rest_records")) {
                val array = root.getJSONArray("rest_records")
                val list = mutableListOf<RestEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        RestEntity(
                            id = 0,
                            date = obj.getString("date"),
                            startTime = obj.optString("startTime", ""),
                            endTime = obj.optString("endTime", ""),
                            durationMinutes = obj.optInt("durationMinutes", 0),
                            description = obj.optString("description", ""),
                            patternId = obj.optLong("patternId", 0L)
                        )
                    )
                    totalRestored++
                }
                repository.replaceAllRestSync(list)
            }

            // 5. Swaps
            if (root.has("shift_swap_records")) {
                val array = root.getJSONArray("shift_swap_records")
                val list = mutableListOf<ShiftSwapEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        ShiftSwapEntity(
                            id = 0,
                            date = obj.getString("date"),
                            originalShift = obj.optString("originalShift", "روزکار"),
                            newShift = obj.optString("newShift", "شبکار"),
                            coworkerName = obj.optString("coworkerName", ""),
                            coworkerPhone = obj.optString("coworkerPhone", ""),
                            description = obj.optString("description", ""),
                            patternId = obj.optLong("patternId", 0L)
                        )
                    )
                    totalRestored++
                }
                repository.replaceAllSwapsSync(list)
            }

            // 6. Notes
            if (root.has("daily_notes")) {
                val array = root.getJSONArray("daily_notes")
                val list = mutableListOf<NoteEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        NoteEntity(
                            id = 0,
                            date = obj.getString("date"),
                            text = obj.optString("text", ""),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            patternId = obj.optLong("patternId", 0L)
                        )
                    )
                    totalRestored++
                }
                repository.replaceAllNotesSync(list)
            }

            // 7. Overrides
            if (root.has("daily_overrides")) {
                val array = root.getJSONArray("daily_overrides")
                val list = mutableListOf<DailyOverrideEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        DailyOverrideEntity(
                            date = obj.getString("date"),
                            shiftCode = obj.optString("shiftCode", "D"),
                            note = obj.optString("note", ""),
                            patternId = obj.optLong("patternId", 0L)
                        )
                    )
                    totalRestored++
                }
                repository.replaceAllOverridesSync(list)
            }

            // 8. Tasks
            if (root.has("tasks_reminders")) {
                val array = root.getJSONArray("tasks_reminders")
                val list = mutableListOf<TaskEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        TaskEntity(
                            id = 0,
                            title = obj.getString("title"),
                            description = obj.optString("description", ""),
                            category = obj.optString("category", "کاری"),
                            dueDate = obj.optString("dueDate", JalaliDate.today().toIsoString()),
                            dueTime = obj.optString("dueTime", "12:00"),
                            hasReminder = obj.optBoolean("hasReminder", true),
                            isCompleted = obj.optBoolean("isCompleted", false),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                    totalRestored++
                }
                repository.replaceAllTasksSync(list)
            }

            // 9. Shift Reports
            if (root.has("shift_reports")) {
                val array = root.getJSONArray("shift_reports")
                val list = mutableListOf<ShiftReportEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        ShiftReportEntity(
                            id = 0,
                            date = obj.getString("date"),
                            title = obj.optString("title", "گزارش شیفت"),
                            colleagues = obj.optString("colleagues", ""),
                            eventsDescription = obj.optString("eventsDescription", ""),
                            incidentsDescription = obj.optString("incidentsDescription", ""),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            patternId = obj.optLong("patternId", 0L)
                        )
                    )
                    totalRestored++
                }
                repository.deleteAllShiftReportsSync()
                repository.insertAllShiftReportsSync(list)
            }

            Result.success(totalRestored)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    data class BackupSummary(
        val appName: String,
        val version: String,
        val exportTimestamp: Long,
        val exportJalaliDate: String,
        val exportFormattedDate: String,
        val patternsCount: Int,
        val overtimeCount: Int,
        val leavesCount: Int,
        val restCount: Int,
        val swapsCount: Int,
        val notesCount: Int,
        val overridesCount: Int,
        val tasksCount: Int,
        val reportsCount: Int
    ) {
        val totalItems: Int
            get() = patternsCount + overtimeCount + leavesCount + restCount +
                swapsCount + notesCount + overridesCount + tasksCount + reportsCount
    }

    /**
     * Validates a backup JSON string and returns a human-readable summary of its contents
     * without modifying the database.
     */
    fun parseBackupSummary(jsonString: String): Result<BackupSummary> {
        return try {
            if (jsonString.isBlank()) {
                return Result.failure(Exception("محتوای فایل پشتیبان خالی است."))
            }
            val root = JSONObject(jsonString)
            fun countArray(key: String): Int = if (root.has(key)) root.optJSONArray(key)?.length() ?: 0 else 0
            val recognizedKeys = listOf(
                "shift_patterns",
                "overtime_records",
                "leave_records",
                "rest_records",
                "shift_swap_records",
                "daily_notes",
                "daily_overrides",
                "tasks_reminders",
                "shift_reports"
            )
            if (recognizedKeys.none { root.has(it) }) {
                return Result.failure(Exception("ساختار فایل با قالب پشتیبان شیفت‌نگار سازگار نیست."))
            }
            val summary = BackupSummary(
                appName = root.optString("app", "ShiftMan"),
                version = root.optString("version", "1.0.0"),
                exportTimestamp = root.optLong("exportTimestamp", 0L),
                exportJalaliDate = root.optString("exportJalaliDate", ""),
                exportFormattedDate = root.optString("exportFormattedDate", ""),
                patternsCount = countArray("shift_patterns"),
                overtimeCount = countArray("overtime_records"),
                leavesCount = countArray("leave_records"),
                restCount = countArray("rest_records"),
                swapsCount = countArray("shift_swap_records"),
                notesCount = countArray("daily_notes"),
                overridesCount = countArray("daily_overrides"),
                tasksCount = countArray("tasks_reminders"),
                reportsCount = countArray("shift_reports")
            )
            Result.success(summary)
        } catch (e: Exception) {
            Result.failure(Exception("فایل انتخاب‌شده JSON معتبر نیست."))
        }
    }

    /**
     * Generates a timestamped default filename matching the existing ShiftMan convention.
     */
    fun generateDefaultBackupFileName(): String {
        val today = JalaliDate.today()
        val timeStamp = SimpleDateFormat("HHmm", Locale.getDefault()).format(Date())
        return "ShiftMan_Backup_${today.year}_${String.format(Locale.US, "%02d", today.month)}_${String.format(Locale.US, "%02d", today.day)}_$timeStamp.json"
    }

    /**
     * Writes the exact JSON backup string to a user-selected SAF document [Uri].
     */
    suspend fun saveBackupToUri(
        context: Context,
        uri: Uri,
        jsonString: String,
        displayName: String = generateDefaultBackupFileName()
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val stream = context.contentResolver.openOutputStream(uri)
                ?: return@withContext Result.failure(Exception("امکان نوشتن در مسیر انتخاب‌شده وجود ندارد."))
            stream.use {
                it.write(jsonString.toByteArray(Charsets.UTF_8))
                it.flush()
            }
            Result.success(displayName)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    private const val PREFS_BACKUP_STATUS = "shift_man_backup_status"
    private const val KEY_LAST_BACKUP_TIMESTAMP = "last_backup_timestamp"
    private const val KEY_LAST_BACKUP_FILE_NAME = "last_backup_file_name"
    private const val KEY_LAST_BACKUP_LOCATION = "last_backup_location"
    private const val KEY_LAST_BACKUP_COUNT = "last_backup_count"

    data class LastBackupMeta(
        val timestampMillis: Long,
        val fileName: String,
        val locationLabel: String,
        val itemCount: Int
    ) {
        val hasBackup: Boolean get() = timestampMillis > 0L && fileName.isNotBlank()
    }

    fun recordLastBackup(
        context: Context,
        fileName: String,
        locationLabel: String,
        itemCount: Int
    ) {
        context.getSharedPreferences(PREFS_BACKUP_STATUS, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_BACKUP_TIMESTAMP, System.currentTimeMillis())
            .putString(KEY_LAST_BACKUP_FILE_NAME, fileName)
            .putString(KEY_LAST_BACKUP_LOCATION, locationLabel)
            .putInt(KEY_LAST_BACKUP_COUNT, itemCount)
            .apply()
    }

    fun getLastBackupMeta(context: Context): LastBackupMeta {
        val prefs = context.getSharedPreferences(PREFS_BACKUP_STATUS, Context.MODE_PRIVATE)
        return LastBackupMeta(
            timestampMillis = prefs.getLong(KEY_LAST_BACKUP_TIMESTAMP, 0L),
            fileName = prefs.getString(KEY_LAST_BACKUP_FILE_NAME, "") ?: "",
            locationLabel = prefs.getString(KEY_LAST_BACKUP_LOCATION, "Downloads / ShiftMan") ?: "Downloads / ShiftMan",
            itemCount = prefs.getInt(KEY_LAST_BACKUP_COUNT, 0)
        )
    }
}

