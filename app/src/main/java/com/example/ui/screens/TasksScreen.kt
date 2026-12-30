package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.haptic.rememberHapticManager
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftPattern
import com.example.data.local.entities.TaskEntity
import com.example.data.local.entities.TaskPriority
import com.example.data.local.entities.TaskRepeatRule
import com.example.ui.components.AppEmptyState
import com.example.ui.components.AppModalHeader
import com.example.ui.components.AppOutlinedButton
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.AppSelectorField
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.PersianDatePickerDialog
import com.example.ui.components.PersianTimePickerDialog
import com.example.ui.components.formatMinutesToTime
import com.example.ui.components.normalizePersianDigits
import com.example.ui.components.parseTimeToMinutes
import com.example.ui.theme.AppTheme

enum class TaskSmartFilter(val label: String) {
    ALL("همه"),
    OVERDUE("عقب‌افتاده"),
    TODAY("امروز"),
    UPCOMING("پیش‌رو"),
    REMINDERS("یادآورها"),
    COMPLETED("انجام‌شده")
}

private fun parseTaskDate(dateStr: String): JalaliDate? {
    return try {
        val parts = normalizePersianDigits(dateStr).trim().split("/", "-")
        if (parts.size < 3) return null
        JalaliDate(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
    } catch (_: Exception) {
        null
    }
}

private fun taskBucket(task: TaskEntity, today: JalaliDate): TaskSmartFilter {
    if (task.isCompleted) return TaskSmartFilter.COMPLETED
    val parsed = parseTaskDate(task.dueDate) ?: return TaskSmartFilter.UPCOMING
    return when {
        parsed < today -> TaskSmartFilter.OVERDUE
        parsed == today -> TaskSmartFilter.TODAY
        else -> TaskSmartFilter.UPCOMING
    }
}

private fun priorityOrder(priority: String): Int = when (TaskPriority.fromCode(priority)) {
    TaskPriority.URGENT -> 0
    TaskPriority.HIGH -> 1
    TaskPriority.NORMAL -> 2
}

private fun sortTasksSmart(tasks: List<TaskEntity>): List<TaskEntity> {
    return tasks.sortedWith(
        compareBy<TaskEntity>(
            { it.isCompleted },
            { priorityOrder(it.priority) },
            { parseTaskDate(it.dueDate)?.toJdn() ?: Long.MAX_VALUE },
            { parseTimeToMinutes(it.dueTime) ?: Int.MAX_VALUE }
        )
    )
}

@Composable
fun TasksScreen(
    tasks: List<TaskEntity>,
    activePattern: ShiftPattern? = null,
    mainShiftType: MainShiftType? = null,
    shiftGroup: ShiftGroup? = null,
    onSaveTask: (TaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onToggleTaskCompleted: (Long, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val hapticManager = rememberHapticManager()
    val today = remember { JalaliDate.today() }
    val todayShiftTitle = remember(activePattern, today) {
        activePattern?.let { ShiftCalculationEngine.calculateShiftForDate(it, today).title }
    }

    var selectedFilter by remember { mutableStateOf(TaskSmartFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var taskToEdit by remember { mutableStateOf<TaskEntity?>(null) }
    var showAddEditDialog by remember { mutableStateOf(false) }
    var taskPendingDelete by remember { mutableStateOf<TaskEntity?>(null) }

    val overdueTasks by remember(tasks, today) {
        derivedStateOf { sortTasksSmart(tasks.filter { taskBucket(it, today) == TaskSmartFilter.OVERDUE }) }
    }
    val todayTasks by remember(tasks, today) {
        derivedStateOf { sortTasksSmart(tasks.filter { taskBucket(it, today) == TaskSmartFilter.TODAY }) }
    }
    val upcomingTasks by remember(tasks, today) {
        derivedStateOf { sortTasksSmart(tasks.filter { taskBucket(it, today) == TaskSmartFilter.UPCOMING }) }
    }
    val completedTasks by remember(tasks) {
        derivedStateOf { sortTasksSmart(tasks.filter { it.isCompleted }) }
    }
    val reminderTasks by remember(tasks) {
        derivedStateOf { sortTasksSmart(tasks.filter { !it.isCompleted && it.hasReminder }) }
    }

    val normalizedQuery = remember(searchQuery) {
        normalizePersianDigits(searchQuery).trim().lowercase()
    }
    val searchMatches: (TaskEntity) -> Boolean = remember(normalizedQuery) {
        { task ->
            normalizedQuery.isBlank() ||
                task.title.lowercase().contains(normalizedQuery) ||
                task.description.lowercase().contains(normalizedQuery) ||
                task.category.lowercase().contains(normalizedQuery) ||
                normalizePersianDigits(task.dueDate).contains(normalizedQuery)
        }
    }

    val filteredTasks by remember(tasks, selectedFilter, searchQuery, today) {
        derivedStateOf {
            val base = when (selectedFilter) {
                TaskSmartFilter.ALL -> sortTasksSmart(tasks)
                TaskSmartFilter.OVERDUE -> overdueTasks
                TaskSmartFilter.TODAY -> todayTasks
                TaskSmartFilter.UPCOMING -> upcomingTasks
                TaskSmartFilter.REMINDERS -> reminderTasks
                TaskSmartFilter.COMPLETED -> completedTasks
            }
            base.filter(searchMatches)
        }
    }

    val colors = AppTheme.colors
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.screenBg)
        ) {
            // Unified Header with Read-Only Shift Context
            Surface(
                color = colors.cardBg,
                border = BorderStroke(0.85.dp, colors.cardBorder),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(
                            onClick = {
                                hapticManager.performNavFeedback()
                                onBack()
                            },
                            modifier = Modifier.testTag("task_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "بازگشت",
                                tint = colors.textPrimary
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مدیریت کارها و یادآوری‌ها",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "امروز: ${today.formatPersian(true)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }

                        if (!todayShiftTitle.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.primarySoftBg,
                                border = BorderStroke(0.75.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                                modifier = Modifier.testTag("tasks_today_shift_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WorkOutline,
                                        contentDescription = null,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = todayShiftTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.primaryAccent,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Smart Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("جستجو در عنوان، توضیح یا دسته‌بندی...", fontSize = 12.5.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        hapticManager.performSelectionFeedback()
                                        searchQuery = ""
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "پاک کردن جستجو",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.cardSubtleBg,
                            unfocusedContainerColor = colors.cardSubtleBg,
                            unfocusedBorderColor = colors.cardBorder,
                            focusedBorderColor = colors.primaryAccent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tasks_search_input")
                    )

                    // Compact Summary Strip (clickable quick filters)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TaskSummaryPill(
                            label = "عقب‌افتاده",
                            count = overdueTasks.size,
                            accent = colors.danger,
                            isSelected = selectedFilter == TaskSmartFilter.OVERDUE,
                            testTag = "task_summary_overdue",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                hapticManager.performSelectionFeedback()
                                selectedFilter = if (selectedFilter == TaskSmartFilter.OVERDUE) TaskSmartFilter.ALL else TaskSmartFilter.OVERDUE
                            }
                        )
                        TaskSummaryPill(
                            label = "امروز",
                            count = todayTasks.size,
                            accent = colors.warning,
                            isSelected = selectedFilter == TaskSmartFilter.TODAY,
                            testTag = "task_summary_today",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                hapticManager.performSelectionFeedback()
                                selectedFilter = if (selectedFilter == TaskSmartFilter.TODAY) TaskSmartFilter.ALL else TaskSmartFilter.TODAY
                            }
                        )
                        TaskSummaryPill(
                            label = "پیش‌رو",
                            count = upcomingTasks.size,
                            accent = colors.info,
                            isSelected = selectedFilter == TaskSmartFilter.UPCOMING,
                            testTag = "task_summary_upcoming",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                hapticManager.performSelectionFeedback()
                                selectedFilter = if (selectedFilter == TaskSmartFilter.UPCOMING) TaskSmartFilter.ALL else TaskSmartFilter.UPCOMING
                            }
                        )
                        TaskSummaryPill(
                            label = "انجام‌شده",
                            count = completedTasks.size,
                            accent = colors.success,
                            isSelected = selectedFilter == TaskSmartFilter.COMPLETED,
                            testTag = "task_summary_completed",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                hapticManager.performSelectionFeedback()
                                selectedFilter = if (selectedFilter == TaskSmartFilter.COMPLETED) TaskSmartFilter.ALL else TaskSmartFilter.COMPLETED
                            }
                        )
                    }

                    // Filter Chip Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TaskSmartFilter.entries.forEachIndexed { idx, filter ->
                            val isSelected = selectedFilter == filter
                            val count = when (filter) {
                                TaskSmartFilter.ALL -> tasks.size
                                TaskSmartFilter.OVERDUE -> overdueTasks.size
                                TaskSmartFilter.TODAY -> todayTasks.size
                                TaskSmartFilter.UPCOMING -> upcomingTasks.size
                                TaskSmartFilter.REMINDERS -> reminderTasks.size
                                TaskSmartFilter.COMPLETED -> completedTasks.size
                            }
                            Surface(
                                onClick = {
                                    hapticManager.performSelectionFeedback()
                                    selectedFilter = filter
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) colors.primaryAccent else colors.cardSubtleBg,
                                border = if (isSelected) null else BorderStroke(0.75.dp, colors.cardBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("task_tab_${idx}")
                            ) {
                                Text(
                                    text = "${filter.label} (${count.toPersianDigits()})",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) colors.onPrimaryAccent else colors.textSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Task List (Grouped in ALL view, flat sorted list in focused filter views)
            if (filteredTasks.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(24.dp)
                ) {
                    AppEmptyState(
                        icon = Icons.Default.CheckCircle,
                        title = when {
                            searchQuery.isNotBlank() -> "موردی مطابق جستجو یافت نشد"
                            selectedFilter == TaskSmartFilter.COMPLETED -> "هنوز کاری انجام نشده است"
                            selectedFilter == TaskSmartFilter.OVERDUE -> "عالی! کار عقب‌افتاده‌ای ندارید"
                            selectedFilter == TaskSmartFilter.TODAY -> "برای امروز کاری ثبت نشده است"
                            else -> "هیچ کار یا یادآوری‌ای یافت نشد"
                        },
                        subtitle = "برای افزودن یادآوری جدید، دکمه «کار جدید» را لمس کنید"
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (selectedFilter == TaskSmartFilter.ALL) {
                        val groups = listOf(
                            Triple("عقب‌افتاده", colors.danger, overdueTasks.filter(searchMatches)),
                            Triple("امروز", colors.warning, todayTasks.filter(searchMatches)),
                            Triple("آینده و پیش‌رو", colors.info, upcomingTasks.filter(searchMatches)),
                            Triple("انجام‌شده", colors.success, completedTasks.filter(searchMatches))
                        ).filter { it.third.isNotEmpty() }

                        groups.forEach { (sectionTitle, sectionColor, sectionItems) ->
                            item(key = "header_$sectionTitle") {
                                TaskSectionHeader(
                                    title = sectionTitle,
                                    count = sectionItems.size,
                                    accent = sectionColor
                                )
                            }
                            items(sectionItems, key = { it.id }) { task ->
                                TaskCardItem(
                                    task = task,
                                    isOverdue = taskBucket(task, today) == TaskSmartFilter.OVERDUE,
                                    onToggleCompleted = { completed ->
                                        hapticManager.performSelectionFeedback()
                                        onToggleTaskCompleted(task.id, completed)
                                    },
                                    onEdit = {
                                        hapticManager.performSelectionFeedback()
                                        taskToEdit = task
                                        showAddEditDialog = true
                                    },
                                    onDeleteRequest = {
                                        hapticManager.performSelectionFeedback()
                                        taskPendingDelete = task
                                    }
                                )
                            }
                        }
                    } else {
                        items(filteredTasks, key = { it.id }) { task ->
                            TaskCardItem(
                                task = task,
                                isOverdue = taskBucket(task, today) == TaskSmartFilter.OVERDUE,
                                onToggleCompleted = { completed ->
                                    hapticManager.performSelectionFeedback()
                                    onToggleTaskCompleted(task.id, completed)
                                },
                                onEdit = {
                                    hapticManager.performSelectionFeedback()
                                    taskToEdit = task
                                    showAddEditDialog = true
                                },
                                onDeleteRequest = {
                                    hapticManager.performSelectionFeedback()
                                    taskPendingDelete = task
                                }
                            )
                        }
                    }
                }
            }
        }

        // Bottom Action Button "+ کار جدید"
        Surface(
            color = colors.primaryAccent,
            shape = RoundedCornerShape(14.dp),
            shadowElevation = 3.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                    hapticManager.performButtonFeedback()
                    taskToEdit = null
                    showAddEditDialog = true
                }
                .testTag("add_new_task_btn")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "افزودن کار جدید",
                    tint = colors.onPrimaryAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "کار جدید",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimaryAccent
                )
            }
        }
    }

    if (showAddEditDialog) {
        AddEditTaskDialog(
            task = taskToEdit,
            activePattern = activePattern,
            onDismiss = {
                showAddEditDialog = false
                taskToEdit = null
            },
            onSave = { savedTask ->
                hapticManager.performSuccessFeedback()
                onSaveTask(savedTask)
                showAddEditDialog = false
                taskToEdit = null
            }
        )
    }

    taskPendingDelete?.let { pending ->
        DeleteConfirmDialog(
            title = "حذف کار / یادآوری",
            message = "آیا از حذف «${pending.title}» اطمینان دارید؟",
            onConfirm = {
                hapticManager.performErrorFeedback()
                onDeleteTask(pending.id)
                taskPendingDelete = null
            },
            onDismiss = {
                hapticManager.performButtonFeedback()
                taskPendingDelete = null
            }
        )
    }
}

@Composable
private fun TaskSummaryPill(
    label: String,
    count: Int,
    accent: Color,
    isSelected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = AppTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) accent.copy(alpha = 0.16f) else colors.cardSubtleBg,
        border = BorderStroke(
            if (isSelected) 1.1.dp else 0.75.dp,
            if (isSelected) accent else colors.cardBorder
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = count.toPersianDigits(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (count > 0 || isSelected) accent else colors.textSecondary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TaskSectionHeader(
    title: String,
    count: Int,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp, start = 2.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        Text(
            text = "(${count.toPersianDigits()})",
            style = MaterialTheme.typography.labelSmall,
            color = AppTheme.colors.textSecondary
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TaskCardItem(
    task: TaskEntity,
    isOverdue: Boolean,
    onToggleCompleted: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDeleteRequest: () -> Unit
) {
    val colors = AppTheme.colors
    val priority = TaskPriority.fromCode(task.priority)
    val repeatRule = TaskRepeatRule.fromCode(task.repeatRule)
    val priorityColor = when (priority) {
        TaskPriority.URGENT -> colors.danger
        TaskPriority.HIGH -> colors.warning
        TaskPriority.NORMAL -> colors.primaryAccent
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBg,
        border = BorderStroke(
            0.85.dp,
            when {
                isOverdue -> colors.danger.copy(alpha = 0.55f)
                priority == TaskPriority.URGENT && !task.isCompleted -> colors.danger.copy(alpha = 0.45f)
                else -> colors.cardBorder
            }
        ),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_item_${task.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = onToggleCompleted,
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = if (isOverdue) colors.danger else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.testTag("task_checkbox_${task.id}")
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(
                                color = if (task.isCompleted) colors.success else priorityColor,
                                shape = CircleShape
                            )
                    )
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (task.isCompleted) colors.textMuted else colors.textPrimary,
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (task.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (priority != TaskPriority.NORMAL && !task.isCompleted) {
                        Surface(
                            color = priorityColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = priority.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = priorityColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (isOverdue) {
                        Surface(
                            color = colors.dangerBg,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "عقب‌افتاده",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.danger,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Surface(
                        color = colors.primarySoftBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = task.category,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primaryAccent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    if (repeatRule != TaskRepeatRule.NONE) {
                        Surface(
                            color = colors.infoBg,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Repeat,
                                    contentDescription = null,
                                    tint = colors.info,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = repeatRule.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onInfoBg
                                )
                            }
                        }
                    }

                    Surface(
                        color = colors.cardSubtleBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = task.dueDate.toPersianDigits(),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }
                    }

                    if (task.dueTime.isNotBlank()) {
                        Surface(
                            color = colors.cardSubtleBg,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (task.hasReminder && !task.isCompleted) colors.warning else colors.textSecondary,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = task.dueTime.toPersianDigits(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_task_${task.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "ویرایش",
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onDeleteRequest,
                    modifier = Modifier.testTag("delete_task_${task.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "حذف",
                        tint = colors.danger,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddEditTaskDialog(
    task: TaskEntity?,
    activePattern: ShiftPattern?,
    onDismiss: () -> Unit,
    onSave: (TaskEntity) -> Unit
) {
    val hapticManager = rememberHapticManager()
    val today = remember { JalaliDate.today() }
    val formattedToday = remember(today) {
        "%04d/%02d/%02d".format(today.year, today.month, today.day)
    }

    var title by remember(task) { mutableStateOf(task?.title ?: "") }
    var description by remember(task) { mutableStateOf(task?.description ?: "") }
    var category by remember(task) { mutableStateOf(task?.category ?: "کاری") }
    var priority by remember(task) { mutableStateOf(TaskPriority.fromCode(task?.priority)) }
    var repeatRule by remember(task) { mutableStateOf(TaskRepeatRule.fromCode(task?.repeatRule)) }
    var dueDate by remember(task) { mutableStateOf(task?.dueDate ?: formattedToday) }
    var dueTime by remember(task) {
        mutableStateOf(
            parseTimeToMinutes(task?.dueTime ?: "13:00")?.let { formatMinutesToTime(it) } ?: "13:00"
        )
    }
    var hasReminder by remember(task) { mutableStateOf(task?.hasReminder ?: true) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf<String?>(null) }

    val selectedJalaliDate = remember(dueDate) { parseTaskDate(dueDate) ?: today }
    val shiftOnDueDate = remember(activePattern, selectedJalaliDate) {
        activePattern?.let { ShiftCalculationEngine.calculateShiftForDate(it, selectedJalaliDate).title }
    }
    val categories = remember { listOf("کاری", "شخصی", "شیفت", "تعمیرات", "عمومی") }

    val colors = AppTheme.colors
    Dialog(
        onDismissRequest = {
            hapticManager.performSelectionFeedback()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .widthIn(max = 440.dp)
                .imePadding()
                .testTag("add_edit_task_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = colors.cardBg,
            border = BorderStroke(0.85.dp, colors.cardBorder),
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppModalHeader(
                    title = if (task == null) "ثبت کار یا یادآوری جدید" else "ویرایش کار",
                    subtitle = "عنوان، اولویت، زمان و تکرار یادآوری را تنظیم کنید",
                    icon = Icons.Default.NotificationsActive,
                    accentColor = colors.primaryAccent
                )

                HorizontalDivider(color = colors.divider, thickness = 0.75.dp)

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (titleError != null && it.isNotBlank()) titleError = null
                    },
                    label = { Text("عنوان کار *") },
                    placeholder = { Text("مثلاً: تحویل گزارش نوبت یا چک تجهیزات") },
                    isError = titleError != null,
                    supportingText = titleError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_task_title")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("توضیحات (اختیاری)") },
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_task_description")
                )

                // Date & Time using redesigned compact pickers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppSelectorField(
                        label = "تاریخ",
                        value = dueDate.toPersianDigits(),
                        icon = Icons.Default.CalendarToday,
                        onClick = {
                            hapticManager.performSelectionFeedback()
                            showDatePicker = true
                        },
                        modifier = Modifier
                            .weight(1.15f)
                            .testTag("task_date_picker_field")
                    )

                    AppSelectorField(
                        label = "ساعت",
                        value = dueTime.toPersianDigits(),
                        icon = Icons.Default.Schedule,
                        onClick = {
                            hapticManager.performSelectionFeedback()
                            showTimePicker = true
                        },
                        modifier = Modifier
                            .weight(0.95f)
                            .testTag("task_time_picker_field")
                    )
                }

                // Read-only shift hint badge for selected date
                if (!shiftOnDueDate.isNullOrBlank()) {
                    Surface(
                        color = colors.primarySoftBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkOutline,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "شیفت شما در این تاریخ: $shiftOnDueDate",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primaryAccent
                            )
                        }
                    }
                }

                // Priority chips
                Text(
                    text = "اولویت:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TaskPriority.entries.forEach { p ->
                        val isSelected = priority == p
                        val accent = when (p) {
                            TaskPriority.URGENT -> colors.danger
                            TaskPriority.HIGH -> colors.warning
                            TaskPriority.NORMAL -> colors.primaryAccent
                        }
                        Surface(
                            onClick = {
                                hapticManager.performSelectionFeedback()
                                priority = p
                            },
                            color = if (isSelected) accent else colors.cardSubtleBg,
                            shape = RoundedCornerShape(10.dp),
                            border = if (isSelected) null else BorderStroke(0.8.dp, colors.cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("task_priority_${p.code}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = p.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) com.example.ui.theme.readableOnColor(accent) else colors.textSecondary
                                )
                            }
                        }
                    }
                }

                // Category chips
                Text(
                    text = "دسته‌بندی:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = category == cat
                        Surface(
                            onClick = {
                                hapticManager.performSelectionFeedback()
                                category = cat
                            },
                            color = if (isSelected) colors.primaryAccent else colors.cardSubtleBg,
                            shape = RoundedCornerShape(8.dp),
                            border = if (isSelected) null else BorderStroke(0.8.dp, colors.cardBorder),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) colors.onPrimaryAccent else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Repeat rule chips
                Text(
                    text = "تکرار یادآور:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TaskRepeatRule.entries.forEach { rule ->
                        val isSelected = repeatRule == rule
                        Surface(
                            onClick = {
                                hapticManager.performSelectionFeedback()
                                repeatRule = rule
                            },
                            color = if (isSelected) colors.info else colors.cardSubtleBg,
                            shape = RoundedCornerShape(8.dp),
                            border = if (isSelected) null else BorderStroke(0.8.dp, colors.cardBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("task_repeat_${rule.code}")
                        ) {
                            Text(
                                text = rule.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) com.example.ui.theme.readableOnColor(colors.info) else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Reminder switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            hapticManager.performSelectionFeedback()
                            hasReminder = !hasReminder
                        }
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "فعال بودن اعلان یادآوری",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                    Switch(
                        checked = hasReminder,
                        onCheckedChange = {
                            hapticManager.performSelectionFeedback()
                            hasReminder = it
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppOutlinedButton(
                        text = "انصراف",
                        onClick = {
                            hapticManager.performButtonFeedback()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    AppPrimaryButton(
                        text = "ذخیره",
                        onClick = {
                            val trimmedTitle = title.trim()
                            if (trimmedTitle.isBlank()) {
                                hapticManager.performErrorFeedback()
                                titleError = "لطفاً عنوان کار را وارد کنید"
                                return@AppPrimaryButton
                            }
                            val newTask = (task ?: TaskEntity(
                                title = trimmedTitle,
                                dueDate = dueDate
                            )).copy(
                                title = trimmedTitle,
                                description = description.trim(),
                                category = category,
                                dueDate = dueDate,
                                dueTime = dueTime.trim(),
                                hasReminder = hasReminder,
                                priority = priority.code,
                                repeatRule = repeatRule.code
                            )
                            onSave(newTask)
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("save_task_btn")
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        PersianDatePickerDialog(
            initialDate = selectedJalaliDate,
            onDateSelected = { selectedDate ->
                dueDate = "%04d/%02d/%02d".format(selectedDate.year, selectedDate.month, selectedDate.day)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showTimePicker) {
        PersianTimePickerDialog(
            initialTime = dueTime,
            title = "انتخاب ساعت یادآوری",
            onTimeSelected = { formatted ->
                dueTime = formatted
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }
}
