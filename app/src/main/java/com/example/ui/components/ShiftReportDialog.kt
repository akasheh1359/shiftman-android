package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.data.local.entities.ShiftReportEntity
import com.example.ui.theme.AppTheme

@Composable
fun ShiftReportDialog(
    initialDate: JalaliDate = JalaliDate.today(),
    existingReport: ShiftReportEntity? = null,
    onSave: (ShiftReportEntity) -> Unit,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val colors = AppTheme.colors

    var selectedDate by remember {
        mutableStateOf(
            if (existingReport != null) JalaliDate.fromIsoString(existingReport.date)
            else initialDate
        )
    }
    var title by remember { mutableStateOf(existingReport?.title ?: "گزارش شیفت") }
    var colleagues by remember { mutableStateOf(existingReport?.colleagues ?: "") }
    var eventsDescription by remember { mutableStateOf(existingReport?.eventsDescription ?: "") }
    var incidentsDescription by remember { mutableStateOf(existingReport?.incidentsDescription ?: "") }

    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        PersianDatePickerDialog(
            initialDate = selectedDate,
            onDateSelected = {
                selectedDate = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    AppModalDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("shift_report_dialog")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            AppModalHeader(
                title = "ثبت در دفتر گزارشات شیفت",
                subtitle = "ثبت رویدادها، تحویل و تحول و حوادث شیفت",
                icon = Icons.Default.Assignment,
                accentColor = colors.primaryAccent
            )

            AppSelectorField(
                label = "تاریخ گزارش (تقویم شمسی)",
                value = "${selectedDate.dayOfWeekName} ${selectedDate.day.toPersianDigits()} ${selectedDate.monthName} ${selectedDate.year.toPersianDigits()}",
                icon = Icons.Default.CalendarMonth,
                onClick = { showDatePicker = true },
                accentColor = colors.primaryAccent,
                testTag = "report_date_picker_btn"
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("عنوان گزارش", style = MaterialTheme.typography.labelSmall) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = colors.primaryAccent
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_title_input"),
                shape = RoundedCornerShape(10.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primaryAccent,
                    unfocusedBorderColor = colors.cardBorder
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = colleagues,
                onValueChange = { colleagues = it },
                label = { Text("همکاران حاضر در شیفت / تحویل‌گیرنده", style = MaterialTheme.typography.labelSmall) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = null,
                        tint = colors.primaryAccent
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_colleagues_input"),
                shape = RoundedCornerShape(10.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primaryAccent,
                    unfocusedBorderColor = colors.cardBorder
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = eventsDescription,
                onValueChange = { eventsDescription = it },
                label = { Text("شرح وقایع و اقدامات شیفت", style = MaterialTheme.typography.labelSmall) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Notes,
                        contentDescription = null,
                        tint = colors.primaryAccent
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_events_input"),
                shape = RoundedCornerShape(10.dp),
                minLines = 3,
                maxLines = 6,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primaryAccent,
                    unfocusedBorderColor = colors.cardBorder
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = incidentsDescription,
                onValueChange = { incidentsDescription = it },
                label = { Text("گزارش حوادث، خرابی یا معایب (در صورت وجود)", style = MaterialTheme.typography.labelSmall) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = colors.danger
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_incidents_input"),
                shape = RoundedCornerShape(10.dp),
                minLines = 2,
                maxLines = 5,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.danger,
                    unfocusedBorderColor = colors.cardBorder
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppOutlinedButton(
                    text = "انصراف",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    testTag = "cancel_report_btn"
                )
                AppPrimaryButton(
                    text = "ثبت در دفتر",
                    icon = Icons.Default.Check,
                    onClick = {
                        val entity = (existingReport ?: ShiftReportEntity(
                            date = selectedDate.toIsoString()
                        )).copy(
                            date = selectedDate.toIsoString(),
                            title = title.ifBlank { "گزارش شیفت" },
                            colleagues = colleagues.trim(),
                            eventsDescription = eventsDescription.trim(),
                            incidentsDescription = incidentsDescription.trim()
                        )
                        onSave(entity)
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "save_report_btn"
                )
            }
        }
    }
}
