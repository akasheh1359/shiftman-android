package com.example.ui.screens

import com.example.ui.theme.isAppInDarkTheme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.theme.AppTheme
import com.example.ui.theme.shiftPillColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.shift.GenericPresetType
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftSchedule
import com.example.core.shift.ShiftType
import com.example.ui.components.AppCenteredScreenHeader
import com.example.ui.components.AppCompactChip
import com.example.ui.components.PersianDatePickerDialog
import com.example.ui.components.ShiftCyclePreviewStrip
import kotlinx.coroutines.launch

/**
 * Modern, redesigned Shifts Screen (منوی نوبت کاری).
 * Strictly preserves the 4 immutable fixed shift presets while providing
 * full support for managing and creating custom shift schedules.
 */
@Composable
fun ShiftsScreen(
    activePattern: ShiftPattern?,
    allPatterns: List<ShiftPattern> = emptyList(),
    currentMainType: MainShiftType = MainShiftType.IRREGULAR_THREE_SHIFT,
    currentGroup: ShiftGroup = ShiftGroup.A,
    onSelectShiftSchedule: (MainShiftType, ShiftGroup) -> Unit = { _, _ -> },
    onSelectActive: ((Long) -> Unit)? = null,
    onSavePattern: ((ShiftPattern) -> Unit)? = null,
    onDeletePattern: ((ShiftPattern) -> Unit)? = null,
    openBuilderDirectly: Boolean = false,
    onBuilderClosed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val today = remember { JalaliDate.today() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Dialog state for group selection when "سه نوبتی نامنظم" is chosen
    var showGroupSelectionDialog by remember { mutableStateOf(false) }

    // Dialog state for viewing fixed shift details (read-only)
    var inspectingFixedType by remember { mutableStateOf<MainShiftType?>(null) }

    // Dialog state for custom pattern builder
    var showPatternBuilder by remember { mutableStateOf(openBuilderDirectly) }
    var patternToEdit by remember { mutableStateOf<ShiftPattern?>(null) }

    // Confirm dialogs
    var patternToActivate by remember { mutableStateOf<ShiftPattern?>(null) }
    var patternToDelete by remember { mutableStateOf<ShiftPattern?>(null) }

    LaunchedEffect(openBuilderDirectly) {
        if (openBuilderDirectly) {
            patternToEdit = null
            showPatternBuilder = true
        }
    }

    // Filter custom patterns from allPatterns
    val customPatterns = remember(allPatterns) {
        allPatterns.filter { p ->
            p.companyName == "سفارشی" ||
            p.companyName == "الگوی سفارشی" ||
            (!p.companyName.contains("نوبت‌کاری") &&
             !p.companyName.contains("سه نوبتی") &&
             !p.companyName.contains("جنرال") &&
             !p.companyName.contains("۲-۲-۲-۲") &&
             !p.companyName.contains("۱۲-۲۴-۴۸") &&
             p.companyName.isNotBlank() &&
             p.companyName != "نوبتکاری ۲-۲-۲-۲" &&
             p.companyName != "نوبتکاری ۱۲-۲۴-۴۸")
        }
    }

    // Determine whether active is a custom pattern or one of the 4 standard ones
    val isCustomActive = remember(activePattern, customPatterns) {
        activePattern != null && customPatterns.any { it.id == activePattern.id }
    }

    // Detect actual active type and group
    val (detectedType, detectedGroup) = remember(activePattern, currentMainType, currentGroup, isCustomActive) {
        if (activePattern != null && !isCustomActive) {
            ShiftCalculationEngine.detectMainShiftType(activePattern)
        } else {
            Pair(currentMainType, currentGroup)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AppCenteredScreenHeader(
                title = "نوبت کاری",
                icon = Icons.Outlined.EventRepeat
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(AppTheme.colors.screenBg)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))

                // Active Shift Status Card (Compact Hero)
                ActiveShiftHeroCard(
                    activePattern = activePattern,
                    isCustomActive = isCustomActive,
                    detectedType = detectedType,
                    detectedGroup = detectedGroup,
                    today = today
                )
            }

            // ================= SECTION 1: شیفت‌های آماده =================
            item {
                val colors = AppTheme.colors
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "شیفت‌های آماده",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.cardSubtleBg
                        ) {
                            Text(
                                text = "۴ مورد",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "ثابت و غیرقابل تغییر",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textMuted
                        )
                    }
                }
            }

            // Fixed Option 1: سه نوبتی نامنظم
            item {
                val isSelected = !isCustomActive && detectedType == MainShiftType.IRREGULAR_THREE_SHIFT
                val colors = AppTheme.colors

                FixedShiftCard(
                    title = "سه نوبتی نامنظم",
                    subtitle = "گروه‌های A / B / C / D",
                    description = "الگوی نوبتکاری ۸ روزه (۲ روزکار، ۲ عصرکار، ۱ استراحت، ۲ شبکار، ۱ استراحت) با ۴ گروه کاری مطابق تقویم مرجع سال ۱۴۰۵",
                    isSelected = isSelected,
                    icon = Icons.Outlined.Autorenew,
                    iconTint = colors.primaryAccent,
                    preset = GenericPresetType.ROTATION_2_2_1_2_1,
                    testTag = "fixed_shift_card_irregular_three_shift",
                    onSelect = {
                        showGroupSelectionDialog = true
                    },
                    onInspectDetails = {
                        inspectingFixedType = MainShiftType.IRREGULAR_THREE_SHIFT
                    }
                ) {
                    if (isSelected) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            HorizontalDivider(
                                thickness = 0.6.dp,
                                color = colors.divider,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "گروه فعال شما: ${detectedGroup.titleFa}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primaryAccent
                                )

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { showGroupSelectionDialog = true }
                                        .heightIn(min = 32.dp)
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                        .testTag("change_group_inline_btn"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Group,
                                        contentDescription = null,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "تغییر گروه",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.primaryAccent
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            // 4 Unified Quick Group Selector Chips
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                ShiftGroup.entries.forEach { group ->
                                    val isGroupActive = detectedGroup == group
                                    AppCompactChip(
                                        text = "${group.code} (${group.letterFa})",
                                        selected = isGroupActive,
                                        onClick = {
                                            onSelectShiftSchedule(MainShiftType.IRREGULAR_THREE_SHIFT, group)
                                            scope.launch {
                                                snackbarHostState.showSnackbar("نوبت‌کاری به سه نوبتی نامنظم - ${group.titleFa} تغییر یافت.")
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        testTag = "shift_group_chip_${group.code}"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Fixed Option 2: جنرال شیفت / روزکار دائم
            item {
                val isSelected = !isCustomActive && detectedType == MainShiftType.GENERAL_PERMANENT_DAY
                val colors = AppTheme.colors

                FixedShiftCard(
                    title = "جنرال شیفت / روزکار دائم",
                    subtitle = "روزکار دائم (بدون نوبت‌کاری)",
                    description = "برنامه کاری روزکار دائم بدون چرخه نوبت‌کاری؛ روزهای شنبه تا چهارشنبه روزکار، پنجشنبه و جمعه استراحت",
                    isSelected = isSelected,
                    icon = Icons.Outlined.WbSunny,
                    iconTint = colors.chartDay,
                    preset = GenericPresetType.GENERAL_DAY_SHIFT,
                    testTag = "fixed_shift_card_general_permanent_day",
                    onSelect = {
                        onSelectShiftSchedule(MainShiftType.GENERAL_PERMANENT_DAY, ShiftGroup.A)
                        scope.launch {
                            snackbarHostState.showSnackbar("نوبت‌کاری به جنرال شیفت / روزکار دائم تغییر یافت.")
                        }
                    },
                    onInspectDetails = {
                        inspectingFixedType = MainShiftType.GENERAL_PERMANENT_DAY
                    }
                )
            }

            // Fixed Option 3: نوبتکاری ۲-۲-۲-۲
            item {
                val isSelected = !isCustomActive && detectedType == MainShiftType.SHIFT_2_2_2_2
                val colors = AppTheme.colors

                FixedShiftCard(
                    title = "نوبتکاری ۲-۲-۲-۲",
                    subtitle = "۲ روزکار، ۲ عصرکار، ۲ شبکار، ۲ استراحت",
                    description = "چرخه چرخشی ۸ روزه متوالی شامل دو روز کار، دو روز عصر، دو روز شب و دو روز استراحت",
                    isSelected = isSelected,
                    icon = Icons.Outlined.Sync,
                    iconTint = colors.chartEvening,
                    preset = GenericPresetType.ROTATION_2_2_2_2,
                    testTag = "fixed_shift_card_shift_2_2_2_2",
                    onSelect = {
                        onSelectShiftSchedule(MainShiftType.SHIFT_2_2_2_2, ShiftGroup.A)
                        scope.launch {
                            snackbarHostState.showSnackbar("نوبت‌کاری به نوبتکاری ۲-۲-۲-۲ تغییر یافت.")
                        }
                    },
                    onInspectDetails = {
                        inspectingFixedType = MainShiftType.SHIFT_2_2_2_2
                    }
                )
            }

            // Fixed Option 4: نوبتکاری ۱۲-۲۴-۴۸
            item {
                val isSelected = !isCustomActive && detectedType == MainShiftType.SHIFT_12_24_48
                val colors = AppTheme.colors

                FixedShiftCard(
                    title = "نوبتکاری ۱۲-۲۴-۴۸",
                    subtitle = "۱۲ ساعت روز، ۱۲ ساعت شب، ۴۸ ساعت استراحت",
                    description = "چرخه ۴ روزه مناسب شیفت‌های دوازده ساعته، حراست، خدمات و کادر درمانی",
                    isSelected = isSelected,
                    icon = Icons.Outlined.Schedule,
                    iconTint = colors.shiftNightPillText,
                    preset = GenericPresetType.ROTATION_12_24_48,
                    testTag = "fixed_shift_card_shift_12_24_48",
                    onSelect = {
                        onSelectShiftSchedule(MainShiftType.SHIFT_12_24_48, ShiftGroup.A)
                        scope.launch {
                            snackbarHostState.showSnackbar("نوبت‌کاری به نوبتکاری ۱۲-۲۴-۴۸ تغییر یافت.")
                        }
                    },
                    onInspectDetails = {
                        inspectingFixedType = MainShiftType.SHIFT_12_24_48
                    }
                )
            }

            // ================= SECTION 2: الگوهای من (سفارشی) =================
            item {
                val colors = AppTheme.colors
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 2.dp, end = 2.dp, top = 4.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "الگوهای من",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.primarySoftBg
                        ) {
                            Text(
                                text = "${customPatterns.size} مورد",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primaryAccent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            if (customPatterns.isEmpty()) {
                item {
                    EmptyCustomPatternsCard(
                        onCreateClick = {
                            patternToEdit = null
                            showPatternBuilder = true
                        }
                    )
                }
            } else {
                items(customPatterns, key = { it.id }) { pattern ->
                    val isThisActive = activePattern?.id == pattern.id

                    CustomPatternItemCard(
                        pattern = pattern,
                        isActive = isThisActive,
                        onActivate = {
                            patternToActivate = pattern
                        },
                        onEdit = {
                            patternToEdit = pattern
                            showPatternBuilder = true
                        },
                        onDelete = {
                            patternToDelete = pattern
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }

    // Modal: Group Selection for سه نوبتی نامنظم
    if (showGroupSelectionDialog) {
        AlertDialog(
            onDismissRequest = { showGroupSelectionDialog = false },
            shape = RoundedCornerShape(18.dp),
            title = {
                Column {
                    Text(
                        text = "انتخاب گروه کاری",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "سه نوبتی نامنظم بر اساس تقویم مرجع سال ۱۴۰۵",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShiftGroup.entries.forEach { group ->
                        val isCurrentGroup = !isCustomActive && detectedGroup == group && detectedType == MainShiftType.IRREGULAR_THREE_SHIFT
                        val todayShiftForGroup = ShiftCalculationEngine.getShiftForDate(today, MainShiftType.IRREGULAR_THREE_SHIFT, group)

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    showGroupSelectionDialog = false
                                    onSelectShiftSchedule(MainShiftType.IRREGULAR_THREE_SHIFT, group)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("نوبت‌کاری به سه نوبتی نامنظم - ${group.titleFa} تغییر یافت.")
                                    }
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isCurrentGroup) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f)
                            },
                            border = if (isCurrentGroup) {
                                BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            }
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
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(group.colorHex),
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = group.code,
                                                color = com.example.ui.theme.readableOnColor(Color(group.colorHex)),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                        }
                                    }

                                    Column {
                                        Text(
                                            text = group.titleFa,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "شیفت امروز: ${todayShiftForGroup.title}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = todayShiftForGroup.color,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                if (isCurrentGroup) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = "انتخاب شده",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGroupSelectionDialog = false }) {
                    Text("بستن")
                }
            }
        )
    }

    // Modal: Fixed Shift Details View (Read-Only)
    inspectingFixedType?.let { fixedType ->
        FixedShiftDetailsDialog(
            type = fixedType,
            onDismiss = { inspectingFixedType = null },
            onSelect = {
                inspectingFixedType = null
                if (fixedType == MainShiftType.IRREGULAR_THREE_SHIFT) {
                    showGroupSelectionDialog = true
                } else {
                    onSelectShiftSchedule(fixedType, ShiftGroup.A)
                    scope.launch {
                        snackbarHostState.showSnackbar("نوبت‌کاری به ${fixedType.title} تغییر یافت.")
                    }
                }
            }
        )
    }

    // Dialog: Confirm Custom Pattern Activation
    patternToActivate?.let { pattern ->
        AlertDialog(
            onDismissRequest = { patternToActivate = null },
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = "فعال‌سازی الگوی سفارشی",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = "آیا مایلید الگوی «${pattern.shiftName}» را به عنوان برنامه کاری فعال خود انتخاب کنید؟ محاسبات تقویم و گزارش‌ها بر اساس این چرخه اعمال خواهد شد.",
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        patternToActivate = null
                        if (onSelectActive != null) {
                            onSelectActive(pattern.id)
                        } else if (onSavePattern != null) {
                            onSavePattern(pattern.copy(isActive = true))
                        }
                        scope.launch {
                            snackbarHostState.showSnackbar("الگوی «${pattern.shiftName}» فعال شد.")
                        }
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("بله، فعال کن")
                }
            },
            dismissButton = {
                TextButton(onClick = { patternToActivate = null }) {
                    Text("انصراف")
                }
            }
        )
    }

    // Dialog: Confirm Custom Pattern Deletion
    patternToDelete?.let { pattern ->
        AlertDialog(
            onDismissRequest = { patternToDelete = null },
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = "حذف الگوی سفارشی",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.error
                )
            },
            text = {
                Text(
                    text = "آیا از حذف الگوی «${pattern.shiftName}» اطمینان دارید؟ این عملیات غیرقابل بازگشت است.",
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        patternToDelete = null
                        onDeletePattern?.invoke(pattern)
                        scope.launch {
                            snackbarHostState.showSnackbar("الگوی «${pattern.shiftName}» حذف شد.")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("حذف الگو")
                }
            },
            dismissButton = {
                TextButton(onClick = { patternToDelete = null }) {
                    Text("انصراف")
                }
            }
        )
    }

    // Modal: Create / Edit Custom Shift Pattern
    if (showPatternBuilder) {
        CustomPatternBuilderDialog(
            initialPattern = patternToEdit,
            onDismiss = {
                showPatternBuilder = false
                patternToEdit = null
                onBuilderClosed()
            },
            onSave = { newPattern ->
                showPatternBuilder = false
                patternToEdit = null
                onBuilderClosed()
                onSavePattern?.invoke(newPattern)
                scope.launch {
                    val actionText = if (newPattern.id == 0L) "ایجاد" else "ویرایش"
                    snackbarHostState.showSnackbar("الگوی «${newPattern.shiftName}» با موفقیت $actionText شد.")
                }
            }
        )
    }
}

/**
 * Hero Card displaying current active shift status.
 */
@Composable
private fun ActiveShiftHeroCard(
    activePattern: ShiftPattern?,
    isCustomActive: Boolean,
    detectedType: MainShiftType,
    detectedGroup: ShiftGroup,
    today: JalaliDate
) {
    val colors = AppTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_shift_status_card"),
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
        tonalElevation = 0.dp,
        shadowElevation = if (colors.isDark) 0.dp else 1.5.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "برنامه کاری فعال شما",
                        color = colors.primaryAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (!isCustomActive && detectedType == MainShiftType.IRREGULAR_THREE_SHIFT) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.primarySoftBg
                    ) {
                        Text(
                            text = detectedGroup.titleFa,
                            color = colors.primaryAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val titleText = if (isCustomActive && activePattern != null) {
                activePattern.shiftName
            } else if (detectedType == MainShiftType.IRREGULAR_THREE_SHIFT) {
                "${detectedType.title} — ${detectedGroup.titleFa}"
            } else {
                detectedType.title
            }

            Text(
                text = titleText,
                style = MaterialTheme.typography.titleSmall,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            Spacer(modifier = Modifier.height(2.dp))

            val descText = if (isCustomActive && activePattern != null) {
                if (activePattern.description.isNotBlank()) activePattern.description else "الگوی سفارشی (${activePattern.summaryText})"
            } else {
                detectedType.description
            }

            Text(
                text = descText,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                fontSize = 10.8.sp,
                lineHeight = 15.sp
            )

            // Compact 4 upcoming days preview using unified theme shift pill colors
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                for (dayOffset in 0..3) {
                    val date = today.addDays(dayOffset.toLong())
                    val shift = if (isCustomActive && activePattern != null) {
                        ShiftCalculationEngine.calculateShiftForDate(activePattern, date)
                    } else {
                        ShiftCalculationEngine.getShiftForDate(date, detectedType, detectedGroup)
                    }

                    val label = when (dayOffset) {
                        0 -> "امروز"
                        1 -> "فردا"
                        2 -> "پس‌فردا"
                        else -> "${date.day.toPersianDigits()} ${date.monthName}"
                    }

                    val (pillBg, pillFg) = colors.shiftPillColors(shift.category)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 38.dp),
                        shape = RoundedCornerShape(9.dp),
                        color = colors.cardSubtleBg,
                        border = BorderStroke(0.65.dp, colors.cardBorder),
                        shadowElevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
                        ) {
                            Text(
                                text = label,
                                fontSize = 8.8.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                                    textAlign = TextAlign.Center
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = pillBg,
                                shadowElevation = 0.dp
                            ) {
                                Text(
                                    text = shift.title,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = pillFg,
                                    maxLines = 1,
                                    softWrap = false,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        textAlign = TextAlign.Center
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact, refined card for one of the 4 immutable fixed shift presets.
 * Uses clean unboxed outline icons and subtle card elevation depth.
 */
@Composable
private fun FixedShiftCard(
    title: String,
    subtitle: String,
    description: String,
    isSelected: Boolean,
    icon: ImageVector,
    iconTint: Color,
    preset: GenericPresetType,
    testTag: String,
    onSelect: () -> Unit,
    onInspectDetails: () -> Unit,
    content: @Composable () -> Unit = {}
) {
    val colors = AppTheme.colors
    val cardShape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val selectedCardBg = colors.primaryAccent
        .copy(alpha = if (colors.isDark) 0.22f else 0.12f)
        .compositeOver(colors.cardBg)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = cardShape,
        color = if (isSelected) selectedCardBg else colors.cardBg,
        border = if (isSelected) null else BorderStroke(0.8.dp, colors.cardBorder),
        tonalElevation = 0.dp,
        shadowElevation = if (colors.isDark) 0.dp else 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = colors.primaryAccent.copy(alpha = 0.10f)),
                    onClick = onSelect
                )
                .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Unboxed, clean Outline / Stroke Icon
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) colors.primaryAccent else iconTint,
                        modifier = Modifier
                            .size(21.dp)
                            .testTag("${testTag}_icon")
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) colors.primaryAccent else colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(5.dp),
                                color = if (isSelected) {
                                    colors.primaryAccent.copy(alpha = 0.10f).compositeOver(selectedCardBg)
                                } else {
                                    colors.cardSubtleBg
                                }
                            ) {
                                Text(
                                    text = "ثابت",
                                    fontSize = 8.8.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) colors.textSecondary else colors.textMuted,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Icon(
                    imageVector = if (isSelected) Icons.Outlined.RadioButtonChecked else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = if (isSelected) "فعال" else "انتخاب نشده",
                    tint = if (isSelected) colors.primaryAccent else colors.textMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                fontSize = 10.8.sp,
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(7.dp))
            ShiftCyclePreviewStrip(preset = preset)

            // Compact footer row keeping a real 48dp accessible hit area on details button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true, color = colors.primaryAccent.copy(alpha = 0.12f)),
                            onClick = onInspectDetails
                        )
                        .testTag("${testTag}_details_btn"),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = colors.primaryAccent
                        )
                        Text(
                            text = "مشاهده جزئیات الگو",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primaryAccent
                        )
                    }
                }

                if (isSelected) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.primaryAccent.copy(alpha = 0.14f).compositeOver(selectedCardBg)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "فعال",
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            content()
        }
    }
}

/**
 * Empty state for custom patterns list with clean outline icon.
 */
@Composable
private fun EmptyCustomPatternsCard(
    onCreateClick: () -> Unit
) {
    val colors = AppTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBg,
        border = BorderStroke(0.8.dp, colors.cardBorder),
        tonalElevation = 0.dp,
        shadowElevation = if (colors.isDark) 0.dp else 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.CalendarMonth,
                contentDescription = null,
                tint = colors.primaryAccent,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "هنوز الگوی سفارشی ندارید",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "می‌توانید الگوی کاری اختصاصی متناسب با چرخه کاری شرکت یا سازمان خود ایجاد کنید.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                fontSize = 10.8.sp,
                textAlign = TextAlign.Center,
                lineHeight = 15.5.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onCreateClick,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.9.dp, colors.primaryAccent),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = colors.primaryAccent
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ایجاد الگوی جدید",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primaryAccent
                )
            }
        }
    }
}

/**
 * Compact card for a single custom pattern created by user.
 */
@Composable
private fun CustomPatternItemCard(
    pattern: ShiftPattern,
    isActive: Boolean,
    onActivate: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = AppTheme.colors
    val selectedCardBg = colors.primaryAccent
        .copy(alpha = if (colors.isDark) 0.22f else 0.12f)
        .compositeOver(colors.cardBg)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_pattern_card_${pattern.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isActive) selectedCardBg else colors.cardBg,
        border = if (isActive) null else BorderStroke(0.8.dp, colors.cardBorder),
        tonalElevation = 0.dp,
        shadowElevation = if (colors.isDark) 0.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EventRepeat,
                        contentDescription = null,
                        tint = if (isActive) colors.primaryAccent else colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = pattern.shiftName,
                                style = MaterialTheme.typography.titleSmall,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isActive) colors.primaryAccent else colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isActive) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = colors.primaryAccent.copy(alpha = 0.14f).compositeOver(selectedCardBg)
                                ) {
                                    Text(
                                        text = "فعال",
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(1.dp))

                        Text(
                            text = "چرخه ${pattern.cycle.size.toPersianDigits()} روزه: ${pattern.summaryText}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            fontSize = 10.5.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "ویرایش",
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "حذف",
                            tint = colors.danger,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (pattern.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = pattern.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    fontSize = 10.8.sp,
                    lineHeight = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(5.dp))

            // Start Date label
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "شروع از: ${pattern.startDate.day.toPersianDigits()} ${pattern.startDate.monthName} ${pattern.startDate.year.toPersianDigits()}",
                    fontSize = 10.sp,
                    color = colors.textMuted
                )
            }

            // Custom cycle preview strip
            Spacer(modifier = Modifier.height(7.dp))
            CustomCyclePreviewStrip(cycle = pattern.cycle)

            // Action: Activate Button if not active
            if (!isActive) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onActivate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.primaryAccent)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = colors.primaryAccent
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "فعال کردن این الگو",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primaryAccent
                    )
                }
            }
        }
    }
}

/**
 * Compact rounded pill visual strip for custom pattern cycle days.
 */
@Composable
private fun CustomCyclePreviewStrip(cycle: List<ShiftType>) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        cycle.forEachIndexed { index, shift ->
            val (pillBg, pillFg) = colors.shiftPillColors(shift.category)
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(28.dp),
                shape = RoundedCornerShape(7.dp),
                color = pillBg,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 2.dp, horizontal = 1.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = (index + 1).toPersianDigits(),
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = pillFg.copy(alpha = 0.8f),
                        maxLines = 1,
                        softWrap = false,
                        style = MaterialTheme.typography.labelSmall.copy(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            textAlign = TextAlign.Center
                        )
                    )
                    Text(
                        text = shift.title.take(1),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = pillFg,
                        maxLines = 1,
                        softWrap = false,
                        style = MaterialTheme.typography.labelSmall.copy(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        }
    }
}

/**
 * CTA Card for creating a new custom shift pattern.
 */
@Composable
private fun CreateCustomPatternCtaCard(
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = AppTheme.colors.cardBg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = "ایجاد الگوی سفارشی",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "برای برنامه کاری خود یک چرخه اختصاصی بسازید",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
            }

            Button(
                onClick = onClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.heightIn(min = 48.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("ساخت الگو", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * Read-Only Dialog displaying deep information about a fixed shift preset.
 */
@Composable
private fun FixedShiftDetailsDialog(
    type: MainShiftType,
    onDismiss: () -> Unit,
    onSelect: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(18.dp),
        title = {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = type.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "ثابت",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = type.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = type.description,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Locked notification box
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "این شیفت جزو شیفت‌های پایه و استاندارد سیستم است و منطق، ترتیب روزها و محاسبات آن غیرقابل تغییر یا حذف می‌باشد.",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Reference note for 1405
                if (type == MainShiftType.IRREGULAR_THREE_SHIFT) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    ) {
                        Text(
                            text = "محاسبه دقیق روزهای این شیفت مستقیماً بر اساس تقویم مرجع سال ۱۴۰۵ برای هر ۴ گروه (A، B، C، D) انجام می‌پذیرد.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(10.dp),
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSelect,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("انتخاب و فعال‌سازی این شیفت")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("بستن")
            }
        }
    )
}

/**
 * Custom Pattern Builder Modal (ایجاد / ویرایش الگوی شیفت).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomPatternBuilderDialog(
    initialPattern: ShiftPattern?,
    onDismiss: () -> Unit,
    onSave: (ShiftPattern) -> Unit
) {
    val isEditMode = initialPattern != null

    var patternName by remember { mutableStateOf(initialPattern?.shiftName ?: "") }
    var description by remember { mutableStateOf(initialPattern?.description ?: "") }
    var cycleLength by remember { mutableIntStateOf(initialPattern?.cycle?.size ?: 4) }
    var startDate by remember { mutableStateOf(initialPattern?.startDate ?: JalaliDate.today()) }
    var autoActivate by remember { mutableStateOf(initialPattern?.isActive ?: true) }

    // Start with existing cycle or default DAY, DAY, REST, REST
    var cycleDays by remember {
        mutableStateOf(
            if (initialPattern != null && initialPattern.cycle.isNotEmpty()) {
                initialPattern.cycle.toMutableList()
            } else {
                mutableListOf(ShiftType.DAY, ShiftType.DAY, ShiftType.REST, ShiftType.REST)
            }
        )
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Adjust list size when cycleLength changes
    fun updateCycleLength(newLength: Int) {
        val clamped = newLength.coerceIn(1, 30)
        cycleLength = clamped
        val current = cycleDays.toMutableList()
        if (clamped > current.size) {
            while (current.size < clamped) {
                current.add(ShiftType.REST)
            }
        } else if (clamped < current.size) {
            while (current.size > clamped) {
                current.removeAt(current.size - 1)
            }
        }
        cycleDays = current
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
        title = {
            Column {
                Text(
                    text = if (isEditMode) "ویرایش الگوی شیفت" else "ایجاد الگوی شیفت جدید",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "چرخه کاری موردنظر خود را تعریف کنید",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Step 1: نام الگو
                Text(
                    text = "۱. مشخصات الگو",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = patternName,
                    onValueChange = {
                        patternName = it
                        errorMessage = null
                    },
                    label = { Text("نام الگو (اختیاری)") },
                    placeholder = { Text("مثلاً: شیفت واحد فنی") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("توضیحات (اختیاری)") },
                    placeholder = { Text("مثلاً: الگوی ۲ کار و ۲ استراحت") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = AppTheme.colors.divider, thickness = 0.75.dp)

                // Step 2: تعیین طول چرخه
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "۲. طول چرخه کاری",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "تعداد روزهای یک دوره کامل",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Stepper (- / +)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    if (cycleLength > 1) updateCycleLength(cycleLength - 1)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("-", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        ) {
                            Text(
                                text = "${cycleLength.toPersianDigits()} روز",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    if (cycleLength < 30) updateCycleLength(cycleLength + 1)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("+", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }

                // Quick presets for cycle length
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    listOf(4, 6, 8, 12, 14).forEach { size ->
                        val isPicked = cycleLength == size
                        AppCompactChip(
                            text = "${size.toPersianDigits()} روزه",
                            selected = isPicked,
                            onClick = { updateCycleLength(size) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                HorizontalDivider(color = AppTheme.colors.divider, thickness = 0.75.dp)

                // Step 3: تعریف وضعیت هر روز
                Text(
                    text = "۳. تعیین شیفت روزهای چرخه",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (i in 0 until cycleLength) {
                        val currentShift = cycleDays.getOrElse(i) { ShiftType.REST }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AppTheme.colors.cardSubtleBg,
                            border = BorderStroke(0.85.dp, AppTheme.colors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = currentShift.color,
                                        modifier = Modifier.size(10.dp)
                                    ) {}
                                    Text(
                                        text = "روز ${(i + 1).toPersianDigits()}:",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    listOf(
                                        ShiftType.DAY,
                                        ShiftType.EVENING,
                                        ShiftType.NIGHT,
                                        ShiftType.REST
                                    ).forEach { type ->
                                        val isChosen = currentShift.code == type.code
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(7.dp))
                                                .clickable {
                                                    val copy = cycleDays.toMutableList()
                                                    if (i < copy.size) {
                                                        copy[i] = type
                                                    } else {
                                                        while (copy.size <= i) copy.add(ShiftType.REST)
                                                        copy[i] = type
                                                    }
                                                    cycleDays = copy
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(7.dp),
                                                color = if (isChosen) type.color else type.color.copy(alpha = 0.12f),
                                                modifier = Modifier.heightIn(min = 28.dp)
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 7.dp)
                                                ) {
                                                    Text(
                                                        text = when (type.category) {
                                                            ShiftCategory.DAY -> "روز"
                                                            ShiftCategory.EVENING -> "عصر"
                                                            ShiftCategory.NIGHT -> "شب"
                                                            ShiftCategory.REST -> "استراحت"
                                                        },
                                                        color = if (isChosen) com.example.ui.theme.readableOnColor(type.color) else type.color,
                                                        fontSize = 9.5.sp,
                                                        fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = AppTheme.colors.divider, thickness = 0.75.dp)

                // Step 4: تاریخ شروع الگو
                Text(
                    text = "۴. تاریخ شروع الگو",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AppTheme.colors.cardSubtleBg,
                    border = BorderStroke(0.85.dp, AppTheme.colors.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showDatePicker = true }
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${startDate.day.toPersianDigits()} ${startDate.monthName} ${startDate.year.toPersianDigits()}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = "تغییر تاریخ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Step 5: فعال‌سازی خودکار
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { autoActivate = !autoActivate }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = autoActivate,
                        onCheckedChange = { autoActivate = it },
                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "فعال‌سازی فوری این الگو پس از ذخیره",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Error message banner if any
                errorMessage?.let { error ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (cycleDays.isEmpty()) {
                        errorMessage = "طول چرخه باید حداقل ۱ روز باشد."
                        return@Button
                    }

                    // Smart name fallback if user left it blank
                    val finalName = if (patternName.isNotBlank()) {
                        patternName.trim()
                    } else {
                        val workDays = cycleDays.count { it.isWork }
                        val restDays = cycleDays.count { !it.isWork }
                        "الگوی ${cycleLength.toPersianDigits()} روزه ($workDays کار، $restDays استراحت)"
                    }

                    val pattern = ShiftPattern(
                        id = initialPattern?.id ?: 0L,
                        companyName = "الگوی سفارشی",
                        shiftName = finalName,
                        groupCode = initialPattern?.groupCode ?: "A",
                        startDate = startDate,
                        cycle = cycleDays.toList(),
                        description = description.trim(),
                        colorHex = 0xFF3F51B5,
                        isActive = autoActivate
                    )

                    onSave(pattern)
                },
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (isEditMode) "بروزرسانی الگو" else "ذخیره الگو")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        }
    )

    if (showDatePicker) {
        PersianDatePickerDialog(
            initialDate = startDate,
            onDateSelected = { picked ->
                startDate = picked
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}
