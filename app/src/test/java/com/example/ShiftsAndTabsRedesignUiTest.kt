package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import com.example.core.calendar.JalaliDate
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftType
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.ShiftsScreen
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
class ShiftsAndTabsRedesignUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun samplePattern() = ShiftPattern(
        id = 1L,
        companyName = "نمونه",
        shiftName = "شیفت سه نوبتی",
        startDate = JalaliDate(1405, 1, 1),
        cycle = listOf(
            ShiftType.DAY, ShiftType.DAY, ShiftType.EVENING, ShiftType.EVENING,
            ShiftType.REST, ShiftType.NIGHT, ShiftType.NIGHT, ShiftType.REST
        ),
        isActive = true
    )

    @Test
    fun `shifts screen cards are compact with outline icons and working group selector`() {
        var selectedType by mutableStateOf(MainShiftType.IRREGULAR_THREE_SHIFT)
        var selectedGroup by mutableStateOf(ShiftGroup.A)
        var activeStyle by mutableStateOf(AppThemeStyle.CLASSIC)
        var activeDark by mutableStateOf(false)

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    darkTheme = activeDark,
                    themeStyle = activeStyle,
                    appFont = AppFont.VAZIRMATN,
                    fontSizeOption = FontSizeOption.MEDIUM,
                    fontWeightPreset = FontWeightPreset.READABLE
                ) {
                    ShiftsScreen(
                        activePattern = null,
                        allPatterns = emptyList(),
                        currentMainType = selectedType,
                        currentGroup = selectedGroup,
                        onSelectShiftSchedule = { type, grp ->
                            selectedType = type
                            selectedGroup = grp
                        }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Hero card and fixed cards are compact
        val heroBounds = composeTestRule.onNodeWithTag("active_shift_status_card").getUnclippedBoundsInRoot()
        val heroHeightDp = (heroBounds.bottom - heroBounds.top).value
        assertTrue("Active hero card should be compact (<=195dp), got ${heroHeightDp}dp", heroHeightDp <= 195f)

        val generalCard = composeTestRule.onNodeWithTag("fixed_shift_card_general_permanent_day").performScrollTo()
        val generalBounds = generalCard.getUnclippedBoundsInRoot()
        val generalHeightDp = (generalBounds.bottom - generalBounds.top).value
        assertTrue("Unselected fixed shift card should be compact (<=195dp), got ${generalHeightDp}dp", generalHeightDp <= 195f)

        // All 4 fixed card icons exist unboxed and visible
        composeTestRule.onNodeWithTag("fixed_shift_card_irregular_three_shift").performScrollTo()
        composeTestRule.onNodeWithTag("fixed_shift_card_irregular_three_shift_icon", useUnmergedTree = true).assertIsDisplayed()

        // Group switching updates selection immediately
        composeTestRule.onNodeWithTag("shift_group_chip_C").performClick()
        composeTestRule.waitForIdle()
        assertEquals(ShiftGroup.C, selectedGroup)
        composeTestRule.onNodeWithTag("shift_group_chip_C").assertIsSelected()
        composeTestRule.onNodeWithTag("shift_group_chip_A").assertIsNotSelected()

        // Switch theme & dark mode seamlessly
        composeTestRule.runOnIdle {
            activeStyle = AppThemeStyle.ROYAL_PURPLE
            activeDark = true
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("active_shift_status_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("shift_group_chip_C").assertIsSelected()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h640dp-mdpi")
    fun `shifts screen fits cleanly on narrow 320dp screen with EXTRA_LARGE font`() {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    themeMode = ThemeMode.DARK,
                    themeStyle = AppThemeStyle.OCEAN_BLUE,
                    appFont = AppFont.SHABNAM,
                    fontSizeOption = FontSizeOption.EXTRA_LARGE,
                    fontWeightPreset = FontWeightPreset.READABLE
                ) {
                    ShiftsScreen(
                        activePattern = null,
                        allPatterns = emptyList(),
                        currentMainType = MainShiftType.IRREGULAR_THREE_SHIFT,
                        currentGroup = ShiftGroup.B
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        val heroBounds = composeTestRule.onNodeWithTag("active_shift_status_card").getUnclippedBoundsInRoot()
        assertTrue("Hero card must fit inside 320dp width", heroBounds.left.value >= 0f && heroBounds.right.value <= 320f)
        val irregularBounds = composeTestRule.onNodeWithTag("fixed_shift_card_irregular_three_shift").getUnclippedBoundsInRoot()
        assertTrue("Irregular shift card must fit inside 320dp width", irregularBounds.left.value >= 0f && irregularBounds.right.value <= 320f)
        val chipB = composeTestRule.onNodeWithTag("shift_group_chip_B").performScrollTo().assertIsDisplayed()
        val chipBBounds = chipB.getUnclippedBoundsInRoot()
        assertTrue("Chip B must fit inside 320dp width", chipBBounds.left.value >= 0f && chipBBounds.right.value <= 320f)
        val chipD = composeTestRule.onNodeWithTag("shift_group_chip_D").performScrollTo().assertIsDisplayed()
        val chipDBounds = chipD.getUnclippedBoundsInRoot()
        assertTrue("Chip D must fit inside 320dp width", chipDBounds.left.value >= 0f && chipDBounds.right.value <= 320f)
    }

    @Test
    fun `calculator tabs slide smoothly in RTL, expose clear selected state, and preserve tool state`() {
        var activeStyle by mutableStateOf(AppThemeStyle.TEAL_FRESH)
        var activeDark by mutableStateOf(false)

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    darkTheme = activeDark,
                    themeStyle = activeStyle,
                    appFont = AppFont.VAZIRMATN
                ) {
                    CalculatorScreen(
                        allPatterns = listOf(samplePattern()),
                        activePattern = samplePattern(),
                        currentMainType = MainShiftType.IRREGULAR_THREE_SHIFT,
                        currentGroup = ShiftGroup.A
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        val isTabRole = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

        // Tab 0 starts selected & indicator aligns over Tab 0 (right side in RTL)
        composeTestRule.onNodeWithTag("calculator_tab_0").assertIsSelected().assert(isTabRole)
        composeTestRule.onNodeWithTag("calculator_tab_1").assertIsNotSelected().assert(isTabRole)
        val tab0Bounds = composeTestRule.onNodeWithTag("calculator_tab_0").getUnclippedBoundsInRoot()
        val tab1Bounds = composeTestRule.onNodeWithTag("calculator_tab_1").getUnclippedBoundsInRoot()
        assertTrue("RTL: calculator_tab_0 should be right of calculator_tab_1", tab0Bounds.left.value > tab1Bounds.right.value)
        val ind0 = composeTestRule.onNodeWithTag("calculator_tab_indicator", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals("Indicator should sit on tab 0 initially", tab0Bounds.left.value, ind0.left.value, 2f)

        // Switch calculator tool to RANGE_AND_HOURS inside tab 0
        composeTestRule.onNodeWithTag("calc_tool_range_and_hours").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calc_tool_range_and_hours").assertIsSelected()

        // Switch to Salary Calculator tab (index 1) and verify sliding indicator moves to tab 1
        composeTestRule.onNodeWithTag("calculator_tab_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("calculator_tab_1").assertIsSelected()
        composeTestRule.onNodeWithTag("calculator_tab_0").assertIsNotSelected()
        val ind1 = composeTestRule.onNodeWithTag("calculator_tab_indicator", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals("Indicator should smoothly reach tab 1", tab1Bounds.left.value, ind1.left.value, 2f)
        composeTestRule.onNodeWithTag("salary_calculator_card").assertIsDisplayed()

        // Inner salary mode tabs also use shared AppSegmentedTabs
        composeTestRule.onNodeWithTag("salary_mode_1").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("salary_mode_1").assertIsSelected()

        // Switch back to Tab 0 -> selected tool AND returning to Tab 1 keeps salary mode!
        composeTestRule.onNodeWithTag("calculator_tab_0").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calc_tool_range_and_hours").assertIsSelected()

        composeTestRule.runOnIdle {
            activeStyle = AppThemeStyle.MIDNIGHT_SLATE
            activeDark = true
        }
        composeTestRule.onNodeWithTag("calculator_tab_1").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("salary_mode_1").assertIsSelected()
    }

    @Test
    fun `reports tabs share sliding indicator, preserve selected section, and render across themes`() {
        var activeStyle by mutableStateOf(AppThemeStyle.WARM_SAND)
        var activeDark by mutableStateOf(false)

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    darkTheme = activeDark,
                    themeStyle = activeStyle,
                    appFont = AppFont.VAZIRMATN
                ) {
                    ReportsScreen(
                        activePattern = samplePattern(),
                        currentMainType = MainShiftType.IRREGULAR_THREE_SHIFT,
                        currentGroup = ShiftGroup.A
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("reports_tab_0").assertIsSelected()
        composeTestRule.onNodeWithTag("reports_tab_1").assertIsNotSelected()

        val tab0Bounds = composeTestRule.onNodeWithTag("reports_tab_0").getUnclippedBoundsInRoot()
        val tab1Bounds = composeTestRule.onNodeWithTag("reports_tab_1").getUnclippedBoundsInRoot()
        val ind0 = composeTestRule.onNodeWithTag("reports_tab_indicator", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals("Reports indicator should sit on tab 0 initially", tab0Bounds.left.value, ind0.left.value, 2f)

        // Select second sub-section chip
        composeTestRule.onNodeWithTag("reports_section_timeline_notable").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("reports_section_timeline_notable").assertIsSelected()

        // Switch to Logbook tab (index 1)
        composeTestRule.onNodeWithTag("reports_tab_1").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("reports_tab_1").assertIsSelected()
        val ind1 = composeTestRule.onNodeWithTag("reports_tab_indicator", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals("Reports indicator should move smoothly to tab 1", tab1Bounds.left.value, ind1.left.value, 2f)

        // Switch theme to dark & return to Analytics tab -> selected section preserved
        composeTestRule.runOnIdle {
            activeStyle = AppThemeStyle.GRAPHITE
            activeDark = true
        }
        composeTestRule.onNodeWithTag("reports_tab_0").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("reports_tab_0").assertIsSelected()
        composeTestRule.onNodeWithTag("reports_section_timeline_notable").assertIsSelected()
    }
}
