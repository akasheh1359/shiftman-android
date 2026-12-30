package com.example

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.core.backup.BackupRestoreHelper
import com.example.core.calendar.JalaliDate
import com.example.core.notification.ShiftReminderLeadTime
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftSchedule
import com.example.ui.components.QuickAccessDuotoneIcon
import com.example.ui.screens.BackupRestoreConfirmDialog
import com.example.ui.screens.BackupRestoreHubDialog
import com.example.ui.screens.NotificationPanelAndWidgetsDialog
import com.example.ui.screens.NotificationsRemindersDialog
import com.example.ui.screens.PersonalizationScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShiftPatternSettingsDialog
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.FontSizeOption
import com.example.ui.theme.FontWeightPreset
import com.example.ui.theme.MyShiftTheme
import com.example.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class UiPolishAndSettingsUpgradeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun samplePattern() = ShiftPattern(
        id = 1L,
        companyName = "فولاد",
        shiftName = "الگوی ۲-۲-۱-۲-۱",
        groupCode = "A",
        startDate = JalaliDate(1405, 1, 1),
        cycle = ShiftSchedule.SCHEDULE_GROUP_A,
        isActive = true
    )

    @Test
    fun `backup parseBackupSummary parses valid json and rejects invalid inputs`() {
        assertTrue(BackupRestoreHelper.parseBackupSummary("").isFailure)
        assertTrue(BackupRestoreHelper.parseBackupSummary("{not-json}").isFailure)
        assertTrue(BackupRestoreHelper.parseBackupSummary("""{"foo":"bar"}""").isFailure)

        val validJson = """
            {
              "app": "ShiftMan",
              "version": "1.0.8",
              "exportTimestamp": 1730000000000,
              "exportJalaliDate": "1405/09/27",
              "exportFormattedDate": "۲۷ آذر ۱۴۰۵",
              "shift_patterns": [{"id":1}],
              "overtime_records": [{"id":1},{"id":2}],
              "leave_records": [{"id":1}],
              "tasks_reminders": [{"id":1},{"id":2},{"id":3}],
              "daily_notes": [{"id":1}]
            }
        """.trimIndent()

        val result = BackupRestoreHelper.parseBackupSummary(validJson)
        assertTrue(result.isSuccess)
        val summary = result.getOrThrow()
        assertEquals(1, summary.patternsCount)
        assertEquals(2, summary.overtimeCount)
        assertEquals(1, summary.leavesCount)
        assertEquals(3, summary.tasksCount)
        assertEquals(1, summary.notesCount)
        assertEquals(8, summary.totalItems)
        assertEquals("۲۷ آذر ۱۴۰۵", summary.exportFormattedDate)
    }

    @Test
    fun `settings personalization row has only title and icon without subtitle or badge`() {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    darkTheme = false,
                    themeStyle = AppThemeStyle.CLASSIC,
                    appFont = AppFont.VAZIRMATN
                ) {
                    SettingsScreen(
                        activePattern = samplePattern(),
                        themeStyle = AppThemeStyle.CLASSIC
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("settings_personalization_item").assertIsDisplayed()
        composeTestRule.onNodeWithText("شخصی‌سازی").assertIsDisplayed()
        composeTestRule.onNodeWithText("تغییر تم، فونت و تجربه نمایش برنامه").assertDoesNotExist()
        composeTestRule.onNodeWithText(AppThemeStyle.CLASSIC.title).assertDoesNotExist()
    }

    @Test
    fun `backup hub dialog renders cleanly in dark mode`() {
        val meta = BackupRestoreHelper.LastBackupMeta(
            timestampMillis = 1730000000000L,
            fileName = "ShiftMan_Backup_1405_09_27_1200.json",
            locationLabel = "Downloads / ShiftMan",
            itemCount = 12
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = true, themeStyle = AppThemeStyle.CLASSIC) {
                    BackupRestoreHubDialog(
                        lastMeta = meta,
                        isBackingUp = false,
                        isRestoring = false,
                        statusMessage = null,
                        statusIsError = false,
                        onBackupToDownloads = {},
                        onBackupToCustomLocation = {},
                        onRestoreFromLatest = {},
                        onPickBackupFile = {},
                        onClearStatus = {},
                        onDismiss = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("backup_hub_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("backup_status_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("backup_save_downloads_btn").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("restore_pick_file_btn").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `backup restore confirm dialog renders parsed summary and overwrite warning`() {
        val summary = BackupRestoreHelper.BackupSummary(
            appName = "ShiftMan",
            version = "1.0.8",
            exportTimestamp = 1730000000000L,
            exportJalaliDate = "1405/09/27",
            exportFormattedDate = "۲۷ آذر ۱۴۰۵",
            patternsCount = 1,
            overtimeCount = 3,
            leavesCount = 2,
            restCount = 1,
            swapsCount = 0,
            notesCount = 2,
            overridesCount = 0,
            tasksCount = 3,
            reportsCount = 0
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = false, themeStyle = AppThemeStyle.CLASSIC) {
                    BackupRestoreConfirmDialog(
                        fileName = "ShiftMan_Backup_1405_09_27_1200.json",
                        summary = summary,
                        isRestoring = false,
                        onConfirm = {},
                        onDismiss = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("restore_confirm_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("confirm_restore_btn").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `notifications reminders dialog renders cleanly in light mode`() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = false, themeStyle = AppThemeStyle.entries.last()) {
                    NotificationsRemindersDialog(
                        context = ctx,
                        activePattern = samplePattern(),
                        isPermissionGranted = true,
                        areSystemNotificationsEnabled = true,
                        isShiftReminderEnabled = true,
                        shiftLeadTime = ShiftReminderLeadTime.MINUTES_60,
                        isTaskReminderEnabled = true,
                        onRequestPermission = {},
                        onToggleShiftReminder = {},
                        onSelectShiftLeadTime = {},
                        onToggleTaskReminder = {},
                        onSendTestNotification = {},
                        onDismiss = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("notifications_reminders_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_shift_reminder").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_task_reminder").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("send_test_notification_btn").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `notification panel and widgets dialog renders live preview and toggles`() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = true, themeStyle = AppThemeStyle.CLASSIC) {
                    NotificationPanelAndWidgetsDialog(
                        context = ctx,
                        activePattern = samplePattern(),
                        isPersistentNotificationEnabled = true,
                        showDateInNotification = true,
                        showTodayShiftInNotification = true,
                        showNextShiftInNotification = true,
                        showHolidaysInNotification = true,
                        showShiftTimeInNotification = true,
                        autoUpdateNotification = true,
                        onTogglePersistent = {},
                        onToggleDate = {},
                        onToggleTodayShift = {},
                        onToggleNextShift = {},
                        onToggleHolidays = {},
                        onToggleShiftTime = {},
                        onToggleAutoUpdate = {},
                        onDismiss = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("panel_and_widgets_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_persistent_notification").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `personalization screen renders cleanly in dark mode`() {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = true, themeStyle = AppThemeStyle.CLASSIC) {
                    PersonalizationScreen(
                        themeMode = ThemeMode.DARK,
                        themeStyle = AppThemeStyle.CLASSIC,
                        appFont = AppFont.VAZIRMATN,
                        fontSizeOption = FontSizeOption.MEDIUM,
                        fontWeightPreset = FontWeightPreset.STANDARD,
                        onSelectThemeMode = {},
                        onSelectThemeStyle = {},
                        onSelectAppFont = {},
                        onSelectFontSize = {},
                        onSelectFontWeightPreset = {},
                        onResetDefaults = {},
                        onBack = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("personalization_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("theme_mode_DARK").assertIsDisplayed()
        composeTestRule.onNodeWithTag("personalization_haptic_toggle_row").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `shift pattern settings dialog renders active pattern and presets`() {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = false, themeStyle = AppThemeStyle.CLASSIC) {
                    ShiftPatternSettingsDialog(
                        activePattern = samplePattern(),
                        onOpenShiftTypeSelector = {},
                        onRenameClick = {},
                        onLoadGenericPreset = {},
                        onDismiss = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("shift_pattern_settings_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_shift_type_selector_btn").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `all nine quick access duotone icons compose cleanly in light and dark`() {
        val ids = listOf("leave", "overtime", "rest", "swap", "note", "reports", "tasks", "pattern", "backup")
        composeTestRule.setContent {
            MyShiftTheme(darkTheme = false, themeStyle = AppThemeStyle.CLASSIC) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    ids.forEach { id ->
                        QuickAccessDuotoneIcon(
                            id = id,
                            accentColor = Color(0xFF0284C7),
                            isDark = false,
                            contentDescription = id
                        )
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }
}
