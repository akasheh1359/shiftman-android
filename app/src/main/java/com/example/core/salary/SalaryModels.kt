package com.example.core.salary

import com.example.core.calendar.toPersianDigits
import java.text.NumberFormat
import java.util.Locale

enum class SalaryCalculationMode {
    MANUAL,
    KARDEX
}

data class CustomAllowance(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val amount: Long
)

data class SalaryInput(
    val year: Int = 1405,
    val month: Int = 6,
    val mode: SalaryCalculationMode = SalaryCalculationMode.KARDEX,
    
    // Base Salary
    val baseSalary: Long = 35_000_000L,
    
    // Standard Allowances
    val housingAllowance: Long = 9_000_000L,
    val workerAllowance: Long = 14_000_000L,
    val marriageAllowance: Long = 5_000_000L,
    val childAllowance: Long = 0L,
    val otherAllowances: Long = 0L,
    val customAllowances: List<CustomAllowance> = emptyList(),
    
    // Shift Premium
    val shiftPremiumPercent: Double = 15.0, // e.g., 10%, 15%, 22.5%
    val shiftPremiumFixed: Long = 0L,
    val useShiftPremiumPercent: Boolean = true,
    
    // Work Performance
    val workDays: Int = 22,
    val workHours: Double = 176.0,
    val overtimeHours: Double = 0.0,
    val overtimeRateMultiplier: Double = 1.4,
    val customHourlyRate: Long? = null, // If null, auto baseSalary / 220
    
    val nightHours: Double = 0.0,
    val nightRateMultiplier: Double = 0.35, // 35% night extra
    
    val enableHolidayWork: Boolean = false,
    val holidayWorkHours: Double = 0.0,
    val holidayWorkMultiplier: Double = 1.4,
    
    val enableFridayWork: Boolean = false,
    val fridayWorkHours: Double = 0.0,
    val fridayWorkMultiplier: Double = 1.4,
    
    // Deductions
    val insurancePercent: Double = 7.0, // 7% standard social security
    val insuranceFixed: Long = 0L,
    val useInsurancePercent: Boolean = true,
    
    val taxPercent: Double = 0.0,
    val taxFixed: Long = 0L,
    val useTaxPercent: Boolean = true,
    
    val salaryAdvance: Long = 0L,
    val loanDeduction: Long = 0L,
    val otherDeductions: Long = 0L
)

data class SalaryResult(
    val baseSalary: Long,
    val housingAllowance: Long,
    val workerAllowance: Long,
    val marriageAllowance: Long,
    val childAllowance: Long,
    val otherAllowances: Long,
    val customAllowancesTotal: Long,
    val totalAllowances: Long,
    
    val hourlyRate: Long,
    val shiftPremiumAmount: Long,
    val overtimeAmount: Long,
    val nightWorkAmount: Long,
    val holidayWorkAmount: Long,
    val fridayWorkAmount: Long,
    
    val grossSalary: Long,
    
    val insuranceAmount: Long,
    val taxAmount: Long,
    val salaryAdvance: Long,
    val loanDeduction: Long,
    val otherDeductions: Long,
    val totalDeductions: Long,
    
    val netSalary: Long,
    
    val formulasDetail: List<String> = emptyList(),
    val extractedFromKardexInfo: String? = null
)

object SalaryFormatter {
    fun formatToman(amount: Long): String {
        val formatted = NumberFormat.getNumberInstance(Locale.US).format(amount)
        return "${formatted.toPersianDigits()} تومان"
    }

    fun formatNumber(amount: Long): String {
        val formatted = NumberFormat.getNumberInstance(Locale.US).format(amount)
        return formatted.toPersianDigits()
    }

    fun parseToman(input: String): Long {
        if (input.isBlank()) return 0L
        val clean = input.replace(",", "")
            .replace("،", "")
            .replace("تومان", "")
            .trim()
            .toEnglishDigits()
            .filter { it.isDigit() }
        return clean.toLongOrNull() ?: 0L
    }

    fun parseDouble(input: String): Double {
        if (input.isBlank()) return 0.0
        val clean = input.replace(",", "")
            .replace("،", "")
            .trim()
            .toEnglishDigits()
            .filter { it.isDigit() || it == '.' }
        return clean.toDoubleOrNull() ?: 0.0
    }

    private fun String.toEnglishDigits(): String {
        return this.map { ch ->
            when (ch) {
                '۰' -> '0'
                '۱' -> '1'
                '۲' -> '2'
                '۳' -> '3'
                '۴' -> '4'
                '۵' -> '5'
                '۶' -> '6'
                '۷' -> '7'
                '۸' -> '8'
                '۹' -> '9'
                '٠' -> '0'
                '١' -> '1'
                '٢' -> '2'
                '٣' -> '3'
                '٤' -> '4'
                '٥' -> '5'
                '٦' -> '6'
                '٧' -> '7'
                '٨' -> '8'
                '٩' -> '9'
                else -> ch
            }
        }.joinToString("")
    }
}
