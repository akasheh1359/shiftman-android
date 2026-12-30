package com.example.core.shift

import com.example.core.calendar.JalaliDate

/**
 * Model representing a shift pattern with company name, pattern name,
 * group code (A, B, C, D), cycle definition, and start date.
 */
data class ShiftPattern(
    val id: Long = 0,
    val companyName: String,
    val shiftName: String,
    val groupCode: String = "A", // A, B, C, D
    val startDate: JalaliDate,
    val cycle: List<ShiftType>,
    val description: String = "",
    val colorHex: Long = 0xFF3F51B5,
    val isActive: Boolean = false
) {
    val cycleLength: Int
        get() = cycle.size

    val summaryText: String
        get() {
            if (cycle.isEmpty()) return "بدون چرخه"
            // Summarize consecutive blocks, e.g. 2 روزکار، 2 عصرکار، 1 استراحت...
            val blocks = mutableListOf<String>()
            var currentType: ShiftType? = null
            var count = 0
            for (type in cycle) {
                if (type == currentType) {
                    count++
                } else {
                    if (currentType != null) {
                        blocks.add("$count ${currentType.title}")
                    }
                    currentType = type
                    count = 1
                }
            }
            if (currentType != null) {
                blocks.add("$count ${currentType.title}")
            }
            return blocks.joinToString("، ")
        }
}
