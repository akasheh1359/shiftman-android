package com.example.core.salary

import android.content.Context
import android.content.SharedPreferences
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import org.json.JSONArray
import org.json.JSONObject

class SalaryPreferences private constructor(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "my_shift_salary_preferences"
        
        private const val KEY_BASE_SALARY = "base_salary"
        private const val KEY_HOUSING_ALLOWANCE = "housing_allowance"
        private const val KEY_WORKER_ALLOWANCE = "worker_allowance"
        private const val KEY_MARRIAGE_ALLOWANCE = "marriage_allowance"
        private const val KEY_CHILD_ALLOWANCE = "child_allowance"
        private const val KEY_OTHER_ALLOWANCES = "other_allowances"
        private const val KEY_SHIFT_PREMIUM_PERCENT = "shift_premium_percent"
        private const val KEY_SHIFT_PREMIUM_FIXED = "shift_premium_fixed"
        private const val KEY_USE_SHIFT_PREMIUM_PERCENT = "use_shift_premium_percent"
        private const val KEY_INSURANCE_PERCENT = "insurance_percent"
        private const val KEY_TAX_PERCENT = "tax_percent"
        private const val KEY_OVERTIME_MULTIPLIER = "overtime_multiplier"
        private const val KEY_NIGHT_MULTIPLIER = "night_multiplier"
        
        private const val KEY_SAVED_RECORDS = "saved_monthly_salary_records_json"

        @Volatile
        private var instance: SalaryPreferences? = null

        fun getInstance(context: Context): SalaryPreferences {
            return instance ?: synchronized(this) {
                instance ?: SalaryPreferences(context.applicationContext).also { instance = it }
            }
        }
    }

    // Default Salary Settings
    fun getSavedBaseSalary(): Long = prefs.getLong(KEY_BASE_SALARY, 35_000_000L)
    fun setSavedBaseSalary(value: Long) = prefs.edit().putLong(KEY_BASE_SALARY, value).apply()

    fun getSavedHousingAllowance(): Long = prefs.getLong(KEY_HOUSING_ALLOWANCE, 9_000_000L)
    fun setSavedHousingAllowance(value: Long) = prefs.edit().putLong(KEY_HOUSING_ALLOWANCE, value).apply()

    fun getSavedWorkerAllowance(): Long = prefs.getLong(KEY_WORKER_ALLOWANCE, 14_000_000L)
    fun setSavedWorkerAllowance(value: Long) = prefs.edit().putLong(KEY_WORKER_ALLOWANCE, value).apply()

    fun getSavedMarriageAllowance(): Long = prefs.getLong(KEY_MARRIAGE_ALLOWANCE, 5_000_000L)
    fun setSavedMarriageAllowance(value: Long) = prefs.edit().putLong(KEY_MARRIAGE_ALLOWANCE, value).apply()

    fun getSavedChildAllowance(): Long = prefs.getLong(KEY_CHILD_ALLOWANCE, 0L)
    fun setSavedChildAllowance(value: Long) = prefs.edit().putLong(KEY_CHILD_ALLOWANCE, value).apply()

    fun getSavedOtherAllowances(): Long = prefs.getLong(KEY_OTHER_ALLOWANCES, 0L)
    fun setSavedOtherAllowances(value: Long) = prefs.edit().putLong(KEY_OTHER_ALLOWANCES, value).apply()

    fun getSavedShiftPremiumPercent(): Double = prefs.getFloat(KEY_SHIFT_PREMIUM_PERCENT, 15.0f).toDouble()
    fun setSavedShiftPremiumPercent(value: Double) = prefs.edit().putFloat(KEY_SHIFT_PREMIUM_PERCENT, value.toFloat()).apply()

    fun getSavedInsurancePercent(): Double = prefs.getFloat(KEY_INSURANCE_PERCENT, 7.0f).toDouble()
    fun setSavedInsurancePercent(value: Double) = prefs.edit().putFloat(KEY_INSURANCE_PERCENT, value.toFloat()).apply()

    fun getSavedTaxPercent(): Double = prefs.getFloat(KEY_TAX_PERCENT, 0.0f).toDouble()
    fun setSavedTaxPercent(value: Double) = prefs.edit().putFloat(KEY_TAX_PERCENT, value.toFloat()).apply()

    fun saveSalarySettings(input: SalaryInput) {
        prefs.edit()
            .putLong(KEY_BASE_SALARY, input.baseSalary)
            .putLong(KEY_HOUSING_ALLOWANCE, input.housingAllowance)
            .putLong(KEY_WORKER_ALLOWANCE, input.workerAllowance)
            .putLong(KEY_MARRIAGE_ALLOWANCE, input.marriageAllowance)
            .putLong(KEY_CHILD_ALLOWANCE, input.childAllowance)
            .putLong(KEY_OTHER_ALLOWANCES, input.otherAllowances)
            .putFloat(KEY_SHIFT_PREMIUM_PERCENT, input.shiftPremiumPercent.toFloat())
            .putFloat(KEY_INSURANCE_PERCENT, input.insurancePercent.toFloat())
            .putFloat(KEY_TAX_PERCENT, input.taxPercent.toFloat())
            .apply()
    }

    // Monthly Calculation Saved History
    fun getSavedMonthlyRecords(): List<SavedSalaryMonthlyRecord> {
        val jsonStr = prefs.getString(KEY_SAVED_RECORDS, null) ?: return emptyList()
        return try {
            val jsonArray = JSONArray(jsonStr)
            val list = mutableListOf<SavedSalaryMonthlyRecord>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    SavedSalaryMonthlyRecord(
                        id = obj.getString("id"),
                        monthTitle = obj.getString("monthTitle"),
                        year = obj.getInt("year"),
                        month = obj.getInt("month"),
                        netSalary = obj.getLong("netSalary"),
                        grossSalary = obj.getLong("grossSalary"),
                        totalDeductions = obj.getLong("totalDeductions"),
                        savedAtFormatted = obj.getString("savedAtFormatted")
                    )
                )
            }
            list.sortedByDescending { it.year * 100 + it.month }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveMonthlyRecord(year: Int, month: Int, result: SalaryResult) {
        val monthName = JalaliDate(year, month, 1).monthName
        val monthTitle = "$monthName $year"
        val existing = getSavedMonthlyRecords().toMutableList()
        
        // Remove existing record for same month if present
        existing.removeAll { it.year == year && it.month == month }
        
        val record = SavedSalaryMonthlyRecord(
            id = "$year-$month",
            monthTitle = monthTitle,
            year = year,
            month = month,
            netSalary = result.netSalary,
            grossSalary = result.grossSalary,
            totalDeductions = result.totalDeductions,
            savedAtFormatted = JalaliDate.today().formatPersian(true)
        )
        
        existing.add(0, record)
        
        val jsonArray = JSONArray()
        existing.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("monthTitle", item.monthTitle)
            obj.put("year", item.year)
            obj.put("month", item.month)
            obj.put("netSalary", item.netSalary)
            obj.put("grossSalary", item.grossSalary)
            obj.put("totalDeductions", item.totalDeductions)
            obj.put("savedAtFormatted", item.savedAtFormatted)
            jsonArray.put(obj)
        }
        
        prefs.edit().putString(KEY_SAVED_RECORDS, jsonArray.toString()).apply()
    }

    fun deleteMonthlyRecord(year: Int, month: Int) {
        val existing = getSavedMonthlyRecords().toMutableList()
        existing.removeAll { it.year == year && it.month == month }
        
        val jsonArray = JSONArray()
        existing.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("monthTitle", item.monthTitle)
            obj.put("year", item.year)
            obj.put("month", item.month)
            obj.put("netSalary", item.netSalary)
            obj.put("grossSalary", item.grossSalary)
            obj.put("totalDeductions", item.totalDeductions)
            obj.put("savedAtFormatted", item.savedAtFormatted)
            jsonArray.put(obj)
        }
        
        prefs.edit().putString(KEY_SAVED_RECORDS, jsonArray.toString()).apply()
    }
}

data class SavedSalaryMonthlyRecord(
    val id: String,
    val monthTitle: String,
    val year: Int,
    val month: Int,
    val netSalary: Long,
    val grossSalary: Long,
    val totalDeductions: Long,
    val savedAtFormatted: String
)
