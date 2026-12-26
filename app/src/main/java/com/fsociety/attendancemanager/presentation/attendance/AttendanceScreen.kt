
package com.fsociety.attendancemanager.presentation.attendance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fsociety.attendancemanager.presentation.viewmodel.AcademicYearViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.ClassViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.StudentViewModel

@Composable
fun AttendanceScreen(
    academicYearViewModel: AcademicYearViewModel,
    classViewModel: ClassViewModel,
    studentViewModel: StudentViewModel
) {
    val currentYear by academicYearViewModel.currentAcademicYear.collectAsState()
    val classes by classViewModel.classes.collectAsState()
    val students by studentViewModel.students.collectAsState()

    var selectedClassId by remember { mutableStateOf<Int?>(null) }
    var classMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(currentYear?.id) {
        currentYear?.let {
            classViewModel.selectAcademicYear(it.id)
            selectedClassId = null
        }
    }

    LaunchedEffect(selectedClassId) {
        selectedClassId?.let {
            studentViewModel.selectClass(it)
        }
    }

    val selectedClass = classes.find { it.id == selectedClassId }
    val activeStudents = students.filter { it.isActive }

    Column(
        modifier = Modifier
            .fillMaxSize()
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

                Column {
                    Text(
                        text = "القسم",
                        style = MaterialTheme.typography.labelLarge
                    )

                    OutlinedButton(
                        onClick = { classMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = selectedClass?.name
                                ?: "اختر القسم"
                        )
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
                                    Text(
                                        "${classEntity.name} - ${classEntity.level}"
                                    )
                                },
                                onClick = {
                                    selectedClassId = classEntity.id
                                    classMenuExpanded = false
                                }
                            )
                        }
                    }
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
                        Text(
                            text = "عدد التلاميذ: ${activeStudents.size}"
                        )

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 400.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                items = activeStudents,
                                key = { it.id }
                            ) { student ->
                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${student.lastName} ${student.firstName}"
                                        )

                                        Text(
                                            text = student.studentNumber
                                                ?: ""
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
