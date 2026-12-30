package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.LayoutDirection
import com.example.core.calendar.JalaliDate
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftSchedule
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.ShiftsScreen
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.MyShiftTheme
import kotlin.math.abs
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class UnifiedHeadersAndCalendarPolishUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun samplePattern() = ShiftPattern(
        id = 1L,
        companyName = "فولاد",
        shiftName = "سه نوبتی نامنظم گروه A",
        groupCode = "A",
        startDate = JalaliDate(1405, 1, 1),
        cycle = ShiftSchedule.SCHEDULE_GROUP_A,
        isActive = true
    )

    private fun assertUnifiedHeaderCenteredWithRightIcon(expectedTitle: String) {
        val rowBounds = composeTestRule.onNodeWithTag("centered_screen_header_row").assertIsDisplayed().getUnclippedBoundsInRoot()
        val titleBounds = composeTestRule.onNodeWithTag("centered_header_title").assertIsDisplayed().getUnclippedBoundsInRoot()
        val iconBounds = composeTestRule.onNodeWithTag("centered_header_icon").assertIsDisplayed().getUnclippedBoundsInRoot()

        val rowCenterX = (rowBounds.left.value + rowBounds.right.value) / 2f
        val titleCenterX = (titleBounds.left.value + titleBounds.right.value) / 2f

        assertTrue(
            "Header title '$expectedTitle' must be horizontally centered (rowCenter=$rowCenterX, titleCenter=$titleCenterX)",
            abs(rowCenterX - titleCenterX) <= 2f
        )
        assertTrue(
            "Under RTL, header icon for '$expectedTitle' must sit on the right side (iconLeft=${iconBounds.left.value}, titleRight=${titleBounds.right.value})",
            iconBounds.left.value > titleBounds.right.value
        )
        composeTestRule.onNodeWithText(expectedTitle).assertIsDisplayed()
    }

    @Test
    fun `calculator screen uses clean centered header with no subtitle or left button`() {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = false, themeStyle = AppThemeStyle.CLASSIC, appFont = AppFont.VAZIRMATN) {
                    CalculatorScreen(
                        allPatterns = listOf(samplePattern()),
                        activePattern = samplePattern()
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        assertUnifiedHeaderCenteredWithRightIcon("محاسبه‌گر هوشمند")
        composeTestRule.onNodeWithTag("calculator_change_shift_btn").assertDoesNotExist()
        composeTestRule.onNodeWithText("محاسبه سریع بدون ثبت در سوابق", substring = true).assertDoesNotExist()
    }

    @Test
    fun `reports screen uses clean centered header with no subtitle or left shift badge`() {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = true, themeStyle = AppThemeStyle.OCEAN_BLUE, appFont = AppFont.VAZIRMATN) {
                    ReportsScreen(
                        activePattern = samplePattern()
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        assertUnifiedHeaderCenteredWithRightIcon("گزارش کارکرد و سوابق")
        composeTestRule.onNodeWithText("تحلیل سوابق واقعی، نمودارها و خروجی PDF/Excel").assertDoesNotExist()
    }

    @Test
    fun `shifts screen uses clean centered header with no subtitle`() {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = false, themeStyle = AppThemeStyle.ROYAL_PURPLE, appFont = AppFont.VAZIRMATN) {
                    ShiftsScreen(
                        activePattern = samplePattern(),
                        allPatterns = listOf(samplePattern())
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        assertUnifiedHeaderCenteredWithRightIcon("نوبت کاری")
        composeTestRule.onNodeWithText("الگوی کاری خود را انتخاب یا مدیریت کنید").assertDoesNotExist()
    }

    @Test
    fun `calendar screen uses clean centered header with no subtitle or today pill and hides redundant banner`() {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = true, themeStyle = AppThemeStyle.TEAL_FRESH, appFont = AppFont.VAZIRMATN) {
                    CalendarScreen(
                        activePattern = samplePattern(),
                        mainShiftType = MainShiftType.IRREGULAR_THREE_SHIFT,
                        shiftGroup = ShiftGroup.A,
                        overtimeList = emptyList(),
                        leavesList = emptyList(),
                        restList = emptyList(),
                        swapsList = emptyList(),
                        notesList = emptyList(),
                        onSaveOvertime = {},
                        onDeleteOvertime = {},
                        onSaveLeave = {},
                        onDeleteLeave = {},
                        onSaveRest = {},
                        onDeleteRest = {},
                        onSaveSwap = {},
                        onDeleteSwap = {},
                        onSaveNote = { _, _ -> }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        assertUnifiedHeaderCenteredWithRightIcon("تقویم شیفت")
        composeTestRule.onNodeWithTag("calendar_today_button").assertDoesNotExist()
        composeTestRule.onNodeWithText("مشاهده و مدیریت شیفت‌ها و رویدادها").assertDoesNotExist()
        composeTestRule.onNodeWithTag("calendar_shift_legend").assertIsDisplayed()
        composeTestRule.onNodeWithTag("selected_day_operations_card").assertIsDisplayed()
    }
}
