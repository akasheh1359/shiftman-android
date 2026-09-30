package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.isAppInDarkTheme
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.export.SalaryPdfExportHelper
import com.example.core.licensing.LicenseManager
import kotlinx.coroutines.launch
import com.example.core.salary.CustomAllowance
import com.example.core.salary.KardexExtractionResult
import com.example.core.salary.SalaryCalculationMode
import com.example.core.salary.SalaryCalculator
import com.example.core.salary.SalaryFormatter
import com.example.core.salary.SalaryInput
import com.example.core.salary.SalaryPreferences
import com.example.core.salary.SalaryResult
import com.example.core.salary.SavedSalaryMonthlyRecord
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftGroup
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity

@Composable
fun SalaryCalculatorCardView(
    currentMainType: MainShiftType,
    currentGroup: ShiftGroup,
    overtimeList: List<OvertimeEntity>,
    leavesList: List<LeaveEntity>,
    restList: List<RestEntity>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val salaryPrefs = remember { SalaryPreferences.getInstance(context) }

    // Date & Mode State
    val today = remember { JalaliDate.today() }
    var selectedYear by remember { mutableIntStateOf(today.year) }
    var selectedMonth by remember { mutableIntStateOf(today.month) }
    var mode by remember { mutableStateOf(SalaryCalculationMode.KARDEX) }

    // Salary Input States (Initialized from preferences)
    var baseSalaryText by remember { mutableStateOf(SalaryFormatter.formatNumber(salaryPrefs.getSavedBaseSalary())) }
    var housingAllowanceText by remember { mutableStateOf(SalaryFormatter.formatNumber(salaryPrefs.getSavedHousingAllowance())) }
    var workerAllowanceText by remember { mutableStateOf(SalaryFormatter.formatNumber(salaryPrefs.getSavedWorkerAllowance())) }
    var marriageAllowanceText by remember { mutableStateOf(SalaryFormatter.formatNumber(salaryPrefs.getSavedMarriageAllowance())) }
    var childAllowanceText by remember { mutableStateOf(SalaryFormatter.formatNumber(salaryPrefs.getSavedChildAllowance())) }
    var otherAllowancesText by remember { mutableStateOf(SalaryFormatter.formatNumber(salaryPrefs.getSavedOtherAllowances())) }

    // Shift Premium
    var shiftPremiumPercent by remember { mutableDoubleStateOf(salaryPrefs.getSavedShiftPremiumPercent()) }
    var shiftPremiumFixedText by remember { mutableStateOf("0") }
    var useShiftPremiumPercent by remember { mutableStateOf(true) }

    // Variable Performance (Work hours, overtime, night)
    var overtimeHoursText by remember { mutableStateOf("0") }
    var nightHoursText by remember { mutableStateOf("0") }
    var enableHolidayWork by remember { mutableStateOf(false) }
    var holidayWorkHoursText by remember { mutableStateOf("0") }
    var enableFridayWork by remember { mutableStateOf(false) }
    var fridayWorkHoursText by remember { mutableStateOf("0") }

    // Deductions
    var insurancePercentText by remember { mutableStateOf(salaryPrefs.getSavedInsurancePercent().toInt().toString()) }
    var taxPercentText by remember { mutableStateOf(salaryPrefs.getSavedTaxPercent().toInt().toString()) }
    var salaryAdvanceText by remember { mutableStateOf("0") }
    var loanDeductionText by remember { mutableStateOf("0") }
    var otherDeductionsText by remember { mutableStateOf("0") }

    // Custom Allowances
    val customAllowances = remember { mutableStateListOf<CustomAllowance>() }

    // Dialogs & UI Toggles
    var showDetailsDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showAddCustomAllowanceDialog by remember { mutableStateOf(false) }
    var showPurchaseDialog by remember { mutableStateOf(false) }
    var isExpandedAllowances by remember { mutableStateOf(true) }
    var isExpandedPerformance by remember { mutableStateOf(true) }
    var isExpandedDeductions by remember { mutableStateOf(true) }
    var isExpandedHistory by remember { mutableStateOf(false) }

    // Saved Records History
    var savedRecords by remember { mutableStateOf(salaryPrefs.getSavedMonthlyRecords()) }

    // Kardex Extraction Result
    var kardexResult by remember {
        mutableStateOf<KardexExtractionResult?>(null)
    }

    // Auto extract from Kardex when month/year changes or mode == KARDEX
    LaunchedEffect(selectedYear, selectedMonth, currentMainType, currentGroup, overtimeList, leavesList, restList, mode) {
        if (mode == SalaryCalculationMode.KARDEX) {
            val extracted = SalaryCalculator.extractKardexDataForMonth(
                year = selectedYear,
                month = selectedMonth,
                mainShiftType = currentMainType,
                shiftGroup = currentGroup,
                overtimeList = overtimeList,
                leavesList = leavesList,
                restList = restList
            )
            kardexResult = extracted
            overtimeHoursText = if (extracted.overtimeHours > 0) "%.1f".format(extracted.overtimeHours).toPersianDigits() else "0"
            nightHoursText = if (extracted.nightHours > 0) "%.0f".format(extracted.nightHours).toPersianDigits() else "0"
            if (extracted.holidayWorkHours > 0) {
                enableHolidayWork = true
                holidayWorkHoursText = "%.0f".format(extracted.holidayWorkHours).toPersianDigits()
            }
            if (extracted.fridayWorkHours > 0) {
                enableFridayWork = true
                fridayWorkHoursText = "%.0f".format(extracted.fridayWorkHours).toPersianDigits()
            }
        } else {
            kardexResult = null
        }
    }

    // Build Current Input & Result
    val currentInput by remember(
        selectedYear, selectedMonth, mode, baseSalaryText, housingAllowanceText, workerAllowanceText,
        marriageAllowanceText, childAllowanceText, otherAllowancesText, shiftPremiumPercent,
        shiftPremiumFixedText, useShiftPremiumPercent, overtimeHoursText, nightHoursText,
        enableHolidayWork, holidayWorkHoursText, enableFridayWork, fridayWorkHoursText,
        insurancePercentText, taxPercentText, salaryAdvanceText, loanDeductionText, otherDeductionsText,
        customAllowances.toList()
    ) {
        derivedStateOf {
            SalaryInput(
                year = selectedYear,
                month = selectedMonth,
                mode = mode,
                baseSalary = SalaryFormatter.parseToman(baseSalaryText),
                housingAllowance = SalaryFormatter.parseToman(housingAllowanceText),
                workerAllowance = SalaryFormatter.parseToman(workerAllowanceText),
                marriageAllowance = SalaryFormatter.parseToman(marriageAllowanceText),
                childAllowance = SalaryFormatter.parseToman(childAllowanceText),
                otherAllowances = SalaryFormatter.parseToman(otherAllowancesText),
                customAllowances = customAllowances.toList(),
                shiftPremiumPercent = shiftPremiumPercent,
                shiftPremiumFixed = SalaryFormatter.parseToman(shiftPremiumFixedText),
                useShiftPremiumPercent = useShiftPremiumPercent,
                workDays = kardexResult?.workDays ?: 22,
                workHours = kardexResult?.totalWorkHours ?: 176.0,
                overtimeHours = SalaryFormatter.parseDouble(overtimeHoursText),
                nightHours = SalaryFormatter.parseDouble(nightHoursText),
                enableHolidayWork = enableHolidayWork,
                holidayWorkHours = SalaryFormatter.parseDouble(holidayWorkHoursText),
                enableFridayWork = enableFridayWork,
                fridayWorkHours = SalaryFormatter.parseDouble(fridayWorkHoursText),
                insurancePercent = SalaryFormatter.parseDouble(insurancePercentText),
                useInsurancePercent = true,
                taxPercent = SalaryFormatter.parseDouble(taxPercentText),
                useTaxPercent = true,
                salaryAdvance = SalaryFormatter.parseToman(salaryAdvanceText),
                loanDeduction = SalaryFormatter.parseToman(loanDeductionText),
                otherDeductions = SalaryFormatter.parseToman(otherDeductionsText)
            )
        }
    }

    val currentResult by remember(currentInput) {
        derivedStateOf {
            SalaryCalculator.calculate(currentInput)
        }
    }

    if (showPurchaseDialog) {
        PurchaseDialog(
            onDismissRequest = { showPurchaseDialog = false },
            onPurchaseSuccess = {
                Toast.makeText(context, "ارتقا با موفقیت انجام شد. دسترسی به نسخه کامل فعال گردید.", Toast.LENGTH_SHORT).show()
            }
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("salary_calculator_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Header Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "💰 محاسبه حقوق و دستمزد ماهانه",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "محاسبه دقیق حقوق پایه، مزایا، اضافه کاری و کسورات بر اساس قانون کار و کاردکس",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Month and Calculation Mode Row
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Month Selector Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ماه مورد نظر:",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MonthDropdownPicker(
                                selectedYear = selectedYear,
                                selectedMonth = selectedMonth,
                                onMonthSelected = { y, m ->
                                    selectedYear = y
                                    selectedMonth = m
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Mode Selector Switcher
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = if (mode == SalaryCalculationMode.KARDEX) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { mode = SalaryCalculationMode.KARDEX }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = null,
                                    tint = if (mode == SalaryCalculationMode.KARDEX) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "استخراج از کاردکس",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (mode == SalaryCalculationMode.KARDEX) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Surface(
                            color = if (mode == SalaryCalculationMode.MANUAL) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { mode = SalaryCalculationMode.MANUAL }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Calculate,
                                    contentDescription = null,
                                    tint = if (mode == SalaryCalculationMode.MANUAL) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ورود دستی اطلاعات",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (mode == SalaryCalculationMode.MANUAL) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Kardex Info Banner
                    if (mode == SalaryCalculationMode.KARDEX && kardexResult != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF10B981).copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = kardexResult!!.summaryInfo,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // =========================================================================
            // Section 1: Base Salary & Standard Allowances
            // =========================================================================
            ExpandableSectionHeader(
                title = "۱. حقوق پایه و مزایای قانونی",
                isExpanded = isExpandedAllowances,
                onToggle = { isExpandedAllowances = !isExpandedAllowances }
            )

            AnimatedVisibility(
                visible = isExpandedAllowances,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    SalaryCurrencyInputField(
                        label = "حقوق پایه ماهانه",
                        value = baseSalaryText,
                        onValueChange = {
                            baseSalaryText = it
                            salaryPrefs.setSavedBaseSalary(SalaryFormatter.parseToman(it))
                        },
                        hint = "مثال: ۳۵,۰۰۰,۰۰۰ تومان"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SalaryCurrencyInputField(
                            label = "حق مسکن",
                            value = housingAllowanceText,
                            onValueChange = {
                                housingAllowanceText = it
                                salaryPrefs.setSavedHousingAllowance(SalaryFormatter.parseToman(it))
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SalaryCurrencyInputField(
                            label = "بن کارگری",
                            value = workerAllowanceText,
                            onValueChange = {
                                workerAllowanceText = it
                                salaryPrefs.setSavedWorkerAllowance(SalaryFormatter.parseToman(it))
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SalaryCurrencyInputField(
                            label = "حق تأهل",
                            value = marriageAllowanceText,
                            onValueChange = {
                                marriageAllowanceText = it
                                salaryPrefs.setSavedMarriageAllowance(SalaryFormatter.parseToman(it))
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SalaryCurrencyInputField(
                            label = "حق اولاد",
                            value = childAllowanceText,
                            onValueChange = {
                                childAllowanceText = it
                                salaryPrefs.setSavedChildAllowance(SalaryFormatter.parseToman(it))
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    SalaryCurrencyInputField(
                        label = "سایر مزایای ثابت",
                        value = otherAllowancesText,
                        onValueChange = {
                            otherAllowancesText = it
                            salaryPrefs.setSavedOtherAllowances(SalaryFormatter.parseToman(it))
                        }
                    )

                    // Custom Addable Allowances
                    if (customAllowances.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "مزایای اختصاصی افزوده‌شده:",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        customAllowances.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("• ${item.title}:", style = MaterialTheme.typography.bodySmall)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        SalaryFormatter.formatToman(item.amount),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { customAllowances.remove(item) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "حذف",
                                            tint = Color.Red,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    TextButton(
                        onClick = { showAddCustomAllowanceDialog = true },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("افزودن مزایای اختصاصی جدید", fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // =========================================================================
            // Section 2: Shift Premium & Performance Hours
            // =========================================================================
            ExpandableSectionHeader(
                title = "۲. فوق‌العاده شیفت و ساعات کارکرد",
                isExpanded = isExpandedPerformance,
                onToggle = { isExpandedPerformance = !isExpandedPerformance }
            )

            AnimatedVisibility(
                visible = isExpandedPerformance,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    // Shift Premium Percentage Selector
                    Text("درصد فوق‌العاده نوبت کاری (شیفت):", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            10.0 to "۱۰٪\nصبح/عصر",
                            15.0 to "۱۵٪\nصبح/عصر/شب",
                            22.5 to "۲۲.۵٪\nشب‌کار دائم",
                            0.0 to "۰٪\nبدون فوق‌العاده"
                        ).forEach { (pct, label) ->
                            val isSelected = shiftPremiumPercent == pct
                            Surface(
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .clickable {
                                        shiftPremiumPercent = pct
                                        salaryPrefs.setSavedShiftPremiumPercent(pct)
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp)) {
                                    Text(
                                        text = label,
                                        fontSize = 10.5.sp,
                                        lineHeight = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SalaryNumericInputField(
                            label = "ساعات اضافه کاری (ضریب ۱.۴)",
                            value = overtimeHoursText,
                            onValueChange = { overtimeHoursText = it },
                            modifier = Modifier.weight(1f)
                        )
                        SalaryNumericInputField(
                            label = "ساعات شب‌کاری (ضریب ۰.۳۵)",
                            value = nightHoursText,
                            onValueChange = { nightHoursText = it },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Holiday Work Toggle Card
                    Surface(
                        color = if (enableHolidayWork) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (enableHolidayWork) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { enableHolidayWork = !enableHolidayWork }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (enableHolidayWork) Icons.Default.CheckCircle else Icons.Default.Info,
                                    contentDescription = null,
                                    tint = if (enableHolidayWork) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "محاسبه تعطیل‌کاری رسمی (ضریب ۱.۴)",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (enableHolidayWork) "محاسبه کارکرد روزهای تعطیل فعال است" else "برای فعال‌سازی کلیک کنید",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = enableHolidayWork,
                                onCheckedChange = { enableHolidayWork = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }

                    if (enableHolidayWork) {
                        Spacer(modifier = Modifier.height(6.dp))
                        SalaryNumericInputField(
                            label = "ساعات کار در تعطیلات رسمی",
                            value = holidayWorkHoursText,
                            onValueChange = { holidayWorkHoursText = it }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // =========================================================================
            // Section 3: Deductions (Insurance & Tax)
            // =========================================================================
            ExpandableSectionHeader(
                title = "۳. کسورات قانونی و اختیاری",
                isExpanded = isExpandedDeductions,
                onToggle = { isExpandedDeductions = !isExpandedDeductions }
            )

            AnimatedVisibility(
                visible = isExpandedDeductions,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SalaryNumericInputField(
                            label = "درصد بیمه (سهم کارگر)",
                            value = insurancePercentText,
                            onValueChange = {
                                insurancePercentText = it
                                salaryPrefs.setSavedInsurancePercent(SalaryFormatter.parseDouble(it))
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SalaryNumericInputField(
                            label = "درصد مالیات",
                            value = taxPercentText,
                            onValueChange = {
                                taxPercentText = it
                                salaryPrefs.setSavedTaxPercent(SalaryFormatter.parseDouble(it))
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SalaryCurrencyInputField(
                            label = "مساعده دریافتی",
                            value = salaryAdvanceText,
                            onValueChange = { salaryAdvanceText = it },
                            modifier = Modifier.weight(1f)
                        )
                        SalaryCurrencyInputField(
                            label = "اقساط وام / صندوق",
                            value = loanDeductionText,
                            onValueChange = { loanDeductionText = it },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    SalaryCurrencyInputField(
                        label = "سایر کسورات",
                        value = otherDeductionsText,
                        onValueChange = { otherDeductionsText = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // =========================================================================
            // Summary Card (Payslip Final Result)
            // =========================================================================
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "📊 خلاصه فیش حقوقی (${JalaliDate(selectedYear, selectedMonth, 1).monthName} $selectedYear)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "نرخ ساعتی پایه:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = SalaryFormatter.formatToman(currentResult.hourlyRate),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    SalarySummaryRow("حقوق پایه:", SalaryFormatter.formatToman(currentResult.baseSalary))
                    SalarySummaryRow("مجموع مزایا:", SalaryFormatter.formatToman(currentResult.totalAllowances))
                    if (currentResult.shiftPremiumAmount > 0) {
                        SalarySummaryRow("فوق‌العاده شیفت:", SalaryFormatter.formatToman(currentResult.shiftPremiumAmount))
                    }
                    if (currentResult.overtimeAmount > 0) {
                        SalarySummaryRow("مبلغ اضافه کاری:", SalaryFormatter.formatToman(currentResult.overtimeAmount))
                    }
                    if (currentResult.nightWorkAmount > 0) {
                        SalarySummaryRow("مبلغ شب‌کاری:", SalaryFormatter.formatToman(currentResult.nightWorkAmount))
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 6.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )

                    SalarySummaryRow("حقوق ناخالص (جمع کل ناخالص):", SalaryFormatter.formatToman(currentResult.grossSalary), isBold = true)
                    SalarySummaryRow("جمع کسورات (بیمه، مالیات و ...):", "- ${SalaryFormatter.formatToman(currentResult.totalDeductions)}", color = Color(0xFFE53935))

                    Spacer(modifier = Modifier.height(10.dp))

                    // Final Net Payable Highlight Box
                    val isDark = isAppInDarkTheme()
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) Color(0xFF10B981).copy(alpha = 0.18f) else Color(0xFF10B981).copy(alpha = 0.12f),
                        border = BorderStroke(1.5.dp, if (isDark) MaterialTheme.colorScheme.primary else Color(0xFF10B981)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "حقوق خالص قابل دریافت",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = SalaryFormatter.formatToman(currentResult.netSalary),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "📌 مبالغ محاسبه‌شده بر اساس قوانین قانون کار و نرخ‌های واردشده به‌صورت تقریبی می‌باشد.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons (Row 1: Primary Actions: PDF Export & Save; Row 2: Secondary Actions: Share & Formulas)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Row 1: Primary Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // PDF Export Button
                    Button(
                        onClick = {
                            if (!LicenseManager.isFeatureUnlocked(context)) {
                                showPurchaseDialog = true
                                return@Button
                            }
                            coroutineScope.launch {
                                try {
                                    SalaryPdfExportHelper.generateAndShareSalaryPdf(
                                        context = context,
                                        year = selectedYear,
                                        month = selectedMonth,
                                        input = currentInput,
                                        result = currentResult
                                    )
                                } catch (e: Exception) {
                                    Toast.makeText(context, "خطا در ایجاد PDF: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "خروجی PDF",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Save Button
                    Button(
                        onClick = {
                            salaryPrefs.saveMonthlyRecord(selectedYear, selectedMonth, currentResult)
                            salaryPrefs.saveSalarySettings(currentInput)
                            savedRecords = salaryPrefs.getSavedMonthlyRecords()
                            Toast.makeText(context, "فیش حقوقی ${JalaliDate(selectedYear, selectedMonth, 1).monthName} با موفقیت ذخیره شد", Toast.LENGTH_SHORT).show()
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ذخیره فیش",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Row 2: Secondary Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Share Button
                    OutlinedButton(
                        onClick = {
                            shareSalarySummary(context, selectedYear, selectedMonth, currentResult)
                        },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "اشتراک‌گذاری",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Formulas Button
                    Button(
                        onClick = { showDetailsDialog = true },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "فرمول‌ها و راهنما",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { showResetDialog = true }
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.Red, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("بازنشانی مقادیر متغیر", color = Color.Red, fontSize = 11.sp)
                }
            }

            // Saved History Section
            if (savedRecords.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                ExpandableSectionHeader(
                    title = "📜 سوابق فیش‌های حقوقی ذخیره‌شده (${savedRecords.size.toString().toPersianDigits()})",
                    isExpanded = isExpandedHistory,
                    onToggle = { isExpandedHistory = !isExpandedHistory }
                )

                AnimatedVisibility(
                    visible = isExpandedHistory,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        savedRecords.forEach { rec ->
                            SavedSalaryRecordRow(
                                record = rec,
                                onDelete = {
                                    salaryPrefs.deleteMonthlyRecord(rec.year, rec.month)
                                    savedRecords = salaryPrefs.getSavedMonthlyRecords()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Details Modal Dialog
    if (showDetailsDialog) {
        AlertDialog(
            onDismissRequest = { showDetailsDialog = false },
            title = {
                Text(
                    text = "📐 جزئیات کامل فرمول‌های محاسبه",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    currentResult.formulasDetail.forEach { formula ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = formula,
                                fontSize = 11.5.sp,
                                modifier = Modifier.padding(8.dp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showDetailsDialog = false }) {
                    Text("متوجه شدم")
                }
            }
        )
    }

    // Reset Confirmation Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("بازنشانی محاسبات حقوق", fontWeight = FontWeight.Bold) },
            text = { Text("آیا مطمئن هستید؟ اطلاعات متغیر ماهانه (اضافه کاری، مساعده و ...) صفر خواهند شد اما تنظیمات پایه حقوق شما باقی می‌ماند.") },
            confirmButton = {
                Button(
                    onClick = {
                        overtimeHoursText = "0"
                        nightHoursText = "0"
                        enableHolidayWork = false
                        holidayWorkHoursText = "0"
                        enableFridayWork = false
                        fridayWorkHoursText = "0"
                        salaryAdvanceText = "0"
                        loanDeductionText = "0"
                        otherDeductionsText = "0"
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("بله، بازنشانی شود")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }

    // Add Custom Allowance Dialog
    if (showAddCustomAllowanceDialog) {
        var newTitle by remember { mutableStateOf("") }
        var newAmountText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddCustomAllowanceDialog = false },
            title = { Text("افزودن مزایای اختصاصی", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("عنوان مزایا (مثلاً پاداش یا آکورد)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newAmountText,
                        onValueChange = { newAmountText = it },
                        label = { Text("مبلغ (تومان)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = SalaryFormatter.parseToman(newAmountText)
                        if (newTitle.isNotBlank() && amount > 0) {
                            customAllowances.add(CustomAllowance(title = newTitle.trim(), amount = amount))
                            showAddCustomAllowanceDialog = false
                        }
                    }
                ) {
                    Text("افزودن")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCustomAllowanceDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun ExpandableSectionHeader(
    title: String,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SalaryCurrencyInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    hint: String? = null,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it) },
        label = { Text(label, fontSize = 11.sp) },
        placeholder = hint?.let { { Text(it, fontSize = 11.sp) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun SalaryNumericInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it) },
        label = { Text(label, fontSize = 11.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun SalarySummaryRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = if (isBold) 12.5.sp else 11.5.sp,
            fontWeight = if (isBold) FontWeight.ExtraBold else FontWeight.Medium,
            color = color
        )
        Text(
            text = value,
            fontSize = if (isBold) 13.sp else 12.sp,
            fontWeight = if (isBold) FontWeight.ExtraBold else FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun MonthDropdownPicker(
    selectedYear: Int,
    selectedMonth: Int,
    onMonthSelected: (Int, Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val months = listOf(
        1 to "فروردین", 2 to "اردیبهشت", 3 to "خرداد",
        4 to "تیر", 5 to "مرداد", 6 to "شهریور",
        7 to "مهر", 8 to "آبان", 9 to "آذر",
        10 to "دی", 11 to "بهمن", 12 to "اسفند"
    )

    val currentMonthName = months.find { it.first == selectedMonth }?.second ?: ""

    Box {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$currentMonthName $selectedYear".toPersianDigits(),
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            months.forEach { (m, name) ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "$name $selectedYear".toPersianDigits(),
                            fontWeight = if (m == selectedMonth) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onMonthSelected(selectedYear, m)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SavedSalaryRecordRow(
    record: SavedSalaryMonthlyRecord,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "فیش ${record.monthTitle}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = "خالص: ${SalaryFormatter.formatToman(record.netSalary)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = Color(0xFF10B981)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = "حذف",
                        tint = Color.Red,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private fun shareSalarySummary(
    context: android.content.Context,
    year: Int,
    month: Int,
    result: SalaryResult
) {
    val monthName = JalaliDate(year, month, 1).monthName
    val text = """
        📊 خلاصه فیش حقوقی $monthName $year - اپلیکیشن شیفت‌نگار
        
        🔹 حقوق پایه: ${SalaryFormatter.formatToman(result.baseSalary)}
        🔹 مجموع مزایا: ${SalaryFormatter.formatToman(result.totalAllowances)}
        🔹 فوق‌العاده شیفت: ${SalaryFormatter.formatToman(result.shiftPremiumAmount)}
        🔹 اضافه کاری: ${SalaryFormatter.formatToman(result.overtimeAmount)}
        🔹 شب‌کاری: ${SalaryFormatter.formatToman(result.nightWorkAmount)}
        ----------------------------
        💵 حقوق ناخالص: ${SalaryFormatter.formatToman(result.grossSalary)}
        🔻 مجموع کسورات: ${SalaryFormatter.formatToman(result.totalDeductions)}
        ----------------------------
        ✅ حقوق خالص قابل دریافت: ${SalaryFormatter.formatToman(result.netSalary)}
        
        تولید شده توسط نرم‌افزار «شیفت‌نگار»
    """.trimIndent()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری فیش حقوقی"))
}
