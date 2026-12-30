package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.export.SalaryPdfExportHelper
import com.example.core.haptic.rememberHapticManager
import com.example.core.licensing.LicenseManager
import com.example.core.salary.*
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftGroup
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.ui.theme.AppTheme
import kotlinx.coroutines.launch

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
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()
    val coroutineScope = rememberCoroutineScope()
    val salaryPrefs = remember { SalaryPreferences.getInstance(context) }

    // Date & Mode State
    val today = remember { JalaliDate.today() }
    var selectedYear by rememberSaveable { mutableIntStateOf(today.year) }
    var selectedMonth by rememberSaveable { mutableIntStateOf(today.month) }
    var mode by rememberSaveable { mutableStateOf(SalaryCalculationMode.KARDEX) }

    // Salary Input States (preserved across tab switches)
    var baseSalaryText by rememberSaveable { mutableStateOf(SalaryFormatter.formatNumber(salaryPrefs.getSavedBaseSalary())) }
    var housingAllowanceText by rememberSaveable { mutableStateOf(SalaryFormatter.formatNumber(salaryPrefs.getSavedHousingAllowance())) }
    var workerAllowanceText by rememberSaveable { mutableStateOf(SalaryFormatter.formatNumber(salaryPrefs.getSavedWorkerAllowance())) }
    var marriageAllowanceText by rememberSaveable { mutableStateOf(SalaryFormatter.formatNumber(salaryPrefs.getSavedMarriageAllowance())) }
    var childAllowanceText by rememberSaveable { mutableStateOf(SalaryFormatter.formatNumber(salaryPrefs.getSavedChildAllowance())) }
    var otherAllowancesText by rememberSaveable { mutableStateOf(SalaryFormatter.formatNumber(salaryPrefs.getSavedOtherAllowances())) }

    // Shift Premium
    var shiftPremiumPercent by rememberSaveable { mutableDoubleStateOf(salaryPrefs.getSavedShiftPremiumPercent()) }
    var shiftPremiumFixedText by rememberSaveable { mutableStateOf("0") }
    var useShiftPremiumPercent by rememberSaveable { mutableStateOf(true) }

    // Variable Performance
    var overtimeHoursText by rememberSaveable { mutableStateOf("0") }
    var nightHoursText by rememberSaveable { mutableStateOf("0") }
    var enableHolidayWork by rememberSaveable { mutableStateOf(false) }
    var holidayWorkHoursText by rememberSaveable { mutableStateOf("0") }
    var enableFridayWork by rememberSaveable { mutableStateOf(false) }
    var fridayWorkHoursText by rememberSaveable { mutableStateOf("0") }

    // Deductions
    var insurancePercentText by rememberSaveable { mutableStateOf(salaryPrefs.getSavedInsurancePercent().toInt().toString()) }
    var taxPercentText by rememberSaveable { mutableStateOf(salaryPrefs.getSavedTaxPercent().toInt().toString()) }
    var salaryAdvanceText by rememberSaveable { mutableStateOf("0") }
    var loanDeductionText by rememberSaveable { mutableStateOf("0") }
    var otherDeductionsText by rememberSaveable { mutableStateOf("0") }

    val customAllowances = remember { mutableStateListOf<CustomAllowance>() }

    // Accordion & Dialog States (Progressive disclosure: Keep base open, variable/deductions tidy)
    var showDetailsDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showAddCustomAllowanceDialog by remember { mutableStateOf(false) }
    var showPurchaseDialog by remember { mutableStateOf(false) }
    var isExpandedAllowances by rememberSaveable { mutableStateOf(true) }
    var isExpandedPerformance by rememberSaveable { mutableStateOf(true) }
    var isExpandedDeductions by rememberSaveable { mutableStateOf(false) }
    var isExpandedHistory by rememberSaveable { mutableStateOf(false) }

    var savedRecords by remember { mutableStateOf(salaryPrefs.getSavedMonthlyRecords()) }
    var kardexResult by remember { mutableStateOf<KardexExtractionResult?>(null) }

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
        derivedStateOf { SalaryCalculator.calculate(currentInput) }
    }

    if (showPurchaseDialog) {
        PurchaseDialog(
            onDismissRequest = { showPurchaseDialog = false },
            onPurchaseSuccess = {
                Toast.makeText(context, "ارتقا با موفقیت انجام شد. دسترسی به نسخه کامل فعال گردید.", Toast.LENGTH_SHORT).show()
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("salary_calculator_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Month & Extraction Mode Card
        AppCard {
            AppSectionHeader(
                title = "محاسبه حقوق و دستمزد",
                icon = Icons.Default.Payments,
                accentColor = colors.primaryAccent
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ماه مورد نظر:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                MonthDropdownPicker(
                    selectedYear = selectedYear,
                    selectedMonth = selectedMonth,
                    onMonthSelected = { y, m ->
                        haptic.performSelectionFeedback()
                        selectedYear = y
                        selectedMonth = m
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            AppSegmentedTabs(
                tabs = listOf(
                    "استخراج از کاردکس" to Icons.Default.Sync,
                    "ورود دستی" to Icons.Default.Calculate
                ),
                selectedIndex = if (mode == SalaryCalculationMode.KARDEX) 0 else 1,
                onSelect = { idx ->
                    mode = if (idx == 0) SalaryCalculationMode.KARDEX else SalaryCalculationMode.MANUAL
                },
                testTagPrefix = "salary_mode"
            )

            if (mode == SalaryCalculationMode.KARDEX && kardexResult != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.successBg,
                    border = BorderStroke(0.85.dp, colors.success.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = colors.success,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = kardexResult!!.summaryInfo,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSuccessBg,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // 2. Step Accordion Cards (Flattened: single hairline container, borderless header)
        AppCard(contentPadding = PaddingValues(0.dp)) {
            ExpandableSectionHeader(
                title = "۱. حقوق پایه و مزایای قانونی",
                icon = Icons.Default.AccountBalanceWallet,
                isExpanded = isExpandedAllowances,
                onToggle = { isExpandedAllowances = !isExpandedAllowances }
            )

            AnimatedVisibility(
                visible = isExpandedAllowances,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SalaryCurrencyInputField(
                            label = "حقوق پایه ماهانه",
                            value = baseSalaryText,
                            onValueChange = {
                                baseSalaryText = it
                                salaryPrefs.setSavedBaseSalary(SalaryFormatter.parseToman(it))
                            },
                            hint = "مثال: ۳۵,۰۰۰,۰۰۰ تومان"
                        )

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

                        SalaryCurrencyInputField(
                            label = "سایر مزایای ثابت",
                            value = otherAllowancesText,
                            onValueChange = {
                                otherAllowancesText = it
                                salaryPrefs.setSavedOtherAllowances(SalaryFormatter.parseToman(it))
                            }
                        )

                        if (customAllowances.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.cardSubtleBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "مزایای اختصاصی افزوده‌شده",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.primaryAccent
                                    )
                                    customAllowances.forEach { item ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(item.title, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    SalaryFormatter.formatToman(item.amount),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = colors.textPrimary
                                                )
                                                IconButton(
                                                    onClick = { customAllowances.remove(item) }
                                                ) {
                                                    Icon(
                                                        Icons.Default.Close,
                                                        contentDescription = "حذف مزایا",
                                                        tint = colors.danger,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        TextButton(
                            onClick = {
                                haptic.performButtonFeedback()
                                showAddCustomAllowanceDialog = true
                            },
                            modifier = Modifier
                                .align(Alignment.End)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("افزودن مزایای اختصاصی", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        AppCard(contentPadding = PaddingValues(0.dp)) {
            ExpandableSectionHeader(
                title = "۲. فوق‌العاده شیفت و کارکرد",
                icon = Icons.Default.MoreTime,
                isExpanded = isExpandedPerformance,
                onToggle = { isExpandedPerformance = !isExpandedPerformance }
            )

            AnimatedVisibility(
                visible = isExpandedPerformance,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "درصد فوق‌العاده نوبت کاری (شیفت)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textSecondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                10.0 to "۱۰٪ صبح/عصر",
                                15.0 to "۱۵٪ ۳شیفت",
                                22.5 to "۲۲.۵٪ شب‌کار",
                                0.0 to "۰٪ عادی"
                            ).forEach { (pct, label) ->
                                val isSelected = shiftPremiumPercent == pct
                                val pillShape = RoundedCornerShape(9.dp)
                                val interactionSource = remember { MutableInteractionSource() }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clickable(
                                            interactionSource = interactionSource,
                                            indication = null,
                                            onClick = {
                                                haptic.performSelectionFeedback()
                                                shiftPremiumPercent = pct
                                                salaryPrefs.setSavedShiftPremiumPercent(pct)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        color = if (isSelected) colors.selectedBg.compositeOver(colors.cardBg) else colors.cardSubtleBg,
                                        shape = pillShape,
                                        border = BorderStroke(
                                            if (isSelected) 1.dp else 0.85.dp,
                                            if (isSelected) colors.primaryAccent else colors.cardBorder
                                        ),
                                        tonalElevation = 0.dp,
                                        shadowElevation = 0.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 38.dp)
                                            .clip(pillShape)
                                            .indication(interactionSource, ripple(bounded = true, color = colors.primaryAccent.copy(alpha = 0.14f)))
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) colors.primaryAccent else colors.textSecondary,
                                                textAlign = TextAlign.Center,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SalaryNumericInputField(
                                label = "ساعات اضافه‌کاری (۱.۴)",
                                value = overtimeHoursText,
                                onValueChange = { overtimeHoursText = it },
                                modifier = Modifier.weight(1f)
                            )
                            SalaryNumericInputField(
                                label = "ساعات شب‌کاری (۰.۳۵)",
                                value = nightHoursText,
                                onValueChange = { nightHoursText = it },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        HorizontalDivider(color = colors.divider, thickness = 0.75.dp)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable {
                                    haptic.performSelectionFeedback()
                                    enableHolidayWork = !enableHolidayWork
                                }
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "محاسبه تعطیل‌کاری رسمی (ضریب ۱.۴)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (enableHolidayWork) "محاسبه کارکرد روزهای تعطیل فعال است" else "برای فعال‌سازی لمس کنید",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = enableHolidayWork,
                                onCheckedChange = {
                                    haptic.performSelectionFeedback()
                                    enableHolidayWork = it
                                }
                            )
                        }

                        if (enableHolidayWork) {
                            SalaryNumericInputField(
                                label = "ساعات کار در تعطیلات رسمی",
                                value = holidayWorkHoursText,
                                onValueChange = { holidayWorkHoursText = it }
                            )
                        }
                    }
                }
            }
        }

        AppCard(contentPadding = PaddingValues(0.dp)) {
            ExpandableSectionHeader(
                title = "۳. کسورات قانونی و اختیاری",
                icon = Icons.Default.ReceiptLong,
                isExpanded = isExpandedDeductions,
                onToggle = { isExpandedDeductions = !isExpandedDeductions }
            )

            AnimatedVisibility(
                visible = isExpandedDeductions,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

                        SalaryCurrencyInputField(
                            label = "سایر کسورات",
                            value = otherDeductionsText,
                            onValueChange = { otherDeductionsText = it }
                        )
                    }
                }
            }
        }

        // 3. Payslip Summary Card
        AppTonalCard(accentColor = colors.primaryAccent) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "فیش حقوقی ${JalaliDate(selectedYear, selectedMonth, 1).monthName} ${selectedYear.toString().toPersianDigits()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.primaryAccent,
                    modifier = Modifier.weight(1f)
                )
                AppBadge(
                    text = "ساعتی: ${SalaryFormatter.formatToman(currentResult.hourlyRate)}",
                    color = colors.primaryAccent
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            SalarySummaryRow("حقوق پایه", SalaryFormatter.formatToman(currentResult.baseSalary))
            SalarySummaryRow("مجموع مزایا", SalaryFormatter.formatToman(currentResult.totalAllowances))
            if (currentResult.shiftPremiumAmount > 0) {
                SalarySummaryRow("فوق‌العاده شیفت", SalaryFormatter.formatToman(currentResult.shiftPremiumAmount))
            }
            if (currentResult.overtimeAmount > 0) {
                SalarySummaryRow("مبلغ اضافه‌کاری", SalaryFormatter.formatToman(currentResult.overtimeAmount))
            }
            if (currentResult.nightWorkAmount > 0) {
                SalarySummaryRow("مبلغ شب‌کاری", SalaryFormatter.formatToman(currentResult.nightWorkAmount))
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 7.dp), color = colors.divider, thickness = 0.75.dp)

            SalarySummaryRow("حقوق ناخالص کل", SalaryFormatter.formatToman(currentResult.grossSalary), isBold = true)
            SalarySummaryRow("جمع کسورات", "- ${SalaryFormatter.formatToman(currentResult.totalDeductions)}", color = colors.danger)

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.successBg,
                border = BorderStroke(0.85.dp, colors.success.copy(alpha = 0.42f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "خالص قابل دریافت",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSuccessBg
                    )
                    Text(
                        text = SalaryFormatter.formatToman(currentResult.netSalary),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.success
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "مبالغ بر اساس ضرایب قانون کار و نرخ‌های واردشده محاسبه می‌شود.",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
        }

        // 4. Refined Primary + Slim Utility Bar (>=48.dp touch targets)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppPrimaryButton(
                text = "ذخیره فیش",
                icon = Icons.Default.Save,
                onClick = {
                    salaryPrefs.saveMonthlyRecord(selectedYear, selectedMonth, currentResult)
                    salaryPrefs.saveSalarySettings(currentInput)
                    savedRecords = salaryPrefs.getSavedMonthlyRecords()
                    Toast.makeText(context, "فیش حقوقی ${JalaliDate(selectedYear, selectedMonth, 1).monthName} با موفقیت ذخیره شد", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.weight(1f)
            )
            AppOutlinedButton(
                text = "خروجی PDF",
                icon = Icons.Default.PictureAsPdf,
                onClick = {
                    if (!LicenseManager.isFeatureUnlocked(context)) {
                        showPurchaseDialog = true
                        return@AppOutlinedButton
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
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AppCompactChip(
                text = "اشتراک‌گذاری",
                selected = false,
                icon = Icons.Default.Share,
                onClick = { shareSalarySummary(context, selectedYear, selectedMonth, currentResult) },
                modifier = Modifier.weight(1f)
            )
            AppCompactChip(
                text = "فرمول‌ها",
                selected = false,
                icon = Icons.Default.Info,
                accentColor = colors.info,
                onClick = { showDetailsDialog = true },
                modifier = Modifier.weight(1f)
            )
            AppCompactChip(
                text = "بازنشانی",
                selected = false,
                icon = Icons.Default.Refresh,
                accentColor = colors.danger,
                onClick = { showResetDialog = true },
                modifier = Modifier.weight(1f)
            )
        }

        // 5. Saved Records History
        if (savedRecords.isNotEmpty()) {
            AppCard(contentPadding = PaddingValues(0.dp)) {
                ExpandableSectionHeader(
                    title = "سوابق فیش‌های ذخیره‌شده (${savedRecords.size.toString().toPersianDigits()})",
                    icon = Icons.Default.History,
                    isExpanded = isExpandedHistory,
                    onToggle = { isExpandedHistory = !isExpandedHistory }
                )

                AnimatedVisibility(
                    visible = isExpandedHistory,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(12.dp)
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
    }

    // Modernized Dialogs
    if (showDetailsDialog) {
        AppModalDialog(onDismissRequest = { showDetailsDialog = false }) {
            AppModalHeader(
                title = "جزئیات فرمول‌های محاسبه",
                subtitle = "نحوه محاسبه آیتم‌های حقوق و اضافه‌کاری بر اساس قانون کار",
                icon = Icons.Default.Functions,
                accentColor = colors.info
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                currentResult.formulasDetail.forEach { formula ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.cardSubtleBg,
                        border = BorderStroke(0.85.dp, colors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = formula,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(9.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            AppPrimaryButton(
                text = "متوجه شدم",
                onClick = { showDetailsDialog = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showResetDialog) {
        AppModalDialog(onDismissRequest = { showResetDialog = false }) {
            AppModalHeader(
                title = "بازنشانی مقادیر متغیر",
                subtitle = "اطلاعات متغیر ماهانه صفر می‌شود اما حقوق پایه باقی می‌ماند.",
                icon = Icons.Default.Refresh,
                accentColor = colors.danger
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppOutlinedButton(
                    text = "انصراف",
                    onClick = { showResetDialog = false },
                    modifier = Modifier.weight(1f)
                )
                AppPrimaryButton(
                    text = "بله، بازنشانی شود",
                    containerColor = colors.danger,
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
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showAddCustomAllowanceDialog) {
        var newTitle by remember { mutableStateOf("") }
        var newAmountText by remember { mutableStateOf("") }

        AppModalDialog(onDismissRequest = { showAddCustomAllowanceDialog = false }) {
            AppModalHeader(
                title = "افزودن مزایای اختصاصی",
                subtitle = "پاداش، حق فنی یا سایر مزایای ثابت/متغیر ماه",
                icon = Icons.Default.AddCircle,
                accentColor = colors.primaryAccent
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("عنوان مزایا (مثلاً پاداش)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newAmountText,
                    onValueChange = { newAmountText = it },
                    label = { Text("مبلغ (تومان)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppOutlinedButton(
                    text = "انصراف",
                    onClick = { showAddCustomAllowanceDialog = false },
                    modifier = Modifier.weight(1f)
                )
                AppPrimaryButton(
                    text = "افزودن",
                    onClick = {
                        val amount = SalaryFormatter.parseToman(newAmountText)
                        if (newTitle.isNotBlank() && amount > 0) {
                            customAllowances.add(CustomAllowance(title = newTitle.trim(), amount = amount))
                            showAddCustomAllowanceDialog = false
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ExpandableSectionHeader(
    title: String,
    icon: ImageVector,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable {
                haptic.performSelectionFeedback()
                onToggle()
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(18.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
        }
        Icon(
            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (isExpanded) "بستن بخش" else "باز کردن بخش",
            tint = colors.primaryAccent,
            modifier = Modifier.size(20.dp)
        )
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
    val colors = AppTheme.colors
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it) },
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        placeholder = hint?.let { { Text(it, style = MaterialTheme.typography.labelSmall) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.primaryAccent,
            unfocusedBorderColor = colors.cardBorder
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
    val colors = AppTheme.colors
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it) },
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.primaryAccent,
            unfocusedBorderColor = colors.cardBorder
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun SalarySummaryRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    color: Color = AppTheme.colors.textPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (isBold) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            color = color
        )
        Text(
            text = value,
            style = if (isBold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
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
    val haptic = rememberHapticManager()
    val months = listOf(
        1 to "فروردین", 2 to "اردیبهشت", 3 to "خرداد",
        4 to "تیر", 5 to "مرداد", 6 to "شهریور",
        7 to "مهر", 8 to "آبان", 9 to "آذر",
        10 to "دی", 11 to "بهمن", 12 to "اسفند"
    )
    val currentMonthName = months.find { it.first == selectedMonth }?.second ?: ""

    val pickerShape = RoundedCornerShape(9.dp)
    val pickerInteraction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = pickerInteraction,
                indication = null,
                onClick = {
                    haptic.performSelectionFeedback()
                    expanded = true
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = pickerShape,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clip(pickerShape)
                .indication(pickerInteraction, ripple(bounded = true, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f)))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$currentMonthName $selectedYear".toPersianDigits(),
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    Icons.Default.ExpandMore,
                    contentDescription = "انتخاب ماه",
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
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.cardSubtleBg,
        border = BorderStroke(0.85.dp, colors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "فیش ${record.monthTitle}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Text(
                    text = "خالص: ${SalaryFormatter.formatToman(record.netSalary)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.success
                )
            }

            IconButton(
                onClick = onDelete
            ) {
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "حذف سابقه",
                    tint = colors.danger,
                    modifier = Modifier.size(19.dp)
                )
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
        خلاصه فیش حقوقی $monthName $year - اپلیکیشن شیفت‌نگار

        حقوق پایه: ${SalaryFormatter.formatToman(result.baseSalary)}
        مجموع مزایا: ${SalaryFormatter.formatToman(result.totalAllowances)}
        فوق‌العاده شیفت: ${SalaryFormatter.formatToman(result.shiftPremiumAmount)}
        اضافه کاری: ${SalaryFormatter.formatToman(result.overtimeAmount)}
        شب‌کاری: ${SalaryFormatter.formatToman(result.nightWorkAmount)}
        ----------------------------
        حقوق ناخالص: ${SalaryFormatter.formatToman(result.grossSalary)}
        مجموع کسورات: ${SalaryFormatter.formatToman(result.totalDeductions)}
        ----------------------------
        حقوق خالص قابل دریافت: ${SalaryFormatter.formatToman(result.netSalary)}

        تولید شده توسط نرم‌افزار «شیفت‌نگار»
    """.trimIndent()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری فیش حقوقی"))
}
