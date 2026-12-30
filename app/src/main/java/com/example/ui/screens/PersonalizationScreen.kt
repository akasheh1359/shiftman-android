package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Filter1
import androidx.compose.material.icons.filled.Filter2
import androidx.compose.material.icons.filled.Filter3
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.calendar.toPersianDigits
import com.example.core.haptic.HapticIntensity
import com.example.core.haptic.HapticPreferences
import com.example.core.haptic.rememberHapticManager
import com.example.ui.components.AppBadge
import com.example.ui.components.AppCard
import com.example.ui.components.AppScreenHeader
import com.example.ui.components.AppSectionHeader
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppTheme
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.FontSizeOption
import com.example.ui.theme.FontWeightPreset
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.previewPalette

@Composable
fun PersonalizationScreen(
    themeMode: ThemeMode,
    themeStyle: AppThemeStyle,
    appFont: AppFont,
    fontSizeOption: FontSizeOption,
    fontWeightPreset: FontWeightPreset,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectThemeStyle: (AppThemeStyle) -> Unit,
    onSelectAppFont: (AppFont) -> Unit,
    onSelectFontSize: (FontSizeOption) -> Unit,
    onSelectFontWeightPreset: (FontWeightPreset) -> Unit,
    onResetDefaults: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val colors = AppTheme.colors
    val hapticManager = rememberHapticManager()
    val hapticPreferences = remember(context) { HapticPreferences.getInstance(context) }
    val isHapticEnabled by hapticPreferences.isHapticEnabled.collectAsState()
    val hapticIntensity by hapticPreferences.hapticIntensity.collectAsState()

    val isSystemDark = isSystemInDarkTheme()
    val effectiveIsDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.screenBg)
            .testTag("personalization_screen")
    ) {
        AppScreenHeader(
            title = "شخصی‌سازی",
            subtitle = "تنظیم تم، فونت، خوانایی و بازخورد لمسی",
            onBack = onBack,
            trailingContent = {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(9.dp))
                        .clickable {
                            hapticManager.performSelectionFeedback()
                            onResetDefaults()
                            Toast.makeText(context, "تنظیمات شخصی‌سازی به حالت پیش‌فرض بازگشت", Toast.LENGTH_SHORT).show()
                        }
                        .testTag("personalization_reset_header_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = colors.onHero.copy(alpha = 0.14f),
                        border = BorderStroke(0.85.dp, colors.onHero.copy(alpha = 0.28f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = "بازنشانی",
                                tint = colors.onHero,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "پیش‌فرض",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onHero,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. LIVE PREVIEW CARD
            LivePersonalizationPreviewCard(
                themeStyle = themeStyle,
                themeMode = themeMode,
                appFont = appFont,
                fontSizeOption = fontSizeOption,
                fontWeightPreset = fontWeightPreset
            )

            // 2. THEME MODE & COLOR PALETTE
            AppCard(contentPadding = PaddingValues(12.dp)) {
                AppSectionHeader(
                    title = "تم رنگی و حالت نمایش",
                    subtitle = "اعمال هماهنگ روی تمام صفحات برنامه",
                    icon = Icons.Default.Palette,
                    accentColor = colors.primaryAccent
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Mode Switcher: Light / Dark / System
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val isSelected = themeMode == mode
                        val modeIcon = when (mode) {
                            ThemeMode.LIGHT -> Icons.Default.LightMode
                            ThemeMode.DARK -> Icons.Default.DarkMode
                            ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                        }
                        Surface(
                            onClick = {
                                hapticManager.performSelectionFeedback()
                                onSelectThemeMode(mode)
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) colors.selectedBg else colors.cardSubtleBg,
                            border = BorderStroke(
                                width = if (isSelected) 1.05.dp else 0.75.dp,
                                color = if (isSelected) colors.selectedBorder else colors.cardBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("theme_mode_${mode.name}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = modeIcon,
                                    contentDescription = null,
                                    tint = if (isSelected) colors.primaryAccent else colors.textSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = mode.title.substringBefore(" "),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) colors.primaryAccent else colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                Spacer(modifier = Modifier.height(12.dp))

                // 2-Column Palette Grid for the 7 Curated Themes
                val themes = AppThemeStyle.entries
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in themes.indices step 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val style1 = themes[i]
                            ThemePaletteCard(
                                style = style1,
                                isDarkPreview = effectiveIsDark,
                                isSelected = themeStyle == style1,
                                onClick = {
                                    hapticManager.performSelectionFeedback()
                                    onSelectThemeStyle(style1)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            if (i + 1 < themes.size) {
                                val style2 = themes[i + 1]
                                ThemePaletteCard(
                                    style = style2,
                                    isDarkPreview = effectiveIsDark,
                                    isSelected = themeStyle == style2,
                                    onClick = {
                                        hapticManager.performSelectionFeedback()
                                        onSelectThemeStyle(style2)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // 3. FONT SIZE SCALE (4 Steps)
            AppCard(contentPadding = PaddingValues(12.dp)) {
                AppSectionHeader(
                    title = "اندازه نوشته‌ها",
                    subtitle = "تنظیم متناسب تیترها، متون و اعداد",
                    icon = Icons.Default.FormatSize,
                    accentColor = colors.primaryAccent
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val sizeRows = FontSizeOption.entries.chunked(2)
                    sizeRows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { option ->
                                val isSelected = fontSizeOption == option
                                val pctLabel = "${(option.scale * 100).toInt().toPersianDigits()}٪"
                                Surface(
                                    onClick = {
                                        hapticManager.performSelectionFeedback()
                                        onSelectFontSize(option)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) colors.selectedBg else colors.cardSubtleBg,
                                    border = BorderStroke(
                                        width = if (isSelected) 1.05.dp else 0.75.dp,
                                        color = if (isSelected) colors.selectedBorder else colors.cardBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("font_size_${option.name}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = option.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) colors.primaryAccent else colors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = option.subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(7.dp),
                                            color = if (isSelected) colors.primaryAccent else colors.cardBg,
                                            border = if (!isSelected) BorderStroke(0.75.dp, colors.cardBorder) else null
                                        ) {
                                            Text(
                                                text = pctLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) colors.onPrimaryAccent else colors.textSecondary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. TYPOGRAPHY WEIGHT / READABILITY PRESET
            AppCard(contentPadding = PaddingValues(12.dp)) {
                AppSectionHeader(
                    title = "وزن و خوانایی نوشته‌ها",
                    subtitle = "تنظیم ضخامت تیترها، متون و اعداد",
                    icon = Icons.Default.FormatBold,
                    accentColor = colors.primaryAccent
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FontWeightPreset.entries.forEach { preset ->
                        val isSelected = fontWeightPreset == preset
                        val sampleWeight = if (preset == FontWeightPreset.READABLE) FontWeight.Bold else FontWeight.Medium
                        Surface(
                            onClick = {
                                hapticManager.performSelectionFeedback()
                                onSelectFontWeightPreset(preset)
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) colors.selectedBg else colors.cardSubtleBg,
                            border = BorderStroke(
                                width = if (isSelected) 1.05.dp else 0.75.dp,
                                color = if (isSelected) colors.selectedBorder else colors.cardBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .testTag("font_weight_${preset.name}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = preset.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = sampleWeight,
                                        color = if (isSelected) colors.primaryAccent else colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = preset.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 5. FONT FAMILY SELECTION WITH LIVE SAMPLES
            AppCard(contentPadding = PaddingValues(12.dp)) {
                AppSectionHeader(
                    title = "انتخاب فونت برنامه",
                    subtitle = "اعمال فوری روی تمام صفحات و اعداد",
                    icon = Icons.Default.FormatSize,
                    accentColor = colors.primaryAccent
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppFont.entries.forEach { font ->
                        FontPreviewOptionCard(
                            font = font,
                            isSelected = appFont == font,
                            weightPreset = fontWeightPreset,
                            onClick = {
                                hapticManager.performSuccessFeedback()
                                onSelectAppFont(font)
                            }
                        )
                    }
                }
            }

            // 6. HAPTIC FEEDBACK CONTROLS
            AppCard(contentPadding = PaddingValues(12.dp)) {
                AppSectionHeader(
                    title = "بازخورد لمسی (لرزش)",
                    subtitle = "لرزش ظریف هنگام لمس دکمه‌ها و منوها",
                    icon = Icons.Default.Vibration,
                    accentColor = colors.warning
                )
                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.cardSubtleBg,
                    border = BorderStroke(0.75.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable {
                                val newState = !isHapticEnabled
                                hapticPreferences.setHapticEnabled(newState)
                                if (newState) {
                                    hapticManager.performTestFeedback()
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("personalization_haptic_toggle_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = "فعال‌سازی بازخورد لمسی",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (isHapticEnabled) "بازخورد لمسی در تمام بخش‌ها فعال است" else "لرزش لمسی در کل برنامه غیرفعال است",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Switch(
                            checked = isHapticEnabled,
                            onCheckedChange = { newState ->
                                hapticPreferences.setHapticEnabled(newState)
                                if (newState) {
                                    hapticManager.performTestFeedback()
                                }
                            },
                            modifier = Modifier.testTag("personalization_haptic_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onPrimaryAccent,
                                checkedTrackColor = colors.primaryAccent
                            )
                        )
                    }
                }

                AnimatedVisibility(visible = isHapticEnabled) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "شدت بازخورد لمسی",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HapticIntensity.entries.forEach { level ->
                                val isSelected = hapticIntensity == level
                                Surface(
                                    onClick = {
                                        hapticPreferences.setHapticIntensity(level)
                                        hapticManager.performTestFeedback(level)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) colors.selectedBg else colors.cardSubtleBg,
                                    border = BorderStroke(
                                        width = if (isSelected) 1.05.dp else 0.75.dp,
                                        color = if (isSelected) colors.selectedBorder else colors.cardBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("haptic_intensity_${level.name}")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 6.dp, vertical = 7.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = when (level) {
                                                HapticIntensity.MILD -> Icons.Default.Filter1
                                                HapticIntensity.MEDIUM -> Icons.Default.Filter2
                                                HapticIntensity.STRONG -> Icons.Default.Filter3
                                            },
                                            contentDescription = null,
                                            tint = if (isSelected) colors.primaryAccent else colors.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = level.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                            color = if (isSelected) colors.primaryAccent else colors.textPrimary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = level.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textSecondary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                hapticManager.performTestFeedback()
                                Toast.makeText(
                                    context,
                                    "بازخورد لمسی با شدت «${hapticIntensity.title}» آزمایش شد",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("personalization_haptic_test_btn"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primarySoftBg,
                                contentColor = colors.primaryAccent
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TouchApp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "آزمایش بازخورد لمسی",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Bottom Reset Button
            OutlinedButton(
                onClick = {
                    hapticManager.performSuccessFeedback()
                    onResetDefaults()
                    Toast.makeText(context, "تنظیمات شخصی‌سازی بازنشانی شد", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("personalization_reset_btn"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.85.dp, colors.cardBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textPrimary)
            ) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "بازگشت به تنظیمات پیش‌فرض ظاهر و فونت",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun LivePersonalizationPreviewCard(
    themeStyle: AppThemeStyle,
    themeMode: ThemeMode,
    appFont: AppFont,
    fontSizeOption: FontSizeOption,
    fontWeightPreset: FontWeightPreset
) {
    val colors = AppTheme.colors
    val titleWeight = if (fontWeightPreset == FontWeightPreset.READABLE) FontWeight.Bold else FontWeight.SemiBold
    val bodyWeight = if (fontWeightPreset == FontWeightPreset.READABLE) FontWeight.Medium else FontWeight.Normal

    AppCard(
        containerColor = colors.cardBg,
        borderColor = colors.primaryAccent.copy(alpha = 0.35f),
        borderWidth = 1.dp,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.testTag("personalization_live_preview_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Visibility,
                    contentDescription = null,
                    tint = colors.primaryAccent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "پیش‌نمایش زنده",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }
            AppBadge(
                text = "${themeStyle.title} • ${fontSizeOption.title}",
                color = colors.primaryAccent
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Mini Mockup Card reflecting current theme + font + weight + scale
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.cardSubtleBg,
            border = BorderStroke(0.85.dp, colors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Mini Header Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(colors.heroStart, colors.heroEnd))
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "امروز شیفت صبح دارید",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = appFont.family,
                                fontWeight = titleWeight
                            ),
                            color = colors.onHero,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.WbSunny,
                            contentDescription = null,
                            tint = colors.onHero,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Mini Body & KPI row
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "گزارش عملکرد ماهانه آماده بررسی و خروجی است.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = appFont.family,
                            fontWeight = bodyWeight
                        ),
                        color = colors.textPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تاریخ: ۱۴۰۵/۰۹/۲۷",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = appFont.family,
                                fontWeight = bodyWeight
                            ),
                            color = colors.textSecondary
                        )
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = colors.primaryAccent
                        ) {
                            Text(
                                text = "۱۲۳۴۵۶۷۸۹۰",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = appFont.family,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colors.onPrimaryAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = "قلم فعال: ${appFont.title} • حالت: ${themeMode.title}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemePaletteCard(
    style: AppThemeStyle,
    isDarkPreview: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColors = AppTheme.colors
    val preview = remember(style, isDarkPreview) { style.previewPalette(isDarkPreview) }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) activeColors.selectedBg else activeColors.cardSubtleBg,
        border = BorderStroke(
            width = if (isSelected) 1.1.dp else 0.75.dp,
            color = if (isSelected) activeColors.selectedBorder else activeColors.cardBorder
        ),
        shadowElevation = 0.dp,
        modifier = modifier
            .heightIn(min = 90.dp)
            .testTag("theme_card_${style.name}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Mini UI preview strip
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = preview.screenBg,
                border = BorderStroke(0.75.dp, preview.textPrimary.copy(alpha = 0.14f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .background(
                                Brush.horizontalGradient(listOf(preview.heroStart, preview.heroEnd))
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(preview.primary)
                        )
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = preview.cardBg,
                            modifier = Modifier
                                .weight(1f)
                                .height(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(preview.textPrimary.copy(alpha = 0.65f))
                                )
                                Box(
                                    modifier = Modifier
                                        .width(12.dp)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(preview.secondary)
                                )
                            }
                        }
                    }
                }
            }

            // Title + Selection check
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = style.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) activeColors.primaryAccent else activeColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = style.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = activeColors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) activeColors.primaryAccent else Color.Transparent)
                        .border(
                            width = 1.4.dp,
                            color = if (isSelected) activeColors.primaryAccent else activeColors.cardBorder,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "انتخاب شده",
                            tint = activeColors.onPrimaryAccent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FontPreviewOptionCard(
    font: AppFont,
    isSelected: Boolean,
    weightPreset: FontWeightPreset,
    onClick: () -> Unit
) {
    val colors = AppTheme.colors
    val titleWeight = if (weightPreset == FontWeightPreset.READABLE) FontWeight.Bold else FontWeight.SemiBold
    val bodyWeight = if (weightPreset == FontWeightPreset.READABLE) FontWeight.Medium else FontWeight.Normal

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) colors.selectedBg else colors.cardSubtleBg,
        border = BorderStroke(
            width = if (isSelected) 1.1.dp else 0.75.dp,
            color = if (isSelected) colors.selectedBorder else colors.cardBorder
        ),
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("font_card_${font.name}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = font.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = font.family),
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) colors.primaryAccent else colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    AppBadge(
                        text = font.badge,
                        color = if (isSelected) colors.primaryAccent else colors.textSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) colors.primaryAccent else Color.Transparent)
                        .border(
                            width = 1.4.dp,
                            color = if (isSelected) colors.primaryAccent else colors.cardBorder,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "انتخاب شده",
                            tint = colors.onPrimaryAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Realistic Multi-line Sample rendered in that font family
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) colors.cardBg.copy(alpha = 0.72f) else colors.cardBg,
                border = null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "امروز شیفت صبح دارید",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = font.family,
                            fontWeight = titleWeight
                        ),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "گزارش عملکرد ماهانه • ۱۴۰۵/۰۹/۲۷",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = font.family,
                            fontWeight = bodyWeight
                        ),
                        color = colors.textSecondary
                    )
                    Text(
                        text = "۱۲۳۴۵۶۷۸۹۰  •  ${font.subtitle}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = font.family,
                            fontWeight = FontWeight.Medium
                        ),
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
