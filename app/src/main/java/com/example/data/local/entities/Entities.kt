package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.core.calendar.JalaliDate
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftType

@Entity(tableName = "shift_patterns")
data class ShiftPatternEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val companyName: String,
    val shiftName: String,
    val groupCode: String = "A", // A, B, C, D
    val startYear: Int,
    val startMonth: Int,
    val startDay: Int,
    val cycleCodes: String, // comma-separated shift type codes, e.g. "DAY,DAY,EVENING,EVENING,REST,NIGHT,NIGHT,REST"
    val description: String = "",
    val colorHex: Long = 0xFF3F51B5,
    val isActive: Boolean = false
) {
    fun toDomain(): ShiftPattern {
        val cycle = cycleCodes.split(",")
            .filter { it.isNotBlank() }
            .map { ShiftType.fromCode(it.trim()) }

        return ShiftPattern(
            id = id,
            companyName = companyName,
            shiftName = shiftName,
            groupCode = groupCode,
            startDate = JalaliDate(startYear, startMonth, startDay),
            cycle = cycle,
            description = description,
            colorHex = colorHex,
            isActive = isActive
        )
    }

    companion object {
        fun fromDomain(pattern: ShiftPattern): ShiftPatternEntity {
            return ShiftPatternEntity(
                id = pattern.id,
                companyName = pattern.companyName,
                shiftName = pattern.shiftName,
                groupCode = pattern.groupCode,
                startYear = pattern.startDate.year,
                startMonth = pattern.startDate.month,
                startDay = pattern.startDate.day,
                cycleCodes = pattern.cycle.joinToString(",") { it.id },
                description = pattern.description,
                colorHex = pattern.colorHex,
                isActive = pattern.isActive
            )
        }
    }
}

@Entity(tableName = "overtime_records")
data class OvertimeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // format "YYYY-MM-DD"
    val startTime: String,
    val endTime: String,
    val durationMinutes: Int,
    val description: String = "",
    val patternId: Long = 0
)

@Entity(tableName = "leave_records")
data class LeaveEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val isHourly: Boolean,
    val startTime: String = "",
    val endTime: String = "",
    val durationMinutes: Int = 0,
    val description: String = "",
    val patternId: Long = 0
)

@Entity(tableName = "rest_records")
data class RestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val startTime: String = "",
    val endTime: String = "",
    val durationMinutes: Int = 0,
    val description: String = "",
    val patternId: Long = 0
)

@Entity(tableName = "shift_swap_records")
data class ShiftSwapEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val originalShift: String,
    val newShift: String,
    val coworkerName: String,
    val coworkerPhone: String = "",
    val description: String = "",
    val patternId: Long = 0
)

@Entity(tableName = "daily_notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
    val patternId: Long = 0
)

@Entity(tableName = "daily_overrides")
data class DailyOverrideEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // "YYYY-MM-DD"
    val shiftCode: String,
    val note: String = "",
    val patternId: Long = 0
)

@Entity(tableName = "tasks_reminders")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = "کاری", // کاری, شخصی, شیفت, عمومی
    val dueDate: String, // format "YYYY/MM/DD"
    val dueTime: String = "12:00",
    val hasReminder: Boolean = true,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val priority: String = "NORMAL", // NORMAL, HIGH, URGENT
    val repeatRule: String = "NONE" // NONE, DAILY, WEEKLY, MONTHLY
)

enum class TaskPriority(val code: String, val label: String) {
    NORMAL("NORMAL", "عادی"),
    HIGH("HIGH", "مهم"),
    URGENT("URGENT", "فوری");

    companion object {
        fun fromCode(code: String?): TaskPriority =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NORMAL
    }
}

enum class TaskRepeatRule(val code: String, val label: String) {
    NONE("NONE", "بدون تکرار"),
    DAILY("DAILY", "روزانه"),
    WEEKLY("WEEKLY", "هفتگی"),
    MONTHLY("MONTHLY", "ماهانه");

    companion object {
        fun fromCode(code: String?): TaskRepeatRule =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NONE
    }
}

@Entity(tableName = "coworkers")
data class CoworkerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val phone: String = "",
    val role: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "shift_reports")
data class ShiftReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // format "YYYY-MM-DD" e.g. "1405-06-15"
    val title: String = "گزارش شیفت",
    val colleagues: String = "",
    val eventsDescription: String = "",
    val incidentsDescription: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val patternId: Long = 0
)
