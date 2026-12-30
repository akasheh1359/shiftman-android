package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import com.example.core.calendar.JalaliDate
import com.example.data.local.entities.TaskEntity
import com.example.ui.components.PersianDatePickerDialog
import com.example.ui.components.PersianTimePickerDialog
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.MyShiftTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class TasksAndPickersUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `compact centered persian date picker fits within 340dp and confirms date`() {
        var picked: JalaliDate? = null
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = true, themeStyle = AppThemeStyle.CLASSIC, appFont = AppFont.VAZIRMATN) {
                    PersianDatePickerDialog(
                        initialDate = JalaliDate(1405, 1, 10),
                        onDateSelected = { picked = it },
                        onDismiss = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        val bounds = composeTestRule.onNodeWithTag("persian_date_picker_dialog").assertIsDisplayed().getUnclippedBoundsInRoot()
        val widthDp = bounds.right.value - bounds.left.value
        assertTrue("Date picker must be compact (<= 344dp), actual=$widthDp", widthDp <= 344f)

        composeTestRule.onNodeWithTag("date_picker_day_18").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_date_btn").performClick()
        composeTestRule.waitForIdle()

        assertEquals(JalaliDate(1405, 1, 18), picked)
    }

    @Test
    fun `modern persian time picker selects hour and exact minute via steppers`() {
        var pickedTime: String? = null
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = false, themeStyle = AppThemeStyle.CLASSIC, appFont = AppFont.VAZIRMATN) {
                    PersianTimePickerDialog(
                        initialTime = "08:00",
                        title = "انتخاب ساعت",
                        onTimeSelected = { pickedTime = it },
                        onDismiss = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("time_picker_hour_14").performClick()
        composeTestRule.waitForIdle()
        // Auto-switched to minute mode; pick 15 then +1 twice -> 17
        composeTestRule.onNodeWithTag("time_picker_minute_15").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("time_picker_min_plus_1").performClick()
        composeTestRule.onNodeWithTag("time_picker_min_plus_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_time_btn").performClick()
        composeTestRule.waitForIdle()

        assertEquals("14:17", pickedTime)
    }

    @Test
    fun `smart tasks screen supports creating urgent recurring task and delete confirmation`() {
        val today = JalaliDate.today()
        val todayStr = "%04d/%02d/%02d".format(today.year, today.month, today.day)
        var tasks by mutableStateOf(
            listOf(
                TaskEntity(
                    id = 1L,
                    title = "تحویل گزارش ایمنی",
                    dueDate = todayStr,
                    dueTime = "10:00",
                    priority = "HIGH",
                    repeatRule = "DAILY"
                )
            )
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = false, themeStyle = AppThemeStyle.CLASSIC, appFont = AppFont.VAZIRMATN) {
                    TasksScreen(
                        tasks = tasks,
                        onSaveTask = { item ->
                            val id = (tasks.maxOfOrNull { it.id } ?: 0L) + 1L
                            tasks = tasks + item.copy(id = if (item.id == 0L) id else item.id)
                        },
                        onDeleteTask = { id ->
                            tasks = tasks.filterNot { it.id == id }
                        },
                        onToggleTaskCompleted = { id, completed ->
                            tasks = tasks.map { if (it.id == id) it.copy(isCompleted = completed) else it }
                        },
                        onBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Existing task badges displayed
        composeTestRule.onNodeWithText("تحویل گزارش ایمنی").assertIsDisplayed()
        composeTestRule.onNodeWithText("روزانه").assertIsDisplayed()

        // Create urgent weekly task
        composeTestRule.onNodeWithTag("add_new_task_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("input_task_title").performTextInput("بازرسی پمپ")
        composeTestRule.onNodeWithTag("task_priority_URGENT").performClick()
        composeTestRule.onNodeWithTag("task_repeat_WEEKLY").performClick()
        composeTestRule.onNodeWithTag("save_task_btn").performClick()
        composeTestRule.waitForIdle()

        val added = tasks.find { it.title == "بازرسی پمپ" }
        assertNotNull(added)
        assertEquals("URGENT", added?.priority)
        assertEquals("WEEKLY", added?.repeatRule)

        // Delete original task with confirmation dialog
        composeTestRule.onNodeWithTag("delete_task_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("بله، حذف شود").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, tasks.size)
    }
}
