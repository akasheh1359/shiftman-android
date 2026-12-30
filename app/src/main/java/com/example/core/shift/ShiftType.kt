package com.example.core.shift

import androidx.compose.ui.graphics.Color

/**
 * Standard shift types and custom shift capabilities.
 */
enum class ShiftCategory(
    val titleFa: String,
    val defaultColorHex: Long,
    val defaultTextDark: Boolean = false,
    val isWork: Boolean = true
) {
    DAY("روزکار", 0xFF5F8A73, defaultTextDark = false, isWork = true),
    EVENING("عصرکار", 0xFFB08A52, defaultTextDark = false, isWork = true),
    NIGHT("شبکار", 0xFF596875, defaultTextDark = false, isWork = true),
    REST("استراحت", 0xFF8A928D, defaultTextDark = true, isWork = false);

    companion object {
        fun fromName(name: String): ShiftCategory {
            return entries.find { it.name.equals(name, ignoreCase = true) || it.titleFa == name } ?: DAY
        }
    }
}

data class ShiftType(
    val id: String,
    val title: String,
    val code: String,
    val category: ShiftCategory,
    val colorHex: Long = category.defaultColorHex,
    val startTime: String = "",
    val endTime: String = "",
    val description: String = ""
) {
    val color: Color
        get() = Color(colorHex)

    val isWork: Boolean
        get() = category.isWork

    val icon: String
        get() = when (category) {
            ShiftCategory.DAY -> "☀️"
            ShiftCategory.EVENING -> "🌇"
            ShiftCategory.NIGHT -> "🌙"
            ShiftCategory.REST -> "🏖️"
        }

    companion object {
        val DAY = ShiftType(
            id = "DAY",
            title = ShiftCategory.DAY.titleFa,
            code = "D",
            category = ShiftCategory.DAY,
            colorHex = 0xFF5F8A73,
            startTime = "07:00",
            endTime = "15:00"
        )

        val EVENING = ShiftType(
            id = "EVENING",
            title = ShiftCategory.EVENING.titleFa,
            code = "E",
            category = ShiftCategory.EVENING,
            colorHex = 0xFFB08A52,
            startTime = "15:00",
            endTime = "23:00"
        )

        val NIGHT = ShiftType(
            id = "NIGHT",
            title = ShiftCategory.NIGHT.titleFa,
            code = "N",
            category = ShiftCategory.NIGHT,
            colorHex = 0xFF596875,
            startTime = "23:00",
            endTime = "07:00"
        )

        val REST = ShiftType(
            id = "REST",
            title = ShiftCategory.REST.titleFa,
            code = "R",
            category = ShiftCategory.REST,
            colorHex = 0xFF8A928D,
            startTime = "",
            endTime = ""
        )

        val ALL_STANDARD = listOf(DAY, EVENING, NIGHT, REST)

        fun fromCode(code: String): ShiftType {
            return when (code.uppercase()) {
                "D", "DAY" -> DAY
                "E", "EVENING", "EVE" -> EVENING
                "N", "NIGHT" -> NIGHT
                "R", "REST" -> REST
                else -> DAY
            }
        }
    }
}
