package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import com.example.core.calendar.JalaliDate
import com.example.core.shift.ShiftType
import com.example.data.local.entities.CoworkerEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.ui.components.ShiftSwapDialog
import com.example.ui.screens.CoworkersScreen
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.MyShiftTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class CoworkersAndSwapUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `coworkers screen supports search add and delete confirmation`() {
        var coworkers by mutableStateOf(
            listOf(
                CoworkerEntity(id = 1L, fullName = "رضا کریمی", phone = "09123456789", role = "اپراتور"),
                CoworkerEntity(id = 2L, fullName = "سارا احمدی", phone = "09359876543", role = "سرپرست")
            )
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = false, themeStyle = AppThemeStyle.CLASSIC, appFont = AppFont.VAZIRMATN) {
                    CoworkersScreen(
                        coworkers = coworkers,
                        onSaveCoworker = { item ->
                            val newId = (coworkers.maxOfOrNull { it.id } ?: 0L) + 1L
                            coworkers = coworkers + item.copy(id = if (item.id == 0L) newId else item.id)
                        },
                        onDeleteCoworker = { id ->
                            coworkers = coworkers.filterNot { it.id == id }
                        },
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Search filters properly
        composeTestRule.onNodeWithTag("coworkers_search_input").performTextInput("سارا")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("سارا احمدی").assertIsDisplayed()
        composeTestRule.onNodeWithText("رضا کریمی").assertDoesNotExist()

        // Clear search
        composeTestRule.onNodeWithTag("coworkers_clear_search_btn").performClick()
        composeTestRule.waitForIdle()

        // Add new coworker
        composeTestRule.onNodeWithTag("add_coworker_fab").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("coworker_name_input").performTextInput("امید حسینی")
        composeTestRule.onNodeWithTag("coworker_phone_input").performTextInput("09100001122")
        composeTestRule.onNodeWithTag("save_coworker_btn").performClick()
        composeTestRule.waitForIdle()
        assertEquals(3, coworkers.size)

        // Open details -> Delete -> Confirm
        composeTestRule.onNodeWithTag("coworker_card_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("coworker_detail_delete_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_delete_coworker_btn").performClick()
        composeTestRule.waitForIdle()
        assertEquals(2, coworkers.size)
    }

    @Test
    fun `shift swap picker quick-adds new coworker and auto-selects name and phone`() {
        var coworkers by mutableStateOf(emptyList<CoworkerEntity>())
        var savedSwap: ShiftSwapEntity? = null

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = false, themeStyle = AppThemeStyle.OCEAN_BLUE, appFont = AppFont.VAZIRMATN) {
                    ShiftSwapDialog(
                        date = JalaliDate(1405, 1, 20),
                        currentShift = ShiftType.DAY,
                        isDateEditable = false,
                        coworkers = coworkers,
                        onQuickAddCoworker = { newCoworker, onSaved ->
                            val saved = newCoworker.copy(id = 99L)
                            coworkers = coworkers + saved
                            onSaved(saved)
                        },
                        onSave = { savedSwap = it },
                        onDismiss = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Open coworker picker -> inline quick-add -> save -> auto-selected into swap
        composeTestRule.onNodeWithTag("swap_coworker_picker_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("picker_quick_add_coworker_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("coworker_name_input").performTextInput("حسن موسوی")
        composeTestRule.onNodeWithTag("coworker_phone_input").performTextInput("09134445566")
        composeTestRule.onNodeWithTag("save_coworker_btn").performClick()
        composeTestRule.waitForIdle()

        // Verify auto-selected display
        composeTestRule.onNodeWithText("حسن موسوی").assertIsDisplayed()

        // Save shift swap and check both name & phone are persisted
        composeTestRule.onNodeWithTag("save_shift_swap_btn").performClick()
        composeTestRule.waitForIdle()

        assertNotNull(savedSwap)
        assertEquals("حسن موسوی", savedSwap?.coworkerName)
        assertEquals("09134445566", savedSwap?.coworkerPhone)
    }
}
