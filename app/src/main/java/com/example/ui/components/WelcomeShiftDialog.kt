package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AppTheme
import com.example.core.shift.GenericPresetType
import com.example.core.shift.ShiftGroup

/**
 * Modern M3 Welcome & Shift Selection Dialog.
 * Used for first-run onboarding and when user selects "تغییر نوع شیفت" in settings.
 *
 * Implements the 4 standard shifts:
 * 1. سه نوبتی نامنظم (گروه‌های A, B, C, D)
 * 2. جنرال شیفت / روزکار دائم
 * 3. نوبتکاری ۲-۲-۲-۲
 * 4. نوبتکاری ۱۲-۲۴-۴۸
 */
@Composable
fun WelcomeShiftDialog(
    isInitialOnboarding: Boolean = true,
    currentPresetId: String = "2_2_1_2_1",
    onConfirmSelection: (preset: GenericPresetType, selectedGroup: String) -> Unit,
    onCreateCustomPattern: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    var selectedPreset by remember(currentPresetId) {
        mutableStateOf(GenericPresetType.fromId(currentPresetId))
    }
    var selectedGroup by remember { mutableStateOf("A") }

    val appColors = AppTheme.colors
    val isDark = appColors.isDark
    val accentPrimary = appColors.primaryAccent
    val accentContainer = appColors.primarySoftBg
    val accentText = appColors.onPrimarySoft

    Dialog(
        onDismissRequest = {
            if (!isInitialOnboarding) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = !isInitialOnboarding,
            dismissOnClickOutside = !isInitialOnboarding,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .clickable(enabled = !isInitialOnboarding, onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 480.dp),
                contentAlignment = Alignment.Center
            ) {
                val maxAllowedHeight = maxHeight * 0.86f
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxAllowedHeight)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(enabled = false) {}, // consume click
                    shape = RoundedCornerShape(18.dp),
                    color = appColors.cardBg,
                    tonalElevation = 2.dp,
                    shadowElevation = 6.dp,
                    border = BorderStroke(0.85.dp, appColors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        // Header Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = accentContainer,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = accentPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Column {
                                    Text(
                                        text = if (isInitialOnboarding) "به شیفت‌نگار خوش آمدید" else "تغییر نوع شیفت کاری",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = appColors.textPrimary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = "نوع نوبت‌کاری خود را انتخاب کنید",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = appColors.textSecondary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            if (!isInitialOnboarding) {
                                IconButton(onClick = onDismiss) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "بستن",
                                        tint = appColors.textSecondary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Scrollable list of shift preset types
                        Column(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GenericPresetType.entries.forEach { preset ->
                                val isSelected = selectedPreset == preset

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedPreset = preset }
                                        .testTag("preset_card_${preset.id}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) {
                                        accentContainer
                                    } else {
                                        appColors.cardSubtleBg
                                    },
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp,
                                    border = if (isSelected) {
                                        BorderStroke(1.5.dp, appColors.selectedBorder)
                                    } else {
                                        BorderStroke(0.85.dp, appColors.cardBorder)
                                    }
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                val palette = when (preset) {
                                                    GenericPresetType.ROTATION_2_2_1_2_1 -> Modern3DIcons.ShiftDay
                                                    GenericPresetType.ROTATION_2_2_2_2 -> Modern3DIcons.ShiftEvening
                                                    GenericPresetType.ROTATION_12_24_48 -> Modern3DIcons.ShiftNight
                                                    GenericPresetType.GENERAL_DAY_SHIFT -> Modern3DIcons.Overtime
                                                }

                                                Modern3DIcon(
                                                    icon = preset.icon,
                                                    palette = palette,
                                                    size = 38.dp,
                                                    iconSize = 19.dp,
                                                    shapeRadius = 10.dp
                                                )

                                                Spacer(modifier = Modifier.width(12.dp))

                                                Column {
                                                    Text(
                                                        text = preset.title,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (isSelected) accentText else appColors.textPrimary,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                    Text(
                                                        text = preset.subtitle,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = appColors.textSecondary,
                                                        fontSize = 11.sp,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }

                                            RadioButton(
                                                selected = isSelected,
                                                onClick = null,
                                                colors = androidx.compose.material3.RadioButtonDefaults.colors(
                                                    selectedColor = accentPrimary
                                                )
                                            )
                                        }

                                        // Visual Shift Cycle Preview Strip
                                        Spacer(modifier = Modifier.height(10.dp))
                                        ShiftCyclePreviewStrip(preset = preset)

                                        // Group selection chips if Irregular Three Shift (سه نوبتی نامنظم)
                                        AnimatedVisibility(
                                            visible = isSelected && preset == GenericPresetType.ROTATION_2_2_1_2_1,
                                            enter = fadeIn(),
                                            exit = fadeOut()
                                        ) {
                                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                                Text(
                                                    text = "انتخاب گروه کاری شما (مطابق تقویم سال ۱۴۰۵):",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = accentText,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    ShiftGroup.entries.forEach { grp ->
                                                        val isGrpSel = selectedGroup.equals(grp.code, ignoreCase = true)
                                                        FilterChip(
                                                            selected = isGrpSel,
                                                            onClick = { selectedGroup = grp.code },
                                                            label = {
                                                                Text(
                                                                    text = "${grp.code} (${grp.letterFa})",
                                                                    fontSize = 11.sp,
                                                                    fontWeight = if (isGrpSel) FontWeight.SemiBold else FontWeight.Normal,
                                                                    maxLines = 1,
                                                                    softWrap = false
                                                                )
                                                            },
                                                            shape = RoundedCornerShape(8.dp),
                                                            colors = FilterChipDefaults.filterChipColors(
                                                                selectedContainerColor = accentPrimary,
                                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                                            ),
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (isSelected && preset == GenericPresetType.GENERAL_DAY_SHIFT) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "برنامه روزکار دائم فعال می‌شود؛ روزهای عادی روزکار، جمعه‌ها و تعطیلات رسمی استراحت خواهند بود.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Bottom Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isInitialOnboarding) {
                                androidx.compose.material3.OutlinedButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.85.dp, appColors.cardBorder),
                                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                        contentColor = appColors.textPrimary
                                    )
                                ) {
                                    Text(
                                        text = "انصراف",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    onConfirmSelection(selectedPreset, selectedGroup)
                                },
                                modifier = Modifier
                                    .weight(if (isInitialOnboarding) 1f else 1.4f)
                                    .heightIn(min = 48.dp)
                                    .testTag("confirm_shift_selection_button"),
                                shape = RoundedCornerShape(14.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentPrimary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isInitialOnboarding) "تأیید و شروع برنامه" else "ثبت تغییر شیفت",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Custom Shift Pattern Action Button (پایین و آخر کادر)
                        Surface(
                            onClick = onCreateCustomPattern,
                            shape = RoundedCornerShape(10.dp),
                            color = if (isDark) appColors.cardSubtleBg else accentContainer,
                            border = BorderStroke(0.85.dp, if (isDark) appColors.cardBorder else accentPrimary.copy(alpha = 0.45f)),
                            shadowElevation = 0.dp,
                            tonalElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .testTag("create_custom_shift_pattern_welcome_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = accentPrimary,
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ایجاد الگوی شیفت جدید",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accentText,
                                    maxLines = 1,
                                    softWrap = false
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
 * Visual sequence preview strip showing the rhythm of work days and rest days for each preset.
 */
@Composable
fun ShiftCyclePreviewStrip(preset: GenericPresetType) {
    val colors = AppTheme.colors
    val dayPill = colors.shiftDayPillBg to colors.shiftDayPillText
    val evePill = colors.shiftEveningPillBg to colors.shiftEveningPillText
    val nightPill = colors.shiftNightPillBg to colors.shiftNightPillText
    val restPill = colors.shiftRestPillBg to colors.shiftRestPillText
    val holidayPill = colors.holidayBg to colors.holiday

    val items: List<Pair<String, Pair<Color, Color>>> = when (preset) {
        GenericPresetType.ROTATION_2_2_1_2_1 -> listOf(
            "روز" to dayPill,
            "روز" to dayPill,
            "عصر" to evePill,
            "عصر" to evePill,
            "استراحت" to restPill,
            "شب" to nightPill,
            "شب" to nightPill,
            "استراحت" to restPill
        )
        GenericPresetType.ROTATION_2_2_2_2 -> listOf(
            "روز" to dayPill,
            "روز" to dayPill,
            "عصر" to evePill,
            "عصر" to evePill,
            "شب" to nightPill,
            "شب" to nightPill,
            "استراحت" to restPill,
            "استراحت" to restPill
        )
        GenericPresetType.ROTATION_12_24_48 -> listOf(
            "روز ۱۲س" to dayPill,
            "شب ۱۲س" to nightPill,
            "استراحت ۲۴" to restPill,
            "استراحت ۴۸" to restPill
        )
        GenericPresetType.GENERAL_DAY_SHIFT -> listOf(
            "شنبه" to dayPill,
            "۱شنبه" to dayPill,
            "۲شنبه" to dayPill,
            "۳شنبه" to dayPill,
            "۴شنبه" to dayPill,
            "پنج‌شنبه" to restPill,
            "جمعه" to holidayPill
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val narrow = maxWidth < 310.dp
        val chipFontSp = if (narrow) 7.5.sp else 8.5.sp
        val chipGap = if (narrow) 2.5.dp else 3.5.dp

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(chipGap),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (label, pair) ->
                val (bg, fg) = pair
                Surface(
                    color = bg,
                    shape = RoundedCornerShape(7.dp),
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(21.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 2.dp)
                    ) {
                        Text(
                            text = label,
                            color = fg,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = chipFontSp,
                                lineHeight = chipFontSp,
                                fontWeight = FontWeight.SemiBold,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }
        }
    }
}
