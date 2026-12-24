
package com.fsociety.attendancemanager.presentation.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fsociety.attendancemanager.data.local.entities.ClassScheduleEntity
import com.fsociety.attendancemanager.presentation.viewmodel.AcademicYearViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.ClassViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.ClassScheduleViewModel

private val availableDays = listOf(
    7 to "الأحد",
    1 to "الإثنين",
    2 to "الثلاثاء",
    3 to "الأربعاء"
)

@Composable
fun ScheduleScreen(
    academicYearViewModel: AcademicYearViewModel,
    classViewModel: ClassViewModel,
    scheduleViewModel: ClassScheduleViewModel
) {
    val academicYears by academicYearViewModel.academicYears.collectAsState()
    val classes by classViewModel.classes.collectAsState()
    val schedules by scheduleViewModel.schedules.collectAsState()

    var selectedYearId by remember { mutableStateOf<Int?>(null) }
    var selectedClassId by remember { mutableStateOf<Int?>(null) }

    var yearMenuExpanded by remember { mutableStateOf(false) }
    var classMenuExpanded by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }

    LaunchedEffect(academicYears) {
        if (selectedYearId == null && academicYears.isNotEmpty()) {
            selectedYearId = academicYears.first().id
        }
    }

    LaunchedEffect(selectedYearId) {
        selectedClassId = null
        selectedYearId?.let {
            classViewModel.selectAcademicYear(it)
        }
    }

    LaunchedEffect(classes) {
        if (selectedClassId == null && classes.isNotEmpty()) {
            selectedClassId = classes.first().id
        }
    }

    LaunchedEffect(selectedClassId) {
        selectedClassId?.let {
            scheduleViewModel.selectClass(it)
        }
    }

    val selectedYear = academicYears.firstOrNull {
        it.id == selectedYearId
    }

    val selectedClass = classes.firstOrNull {
        it.id == selectedClassId
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "الجدول الأسبوعي",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "السنة الدراسية",
            style = MaterialTheme.typography.titleMedium
        )

        TextButton(
            onClick = { yearMenuExpanded = true },
            enabled = academicYears.isNotEmpty()
        ) {
            Text(selectedYear?.name ?: "اختر السنة الدراسية")
        }

        DropdownMenu(
            expanded = yearMenuExpanded,
            onDismissRequest = { yearMenuExpanded = false }
        ) {
            academicYears.forEach { year ->
                DropdownMenuItem(
                    text = { Text(year.name) },
                    onClick = {
                        selectedYearId = year.id
                        yearMenuExpanded = false
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "القسم",
            style = MaterialTheme.typography.titleMedium
        )

        TextButton(
            onClick = { classMenuExpanded = true },
            enabled = classes.isNotEmpty()
        ) {
            Text(selectedClass?.name ?: "اختر القسم")
        }

        DropdownMenu(
            expanded = classMenuExpanded,
            onDismissRequest = { classMenuExpanded = false }
        ) {
            classes.forEach { classEntity ->
                DropdownMenuItem(
                    text = { Text(classEntity.name) },
                    onClick = {
                        selectedClassId = classEntity.id
                        classMenuExpanded = false
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { showScheduleDialog = true },
            enabled = selectedClassId != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("إعداد / تعديل الحصتين")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "الحصص الأسبوعية",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        when {
            academicYears.isEmpty() -> {
                Text("لا توجد سنة دراسية.")
            }

            classes.isEmpty() -> {
                Text("لا توجد أقسام نشطة في هذه السنة الدراسية.")
            }

            selectedClassId == null -> {
                Text("اختر قسماً لعرض جدوله.")
            }

            schedules.isEmpty() -> {
                Text("لم يتم إعداد جدول لهذا القسم بعد.")
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(schedules, key = { it.id }) { schedule ->
                        ScheduleItem(schedule)
                    }
                }
            }
        }
    }

    if (showScheduleDialog && selectedClassId != null) {
        ScheduleEditorDialog(
            classId = selectedClassId!!,
            existingSchedules = schedules,
            onDismiss = { showScheduleDialog = false },
            onSave = { updatedSchedules ->
                updatedSchedules.forEach { schedule ->
                    val existing = schedules.firstOrNull {
                        it.sessionNumber == schedule.sessionNumber
                    }

                    if (existing == null) {
                        scheduleViewModel.addSchedule(
                            classId = schedule.classId,
                            sessionNumber = schedule.sessionNumber,
                            dayOfWeek = schedule.dayOfWeek,
                            startTime = schedule.startTime,
                            endTime = schedule.endTime
                        )
                    } else {
                        scheduleViewModel.updateSchedule(
                            schedule.copy(id = existing.id)
                        )
                    }
                }

                showScheduleDialog = false
            }
        )
    }
}

@Composable
private fun ScheduleItem(schedule: ClassScheduleEntity) {
    val dayName = availableDays.firstOrNull {
        it.first == schedule.dayOfWeek
    }?.second ?: "غير محدد"

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "الحصة ${schedule.sessionNumber}",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text("اليوم: $dayName")

            Text(
                "التوقيت: ${schedule.startTime ?: "--:--"} - " +
                        "${schedule.endTime ?: "--:--"}"
            )
        }
    }
}

@Composable
private fun ScheduleEditorDialog(
    classId: Int,
    existingSchedules: List<ClassScheduleEntity>,
    onDismiss: () -> Unit,
    onSave: (List<ClassScheduleEntity>) -> Unit
) {
    val firstSession = existingSchedules.firstOrNull {
        it.sessionNumber == 1
    }

    val secondSession = existingSchedules.firstOrNull {
        it.sessionNumber == 2
    }

    var firstDay by remember(classId) {
        mutableStateOf(firstSession?.dayOfWeek ?: 7)
    }
    var secondDay by remember(classId) {
        mutableStateOf(secondSession?.dayOfWeek ?: 1)
    }

    var firstStart by remember(classId) {
        mutableStateOf(firstSession?.startTime ?: "08:00")
    }
    var firstEnd by remember(classId) {
        mutableStateOf(firstSession?.endTime ?: "09:00")
    }

    var secondStart by remember(classId) {
        mutableStateOf(secondSession?.startTime ?: "08:00")
    }
    var secondEnd by remember(classId) {
        mutableStateOf(secondSession?.endTime ?: "09:00")
    }

    var errorMessage by remember(classId) {
        mutableStateOf<String?>(null)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("إعداد الحصتين الأسبوعيتين")
        },
        text = {
            Column {
                Text(
                    text = "الحصة الأولى",
                    style = MaterialTheme.typography.titleMedium
                )

                DaySelector(
                    selectedDay = firstDay,
                    onDaySelected = { firstDay = it }
                )

                OutlinedTextField(
                    value = firstStart,
                    onValueChange = { firstStart = it },
                    label = { Text("وقت البداية (مثال 08:00)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = firstEnd,
                    onValueChange = { firstEnd = it },
                    label = { Text("وقت النهاية (مثال 09:00)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "الحصة الثانية",
                    style = MaterialTheme.typography.titleMedium
                )

                DaySelector(
                    selectedDay = secondDay,
                    onDaySelected = { secondDay = it }
                )

                OutlinedTextField(
                    value = secondStart,
                    onValueChange = { secondStart = it },
                    label = { Text("وقت البداية (مثال 08:00)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = secondEnd,
                    onValueChange = { secondEnd = it },
                    label = { Text("وقت النهاية (مثال 09:00)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                errorMessage?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val timePattern = Regex("^([01][0-9]|2[0-3]):[0-5][0-9]$")

                    when {
                        firstDay == secondDay -> {
                            errorMessage = "يجب اختيار يومين مختلفين."
                        }

                        !timePattern.matches(firstStart) ||
                                !timePattern.matches(firstEnd) ||
                                !timePattern.matches(secondStart) ||
                                !timePattern.matches(secondEnd) -> {
                            errorMessage = "أدخل الوقت بصيغة صحيحة مثل 08:30."
                        }

                        firstStart >= firstEnd ||
                                secondStart >= secondEnd -> {
                            errorMessage = "وقت النهاية يجب أن يكون بعد وقت البداية."
                        }

                        else -> {
                            onSave(
                                listOf(
                                    ClassScheduleEntity(
                                        id = firstSession?.id ?: 0,
                                        classId = classId,
                                        sessionNumber = 1,
                                        dayOfWeek = firstDay,
                                        startTime = firstStart,
                                        endTime = firstEnd
                                    ),
                                    ClassScheduleEntity(
                                        id = secondSession?.id ?: 0,
                                        classId = classId,
                                        sessionNumber = 2,
                                        dayOfWeek = secondDay,
                                        startTime = secondStart,
                                        endTime = secondEnd
                                    )
                                )
                            )
                        }
                    }
                }
            ) {
                Text("حفظ الجدول")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun DaySelector(
    selectedDay: Int,
    onDaySelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedDayName = availableDays.firstOrNull {
        it.first == selectedDay
    }?.second ?: "اختر اليوم"

    Column {
        TextButton(onClick = { expanded = true }) {
            Text("اليوم: $selectedDayName")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            availableDays.forEach { day ->
                DropdownMenuItem(
                    text = { Text(day.second) },
                    onClick = {
                        onDaySelected(day.first)
                        expanded = false
                    }
                )
            }
        }
    }
}
