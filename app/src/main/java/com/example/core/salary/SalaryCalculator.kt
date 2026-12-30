package com.example.core.salary

import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftSchedule
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import kotlin.math.roundToLong

object SalaryCalculator {

    /**
     * Pure calculation function for Salary & Wage.
     */
    fun calculate(input: SalaryInput): SalaryResult {
        val baseSalary = input.baseSalary.coerceAtLeast(0L)
        
        // 1. Allowances Calculation
        val housing = input.housingAllowance.coerceAtLeast(0L)
        val worker = input.workerAllowance.coerceAtLeast(0L)
        val marriage = input.marriageAllowance.coerceAtLeast(0L)
        val child = input.childAllowance.coerceAtLeast(0L)
        val otherAllow = input.otherAllowances.coerceAtLeast(0L)
        val customTotal = input.customAllowances.sumOf { it.amount.coerceAtLeast(0L) }
        val totalAllowances = housing + worker + marriage + child + otherAllow + customTotal

        // 2. Hourly Rate (mabna: 220 hours standard monthly labor law divisor, or user custom)
        val hourlyRate = input.customHourlyRate ?: if (baseSalary > 0) (baseSalary / 220.0).roundToLong() else 0L

        // 3. Shift Premium
        val shiftPremiumAmount = if (input.useShiftPremiumPercent) {
            (baseSalary * (input.shiftPremiumPercent / 100.0)).roundToLong()
        } else {
            input.shiftPremiumFixed.coerceAtLeast(0L)
        }

        // 4. Overtime
        val overtimeAmount = if (input.overtimeHours > 0 && hourlyRate > 0) {
            (input.overtimeHours * hourlyRate * input.overtimeRateMultiplier).roundToLong()
        } else 0L

        // 5. Night Work
        val nightWorkAmount = if (input.nightHours > 0 && hourlyRate > 0) {
            (input.nightHours * hourlyRate * input.nightRateMultiplier).roundToLong()
        } else 0L

        // 6. Holiday Work
        val holidayWorkAmount = if (input.enableHolidayWork && input.holidayWorkHours > 0 && hourlyRate > 0) {
            (input.holidayWorkHours * hourlyRate * input.holidayWorkMultiplier).roundToLong()
        } else 0L

        // 7. Friday Work
        val fridayWorkAmount = if (input.enableFridayWork && input.fridayWorkHours > 0 && hourlyRate > 0) {
            (input.fridayWorkHours * hourlyRate * input.fridayWorkMultiplier).roundToLong()
        } else 0L

        // 8. Gross Salary Total
        val grossSalary = baseSalary + totalAllowances + shiftPremiumAmount +
                overtimeAmount + nightWorkAmount + holidayWorkAmount + fridayWorkAmount

        // 9. Deductions Calculation
        val insuranceAmount = if (input.useInsurancePercent) {
            // Insurance base is usually baseSalary + workerAllowance + housingAllowance
            val insuranceBase = baseSalary + worker + housing
            (insuranceBase * (input.insurancePercent / 100.0)).roundToLong()
        } else {
            input.insuranceFixed.coerceAtLeast(0L)
        }

        val taxAmount = if (input.useTaxPercent) {
            (grossSalary * (input.taxPercent / 100.0)).roundToLong()
        } else {
            input.taxFixed.coerceAtLeast(0L)
        }

        val advance = input.salaryAdvance.coerceAtLeast(0L)
        val loan = input.loanDeduction.coerceAtLeast(0L)
        val otherDed = input.otherDeductions.coerceAtLeast(0L)

        val totalDeductions = insuranceAmount + taxAmount + advance + loan + otherDed

        // 10. Net Salary Payable
        val netSalary = (grossSalary - totalDeductions).coerceAtLeast(0L)

        // Generate Formula Explanations
        val formulas = mutableListOf<String>()
        formulas.add("نرخ ساعتی مبنا = حقوق پایه (${SalaryFormatter.formatToman(baseSalary)}) ÷ ۲۲۰ = ${SalaryFormatter.formatToman(hourlyRate)} / ساعت")
        
        if (input.useShiftPremiumPercent) {
            formulas.add("فوق‌العاده شیفت (${input.shiftPremiumPercent.toString().toPersianDigits()}٪) = ${SalaryFormatter.formatToman(baseSalary)} × ${input.shiftPremiumPercent.toString().toPersianDigits()}٪ = ${SalaryFormatter.formatToman(shiftPremiumAmount)}")
        }
        
        if (input.overtimeHours > 0) {
            formulas.add("اضافه کاری = ${input.overtimeHours.toString().toPersianDigits()} ساعت × ${SalaryFormatter.formatToman(hourlyRate)} × ضریب ${input.overtimeRateMultiplier.toString().toPersianDigits()} = ${SalaryFormatter.formatToman(overtimeAmount)}")
        }

        if (input.nightHours > 0) {
            formulas.add("فوق‌العاده شب‌کاری = ${input.nightHours.toString().toPersianDigits()} ساعت × ${SalaryFormatter.formatToman(hourlyRate)} × ضریب ${input.nightRateMultiplier.toString().toPersianDigits()} = ${SalaryFormatter.formatToman(nightWorkAmount)}")
        }

        if (input.enableHolidayWork && input.holidayWorkHours > 0) {
            formulas.add("تعطیل‌کاری = ${input.holidayWorkHours.toString().toPersianDigits()} ساعت × ${SalaryFormatter.formatToman(hourlyRate)} × ضریب ${input.holidayWorkMultiplier.toString().toPersianDigits()} = ${SalaryFormatter.formatToman(holidayWorkAmount)}")
        }

        formulas.add("حقوق ناخالص = حقوق پایه + مجموع مزایا + فوق‌العاده شیفت + اضافه کاری + شب‌کاری + تعطیل‌کاری = ${SalaryFormatter.formatToman(grossSalary)}")
        formulas.add("حقوق خالص = حقوق ناخالص (${SalaryFormatter.formatToman(grossSalary)}) − مجموع کسورات (${SalaryFormatter.formatToman(totalDeductions)}) = ${SalaryFormatter.formatToman(netSalary)}")

        return SalaryResult(
            baseSalary = baseSalary,
            housingAllowance = housing,
            workerAllowance = worker,
            marriageAllowance = marriage,
            childAllowance = child,
            otherAllowances = otherAllow,
            customAllowancesTotal = customTotal,
            totalAllowances = totalAllowances,
            hourlyRate = hourlyRate,
            shiftPremiumAmount = shiftPremiumAmount,
            overtimeAmount = overtimeAmount,
            nightWorkAmount = nightWorkAmount,
            holidayWorkAmount = holidayWorkAmount,
            fridayWorkAmount = fridayWorkAmount,
            grossSalary = grossSalary,
            insuranceAmount = insuranceAmount,
            taxAmount = taxAmount,
            salaryAdvance = advance,
            loanDeduction = loan,
            otherDeductions = otherDed,
            totalDeductions = totalDeductions,
            netSalary = netSalary,
            formulasDetail = formulas
        )
    }

    /**
     * Extracts monthly shift data from Kardex and registered entities.
     */
    fun extractKardexDataForMonth(
        year: Int,
        month: Int,
        mainShiftType: MainShiftType,
        shiftGroup: ShiftGroup,
        overtimeList: List<OvertimeEntity>,
        leavesList: List<LeaveEntity>,
        restList: List<RestEntity>
    ): KardexExtractionResult {
        val daysInMonth = JalaliDate.daysInMonth(year, month)
        
        var workDays = 0
        var dayShiftsCount = 0
        var eveningShiftsCount = 0
        var nightShiftsCount = 0
        var restDaysCount = 0
        var holidayWorkHoursTotal = 0.0
        var fridayWorkHoursTotal = 0.0
        var totalOvertimeMinutes = 0

        val monthPrefix1 = "%04d/%02d".format(year, month)
        val monthPrefix2 = "%04d-%02d".format(year, month)

        // Filter overtime for month
        val monthlyOvertimes = overtimeList.filter {
            it.date.startsWith(monthPrefix1) || it.date.startsWith(monthPrefix2)
        }
        totalOvertimeMinutes = monthlyOvertimes.sumOf { it.durationMinutes }

        // Filter leaves for month
        val monthlyLeaves = leavesList.filter {
            it.date.startsWith(monthPrefix1) || it.date.startsWith(monthPrefix2)
        }
        var leaveDaysCount = 0
        var leaveHoursTotal = 0.0
        monthlyLeaves.forEach { leave ->
            if (leave.isHourly) {
                leaveHoursTotal += (leave.durationMinutes / 60.0)
            } else {
                leaveDaysCount += 1
            }
        }

        for (day in 1..daysInMonth) {
            val date = JalaliDate(year, month, day)
            val dayStatus = ShiftSchedule.getDayStatus(date, mainShiftType, shiftGroup)

            if (dayStatus.isWorkDay) {
                workDays++
                val hoursForShift = when (dayStatus.shiftType.category) {
                    ShiftCategory.DAY -> {
                        dayShiftsCount++
                        8.0
                    }
                    ShiftCategory.EVENING -> {
                        eveningShiftsCount++
                        8.0
                    }
                    ShiftCategory.NIGHT -> {
                        nightShiftsCount++
                        8.0
                    }
                    else -> 8.0
                }

                if (dayStatus.isOfficialHoliday) {
                    holidayWorkHoursTotal += hoursForShift
                }

                if (date.dayOfWeek == 6) { // Friday in Jalali calendar (0: Sat, 6: Fri)
                    fridayWorkHoursTotal += hoursForShift
                }
            } else {
                restDaysCount++
            }
        }

        val totalWorkHours = workDays * 8.0
        val totalNightHours = nightShiftsCount * 8.0
        val totalOvertimeHours = totalOvertimeMinutes / 60.0

        val monthName = JalaliDate(year, month, 1).monthName
        val summaryInfo = "اطلاعات کاردکس ماه $monthName $year: $workDays روز کاری ($totalWorkHours ساعت)، $nightShiftsCount شیفت شب ($totalNightHours ساعت)، $totalOvertimeHours ساعت اضافه کاری ثبت‌شده."

        return KardexExtractionResult(
            year = year,
            month = month,
            workDays = workDays,
            totalWorkHours = totalWorkHours,
            nightShiftsCount = nightShiftsCount,
            nightHours = totalNightHours,
            overtimeHours = totalOvertimeHours,
            holidayWorkHours = holidayWorkHoursTotal,
            fridayWorkHours = fridayWorkHoursTotal,
            leaveDaysCount = leaveDaysCount,
            leaveHours = leaveHoursTotal,
            summaryInfo = summaryInfo
        )
    }
}

data class KardexExtractionResult(
    val year: Int,
    val month: Int,
    val workDays: Int,
    val totalWorkHours: Double,
    val nightShiftsCount: Int,
    val nightHours: Double,
    val overtimeHours: Double,
    val holidayWorkHours: Double,
    val fridayWorkHours: Double,
    val leaveDaysCount: Int,
    val leaveHours: Double,
    val summaryInfo: String
)
