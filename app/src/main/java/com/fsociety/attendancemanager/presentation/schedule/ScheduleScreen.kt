
package com.fsociety.attendancemanager.presentation.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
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

    LaunchedEffect(academicYears) {
        if (selectedYearId == null && academicYears.isNotEmpty()) {
            selectedYearId = academicYears.first().id
        }
    }

    LaunchedEffect(selectedYearId) {
        selectedYearId?.let {
            classViewModel.selectAcademicYear(it)
        }
        selectedClassId = null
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

        Spacer(modifier = Modifier.height(20.dp))

        when {
            academicYears.isEmpty() -> {
                Text("لا توجد سنة دراسية.")
            }

            classes.isEmpty() -> {
                Text("لا توجد أقسام نشطة في هذه السنة الدراسية.")
            }

            selectedClassId == null -> {
                Text("اختر قسماً لعرض جدوله الأسبوعي.")
            }

            schedules.isEmpty() -> {
                Text("لم يتم إعداد جدول لهذا القسم بعد.")
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        schedules,
                        key = { it.id }
                    ) { schedule ->
                        ScheduleItem(schedule)
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleItem(
    schedule: ClassScheduleEntity
) {
    val days = mapOf(
        1 to "الإثنين",
        2 to "الثلاثاء",
        3 to "الأربعاء",
        4 to "الخميس",
        5 to "الجمعة",
        6 to "السبت",
        7 to "الأحد"
    )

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

            Text(
                text = "اليوم: ${days[schedule.dayOfWeek] ?: "غير محدد"}"
            )

            Text(
                text = "التوقيت: ${
                    schedule.startTime ?: "--:--"
                } - ${
                    schedule.endTime ?: "--:--"
                }"
            )
        }
    }
}
