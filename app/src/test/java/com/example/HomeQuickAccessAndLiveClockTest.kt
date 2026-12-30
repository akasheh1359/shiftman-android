package com.example

import android.app.Application
import android.content.Intent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftSchedule
import com.example.ui.components.HomeUserInfoHeaderCard
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.MyShiftTheme
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class HomeQuickAccessAndLiveClockTest {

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
    fun `quick access replaces shift pattern with settings pattern and routes backup to new hub`() {
        var shiftPatternOpens = 0
        var backupHubOpens = 0

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    darkTheme = false,
                    themeStyle = AppThemeStyle.CLASSIC,
                    appFont = AppFont.VAZIRMATN
                ) {
                    DashboardScreen(
                        activePattern = samplePattern(),
                        allPatterns = listOf(samplePattern()),
                        overtimeList = emptyList(),
                        leavesList = emptyList(),
                        restList = emptyList(),
                        swapsList = emptyList(),
                        notesList = emptyList(),
                        onSelectPattern = {},
                        onSaveOvertime = {},
                        onDeleteOvertime = {},
                        onSaveLeave = {},
                        onDeleteLeave = {},
                        onSaveRest = {},
                        onDeleteRest = {},
                        onSaveSwap = {},
                        onDeleteSwap = {},
                        onSaveNote = { _, _ -> },
                        onNavigateToShiftBuilder = {},
                        onOpenShiftPatternSettings = { shiftPatternOpens++ },
                        onOpenBackupHub = { backupHubOpens++ }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Old shortcut label must be gone; new Settings label must be present
        composeTestRule.onNodeWithTag("quick_access_row")
            .performScrollToNode(hasTestTag("quick_access_pattern"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("الگوی شیفت").assertDoesNotExist()
        composeTestRule.onNodeWithText("الگوی نوبت‌کاری").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_access_pattern").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, shiftPatternOpens)

        // Backup shortcut must route directly to the redesigned hub callback, never the old modal
        composeTestRule.onNodeWithTag("quick_access_row")
            .performScrollToNode(hasTestTag("quick_access_backup"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quick_access_backup").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, backupHubOpens)
        composeTestRule.onNodeWithText("پشتیبان‌گیری از داده‌ها").assertDoesNotExist()
    }

    @Test
    fun `settings screen directly opens shift pattern dialog when requested`() {
        var handled = false
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = false, themeStyle = AppThemeStyle.CLASSIC) {
                    SettingsScreen(
                        activePattern = samplePattern(),
                        openShiftPatternDirectly = true,
                        onShiftPatternDirectHandled = { handled = true }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        assertTrue("openShiftPatternDirectly callback should be cleared after opening", handled)
        composeTestRule.onNodeWithTag("shift_pattern_settings_dialog").assertIsDisplayed()
    }

    @Test
    fun `settings screen directly opens new backup hub dialog when requested`() {
        var handled = false
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = true, themeStyle = AppThemeStyle.CLASSIC) {
                    SettingsScreen(
                        activePattern = samplePattern(),
                        openBackupHubDirectly = true,
                        onBackupHubDirectHandled = { handled = true }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        assertTrue("openBackupHubDirectly callback should be cleared after opening", handled)
        composeTestRule.onNodeWithTag("backup_hub_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("backup_status_card").assertIsDisplayed()
    }

    @Test
    fun `home header shows compact live clock right under jalali date across all 7 light and dark themes and updates on timezone change`() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        var activeStyle by mutableStateOf(AppThemeStyle.CLASSIC)
        var activeDark by mutableStateOf(false)

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    darkTheme = activeDark,
                    themeStyle = activeStyle,
                    appFont = AppFont.VAZIRMATN
                ) {
                    HomeUserInfoHeaderCard(
                        today = JalaliDate(1405, 9, 27),
                        holidayTitle = null,
                        isOfficialHoliday = false,
                        showMenu = false,
                        onToggleMenu = {},
                        onGoToToday = {},
                        onJumpToDate = {},
                        onQuickShiftSwitch = {},
                        onNavigateToTasks = {},
                        onAddNewShift = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        val headerBounds = composeTestRule.onNodeWithTag("home_user_info_header_card").getUnclippedBoundsInRoot()
        val dateBounds = composeTestRule.onNodeWithTag("home_header_jalali_date").getUnclippedBoundsInRoot()
        val clockBounds = composeTestRule.onNodeWithTag("home_header_live_clock").assertIsDisplayed().getUnclippedBoundsInRoot()
        composeTestRule.onNodeWithTag("home_header_live_clock_icon", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_header_live_clock_text", useUnmergedTree = true).assertIsDisplayed()

        // Clock sits tightly right beneath the Jalali date
        assertTrue(
            "Live clock should sit below date with minimal gap (dateBottom=${dateBounds.bottom}, clockTop=${clockBounds.top})",
            clockBounds.top >= dateBounds.bottom - 1.dp && clockBounds.top <= dateBounds.bottom + 8.dp
        )
        // Header stays compact (48dp overflow button + 12dp vertical padding ~= 60dp)
        val headerHeight = (headerBounds.bottom - headerBounds.top).value
        assertTrue("Header must remain compact (<=74dp), got ${headerHeight}dp", headerHeight <= 74f)

        // Check timezone change broadcast updates displayed hour
        val targetZone = TimeZone.getTimeZone("Asia/Tehran")
        val expectedHour = String.format(
            Locale.US,
            "%02d:",
            Calendar.getInstance(targetZone).get(Calendar.HOUR_OF_DAY)
        ).toPersianDigits()

        val tzIntent = Intent(Intent.ACTION_TIMEZONE_CHANGED).putExtra("time-zone", "Asia/Tehran")
        val clockReceivers = shadowOf(context).registeredReceivers.filter { wrapper ->
            wrapper.intentFilter.hasAction(Intent.ACTION_TIMEZONE_CHANGED) &&
                wrapper.broadcastReceiver.javaClass.name.contains("HomeHeaderLiveClock")
        }
        assertTrue("HomeHeaderLiveClock must register ACTION_TIMEZONE_CHANGED receiver", clockReceivers.isNotEmpty())
        clockReceivers.forEach { it.broadcastReceiver.onReceive(context, tzIntent) }
        shadowOf(android.os.Looper.getMainLooper()).idle()
        composeTestRule.waitForIdle()

        val updatedText = composeTestRule
            .onNodeWithTag("home_header_live_clock_text", useUnmergedTree = true)
            .fetchSemanticsNode()
            .config[SemanticsProperties.Text]
            .joinToString("") { it.text }
        assertTrue(
            "Clock should reflect Asia/Tehran hour prefix '$expectedHour', got '$updatedText'",
            updatedText.startsWith(expectedHour)
        )

        // Render across all 7 themes in both light and dark modes
        AppThemeStyle.entries.forEach { style ->
            listOf(false, true).forEach { dark ->
                composeTestRule.runOnIdle {
                    activeStyle = style
                    activeDark = dark
                }
                composeTestRule.waitForIdle()
                composeTestRule.onNodeWithTag("home_header_live_clock").assertIsDisplayed()
            }
        }
    }
}
