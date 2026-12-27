
package com.fsociety.attendancemanager.presentation.attendance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fsociety.attendancemanager.data.local.entities.AttendanceRecordEntity
import com.fsociety.attendancemanager.presentation.viewmodel.AcademicYearViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.AttendanceRecordViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.AttendanceSessionViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.ClassViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.ClassScheduleViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.StudentViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private const val DAILY = "DAILY"
private const val SESSION = "SESSION"

private fun todayUtcMillis(): Long {
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun getDayOfWeek(dateMillis: Long): Int {
    val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    calendar.timeInMillis = dateMillis

    return when (calendar.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SUNDAY -> 7
        Calendar.MONDAY -> 1
        Calendar.TUESDAY -> 2
        Calendar.WEDNESDAY -> 3
        else -> -1
    }
}

private fun getDayName(day: Int): String {
    return when (day) {
        7 -> "الأحد"
        1 -> "الإثنين"
        2 -> "الثلاثاء"
        3 -> "الأربعاء"
        else -> "غير متاح"
    }
}

private fun formatDate(dateMillis: Long): String {
    val formatter = SimpleDateFormat(
        "dd/MM/yyyy",
        Locale("ar", "DZ")
    )
    formatter.timeZone = TimeZone.getTimeZone("UTC")
    return formatter.format(dateMillis)
}

@Composable
fun AttendanceScreen(
    academicYearViewModel: AcademicYearViewModel,
    classViewModel: ClassViewModel,
    studentViewModel: StudentViewModel,
    scheduleViewModel: ClassScheduleViewModel,
    attendanceSessionViewModel: AttendanceSessionViewModel,
    attendanceRecordViewModel: AttendanceRecordViewModel
) {
    val currentYear by academicYearViewModel.currentAcademicYear.collectAsState()
    val classes by classViewModel.classes.collectAsState()
    val students by studentViewModel.students.collectAsState()
    val schedules by scheduleViewModel.schedules.collectAsState()

    var selectedClassId by remember { mutableStateOf<Int?>(null) }
    var classMenuExpanded by remember { mutableStateOf(false) }

    var selectedDateMillis by remember {
        mutableStateOf(todayUtcMillis())
    }

    var showDatePicker by remember { mutableStateOf(false) }

    var selectedType by remember {
        mutableStateOf(DAILY)
    }

    var selectedSessionNumber by remember {
        mutableStateOf<Int?>(null)
    }

    LaunchedEffect(currentYear?.id) {
        currentYear?.let {
            classViewModel.selectAcademicYear(it.id)
            selectedClassId = null
        }
    }

    LaunchedEffect(selectedClassId) {
        selectedClassId?.let {
            studentViewModel.selectClass(it)
            scheduleViewModel.selectClass(it)
        }

        selectedType = DAILY
        selectedSessionNumber = null
    }

    LaunchedEffect(selectedDateMillis) {
        selectedType = DAILY
        selectedSessionNumber = null
    }

    val selectedClass = classes.find { it.id == selectedClassId }

    val activeStudents = students.filter { it.isActive }

    var attendanceStatuses by remember {
        mutableStateOf<Map<Int, String>>(emptyMap())
    }

    val coroutineScope = rememberCoroutineScope()

    var isSaving by remember {
        mutableStateOf(false)
    }

    var saveMessage by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(
        selectedClassId,
        selectedDateMillis,
        selectedType,
        selectedSessionNumber,
        activeStudents.map { it.id }
    ) {
        val defaultStatuses = activeStudents.associate { student ->
            student.id to "PRESENT"
        }

        attendanceStatuses = defaultStatuses

        val classId = selectedClassId ?: return@LaunchedEffect

        val sessionNumber = if (selectedType == DAILY) {
            null
        } else {
            selectedSessionNumber ?: return@LaunchedEffect
        }

        val sessionId = attendanceSessionViewModel.findExistingSessionId(
            classId = classId,
            date = selectedDateMillis,
            sessionType = selectedType,
            sessionNumber = sessionNumber
        ) ?: return@LaunchedEffect

        val savedRecords = attendanceRecordViewModel
            .getAttendanceRecordsOnce(sessionId)

        val savedStatuses = savedRecords.associate { record ->
            record.studentId to record.status
        }

        attendanceStatuses = defaultStatuses + savedStatuses
    }

    val presentCount = activeStudents.count {
        attendanceStatuses[it.id] == "PRESENT" ||
                attendanceStatuses[it.id] == null
    }

    val absentCount = activeStudents.count {
        attendanceStatuses[it.id] == "ABSENT"
    }

    val lateCount = activeStudents.count {
        attendanceStatuses[it.id] == "LATE"
    }

    val selectedDay = getDayOfWeek(selectedDateMillis)

    val todaySchedules = schedules
        .filter { it.dayOfWeek == selectedDay }
        .sortedBy { it.sessionNumber }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDateMillis
        )

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            selectedDateMillis = it
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("تأكيد")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text("إلغاء")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "تسجيل الحضور والغياب",
            style = MaterialTheme.typography.headlineSmall
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "إعدادات تسجيل الحضور",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "السنة الدراسية: ${
                        currentYear?.name ?: "لا توجد سنة دراسية"
                    }"
                )

                Text("القسم")

                OutlinedButton(
                    onClick = { classMenuExpanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(selectedClass?.name ?: "اختر القسم")
                }

                DropdownMenu(
                    expanded = classMenuExpanded,
                    onDismissRequest = {
                        classMenuExpanded = false
                    }
                ) {
                    classes.forEach { classEntity ->
                        DropdownMenuItem(
                            text = {
                                Text("${classEntity.name} - ${classEntity.level}")
                            },
                            onClick = {
                                selectedClassId = classEntity.id
                                classMenuExpanded = false
                            }
                        )
                    }
                }

                Text("تاريخ التسجيل")

                OutlinedButton(
                    onClick = {
                        showDatePicker = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(formatDate(selectedDateMillis))
                }

                Text(
                    text = "اليوم: ${getDayName(selectedDay)}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "نوع التسجيل",
                    style = MaterialTheme.typography.titleMedium
                )

                OutlinedButton(
                    onClick = {
                        selectedType = DAILY
                        selectedSessionNumber = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (selectedType == DAILY) {
                            "✓ يوم كامل"
                        } else {
                            "يوم كامل"
                        }
                    )
                }

                if (selectedClassId != null) {
                    if (todaySchedules.isEmpty()) {
                        Text(
                            text = "لا توجد حصة مجدولة لهذا القسم في هذا اليوم."
                        )
                    } else {
                        todaySchedules.forEach { schedule ->
                            OutlinedButton(
                                onClick = {
                                    selectedType = SESSION
                                    selectedSessionNumber = schedule.sessionNumber
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val selected =
                                    selectedType == SESSION &&
                                            selectedSessionNumber == schedule.sessionNumber

                                val time = if (
                                    schedule.startTime != null &&
                                    schedule.endTime != null
                                ) {
                                    " (${schedule.startTime} - ${schedule.endTime})"
                                } else {
                                    ""
                                }

                                Text(
                                    text = if (selected) {
                                        "✓ الحصة ${schedule.sessionNumber}$time"
                                    } else {
                                        "الحصة ${schedule.sessionNumber}$time"
                                    }
                                )
                            }
                        }
                    }
                } else {
                    Text("اختر القسم لعرض حصصه.")
                }

                if (currentYear == null) {
                    Text("لم يتم العثور على سنة دراسية حالية.")
                } else if (classes.isEmpty()) {
                    Text("لا توجد أقسام نشطة في هذه السنة الدراسية.")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "قائمة التلاميذ",
                    style = MaterialTheme.typography.titleMedium
                )

                when {
                    selectedClassId == null -> {
                        Text("يرجى اختيار القسم أولًا.")
                    }

                    activeStudents.isEmpty() -> {
                        Text("لا يوجد تلاميذ نشطون في هذا القسم.")
                    }

                    else -> {

                        Text("إجمالي التلاميذ: ${activeStudents.size}")

                        Text(
                            text = "الحاضرون: $presentCount",
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "الغائبون: $absentCount",
                            color = MaterialTheme.colorScheme.error
                        )

                        Text(
                            text = "المتأخرون: $lateCount",
                            color = MaterialTheme.colorScheme.tertiary
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            activeStudents.forEach { student ->
                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {

                                        Text(
                                            text = "${student.lastName} ${student.firstName}",
                                            style = MaterialTheme.typography.titleMedium
                                        )

                                        if (!student.studentNumber.isNullOrBlank()) {
                                            Text(
                                                text = "رقم التلميذ: ${student.studentNumber}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }

                                        val currentStatus =
                                            attendanceStatuses[student.id] ?: "PRESENT"

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {

                                            OutlinedButton(
                                                onClick = {
                                                    attendanceStatuses =
                                                        attendanceStatuses + (student.id to "PRESENT")
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    if (currentStatus == "PRESENT") {
                                                        "✓ حاضر"
                                                    } else {
                                                        "حاضر"
                                                    }
                                                )
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    attendanceStatuses =
                                                        attendanceStatuses + (student.id to "ABSENT")
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    if (currentStatus == "ABSENT") {
                                                        "✓ غائب"
                                                    } else {
                                                        "غائب"
                                                    }
                                                )
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    attendanceStatuses =
                                                        attendanceStatuses + (student.id to "LATE")
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    if (currentStatus == "LATE") {
                                                        "✓ متأخر"
                                                    } else {
                                                        "متأخر"
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Button(
            onClick = {
                coroutineScope.launch {
                    val classId = selectedClassId ?: return@launch

                    val sessionNumber = if (selectedType == DAILY) {
                        null
                    } else {
                        selectedSessionNumber ?: return@launch
                    }

                    isSaving = true
                    saveMessage = null

                    try {
                        val sessionId =
                            attendanceSessionViewModel.getOrCreateAttendanceSession(
                                classId = classId,
                                date = selectedDateMillis,
                                sessionType = selectedType,
                                sessionNumber = sessionNumber
                            )

                        val records = activeStudents.map { student ->
                            AttendanceRecordEntity(
                                sessionId = sessionId,
                                studentId = student.id,
                                status = attendanceStatuses[student.id] ?: "PRESENT"
                            )
                        }

                        attendanceRecordViewModel.saveAttendanceList(records)

                        attendanceRecordViewModel.selectSession(sessionId)

                        saveMessage = "تم حفظ الحضور بنجاح."
                    } catch (exception: Exception) {
                        saveMessage = "تعذر حفظ الحضور. حاول مرة أخرى."
                    } finally {
                        isSaving = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = selectedClassId != null &&
                    activeStudents.isNotEmpty() &&
                    !isSaving &&
                    (selectedType == DAILY || selectedSessionNumber != null)
        ) {
            Text(
                if (isSaving) "جارٍ الحفظ..." else "حفظ الحضور"
            )
        }

        saveMessage?.let { message ->
            Text(
                text = message,
                color = if (message.startsWith("تم")) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }
    }
}