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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.isAppInDarkTheme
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

    val isDark = isAppInDarkTheme()
    val lightGreenPrimary = if (isDark) MaterialTheme.colorScheme.primary else Color(0xFF10B981)
    val lightGreenContainer = if (isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else Color(0xFFECFDF5)
    val darkGreenText = if (isDark) MaterialTheme.colorScheme.primary else Color(0xFF047857)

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
                .background(Color.Black.copy(alpha = 0.55f))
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
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(enabled = false) {}, // consume click
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                    shadowElevation = 16.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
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
                                    shape = CircleShape,
                                    color = lightGreenContainer,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = lightGreenPrimary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }

                                Column {
                                    Text(
                                        text = if (isInitialOnboarding) "به شیفت‌نگار خوش آمدید" else "تغییر نوع شیفت کاری",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = "نوع نوبت‌کاری خود را انتخاب کنید",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            if (!isInitialOnboarding) {
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "بستن",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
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

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedPreset = preset }
                                        .testTag("preset_card_${preset.id}"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) {
                                            lightGreenContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                        }
                                    ),
                                    border = if (isSelected) {
                                        BorderStroke(2.dp, lightGreenPrimary)
                                    } else {
                                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    }
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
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
                                                    size = 40.dp,
                                                    iconSize = 20.dp,
                                                    shapeRadius = 12.dp
                                                )

                                                Spacer(modifier = Modifier.width(12.dp))

                                                Column {
                                                    Text(
                                                        text = preset.title,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (isSelected) darkGreenText else MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                    Text(
                                                        text = preset.subtitle,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        fontSize = 11.sp,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }

                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { selectedPreset = preset },
                                                colors = androidx.compose.material3.RadioButtonDefaults.colors(
                                                    selectedColor = lightGreenPrimary
                                                ),
                                                modifier = Modifier.size(24.dp)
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
                                                    color = darkGreenText,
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
                                                                    fontWeight = if (isGrpSel) FontWeight.Bold else FontWeight.Normal,
                                                                    maxLines = 1,
                                                                    softWrap = false
                                                                )
                                                            },
                                                            shape = RoundedCornerShape(8.dp),
                                                            colors = FilterChipDefaults.filterChipColors(
                                                                selectedContainerColor = lightGreenPrimary,
                                                                selectedLabelColor = if (isDark) MaterialTheme.colorScheme.onPrimary else Color.White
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

                        Spacer(modifier = Modifier.height(16.dp))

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
                                        .height(46.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.2.dp, (if (isDark) MaterialTheme.colorScheme.outlineVariant else lightGreenPrimary).copy(alpha = if (isDark) 0.6f else 0.5f)),
                                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                        contentColor = if (isDark) MaterialTheme.colorScheme.onSurface else darkGreenText
                                    )
                                ) {
                                    Text(
                                        text = "انصراف",
                                        fontWeight = FontWeight.Bold,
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
                                    .height(46.dp)
                                    .testTag("confirm_shift_selection_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = lightGreenPrimary,
                                    contentColor = if (isDark) MaterialTheme.colorScheme.onPrimary else Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = if (isDark) MaterialTheme.colorScheme.onPrimary else Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isInitialOnboarding) "تأیید و شروع برنامه" else "ثبت تغییر شیفت",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Custom Shift Pattern Action Button (پایین و آخر کادر)
                        Surface(
                            onClick = onCreateCustomPattern,
                            shape = RoundedCornerShape(14.dp),
                            color = if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f) else lightGreenContainer,
                            border = BorderStroke(1.2.dp, if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f) else lightGreenPrimary),
                            shadowElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .testTag("create_custom_shift_pattern_welcome_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = lightGreenPrimary,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = if (isDark) MaterialTheme.colorScheme.onPrimary else Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ایجاد الگوی شیفت جدید",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = darkGreenText,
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
    val items: List<Pair<String, Color>> = when (preset) {
        GenericPresetType.ROTATION_2_2_1_2_1 -> listOf(
            "روز" to Color(0xFFF59E0B),
            "روز" to Color(0xFFF59E0B),
            "عصر" to Color(0xFFEA580C),
            "عصر" to Color(0xFFEA580C),
            "استراحت" to Color(0xFF0284C7),
            "شب" to Color(0xFF4F46E5),
            "شب" to Color(0xFF4F46E5),
            "استراحت" to Color(0xFF0284C7)
        )
        GenericPresetType.ROTATION_2_2_2_2 -> listOf(
            "روز" to Color(0xFFF59E0B),
            "روز" to Color(0xFFF59E0B),
            "عصر" to Color(0xFFEA580C),
            "عصر" to Color(0xFFEA580C),
            "شب" to Color(0xFF4F46E5),
            "شب" to Color(0xFF4F46E5),
            "استراحت" to Color(0xFF0284C7),
            "استراحت" to Color(0xFF0284C7)
        )
        GenericPresetType.ROTATION_12_24_48 -> listOf(
            "روز ۱۲س" to Color(0xFFF59E0B),
            "شب ۱۲س" to Color(0xFF4F46E5),
            "استراحت ۲۴" to Color(0xFF0284C7),
            "استراحت ۴۸" to Color(0xFF0284C7)
        )
        GenericPresetType.GENERAL_DAY_SHIFT -> listOf(
            "شنبه" to Color(0xFF10B981),
            "۱شنبه" to Color(0xFF10B981),
            "۲شنبه" to Color(0xFF10B981),
            "۳شنبه" to Color(0xFF10B981),
            "۴شنبه" to Color(0xFF10B981),
            "پنج‌شنبه" to Color(0xFF10B981),
            "جمعه (تعطیل)" to Color(0xFFE11D48)
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (label, color) ->
            Surface(
                color = color,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(22.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = label,
                        color = Color.White,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        }
    }
}
