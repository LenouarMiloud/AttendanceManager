
package com.fsociety.attendancemanager.presentation.students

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
import com.fsociety.attendancemanager.data.local.entities.StudentEntity
import com.fsociety.attendancemanager.presentation.viewmodel.AcademicYearViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.ClassViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.StudentViewModel

@Composable
fun StudentsScreen(
    academicYearViewModel: AcademicYearViewModel,
    classViewModel: ClassViewModel,
    studentViewModel: StudentViewModel
) {
    val academicYears by academicYearViewModel.academicYears.collectAsState()
    val classes by classViewModel.classes.collectAsState()
    val students by studentViewModel.students.collectAsState()

    var selectedYearId by remember { mutableStateOf<Int?>(null) }
    var selectedClassId by remember { mutableStateOf<Int?>(null) }

    var yearMenuExpanded by remember { mutableStateOf(false) }
    var classMenuExpanded by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var studentToEdit by remember { mutableStateOf<StudentEntity?>(null) }
    var studentToDeactivate by remember { mutableStateOf<StudentEntity?>(null) }

    LaunchedEffect(academicYears) {
        if (selectedYearId == null && academicYears.isNotEmpty()) {
            selectedYearId = academicYears.first().id
        }
    }

    LaunchedEffect(selectedYearId) {
        selectedYearId?.let {
            classViewModel.selectAcademicYear(it)
            selectedClassId = null
        }
    }

    LaunchedEffect(classes) {
        if (classes.isNotEmpty() &&
            classes.none { it.id == selectedClassId }
        ) {
            selectedClassId = classes.first().id
        }
    }

    LaunchedEffect(selectedClassId) {
        selectedClassId?.let {
            studentViewModel.selectClass(it)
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
            text = "إدارة التلاميذ",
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

        Spacer(modifier = Modifier.height(12.dp))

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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = { showAddDialog = true },
                enabled = selectedClassId != null
            ) {
                Text("إضافة تلميذ")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "عدد التلاميذ: ${students.size}",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        when {
            academicYears.isEmpty() -> {
                Text("لا توجد سنة دراسية.")
            }

            classes.isEmpty() -> {
                Text("لا توجد أقسام في هذه السنة الدراسية.")
            }

            students.isEmpty() -> {
                Text("لا يوجد تلاميذ في هذا القسم.")
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(students, key = { it.id }) { student ->
                        StudentItem(
                            student = student,
                            onEdit = { studentToEdit = student },
                            onDeactivate = {
                                studentToDeactivate = student
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog && selectedClassId != null) {
        AddStudentDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { firstName, lastName, studentNumber ->
                studentViewModel.addStudent(
                    classId = selectedClassId!!,
                    firstName = firstName,
                    lastName = lastName,
                    studentNumber = studentNumber
                )
                showAddDialog = false
            }
        )
    }

    studentToEdit?.let { student ->
        EditStudentDialog(
            student = student,
            onDismiss = { studentToEdit = null },
            onSave = { updatedStudent ->
                studentViewModel.updateStudent(updatedStudent)
                studentToEdit = null
            }
        )
    }
    studentToDeactivate?.let { student ->
        AlertDialog(
            onDismissRequest = {
                studentToDeactivate = null
            },
            title = {
                Text("تعطيل التلميذ")
            },
            text = {
                Text(
                    "هل تريد تعطيل التلميذ " +
                            "${student.firstName} ${student.lastName}؟ " +
                            "ستبقى سجلات حضوره وغيابه محفوظة."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        studentViewModel.deactivateStudent(student.id)
                        studentToDeactivate = null
                    }
                ) {
                    Text(
                        "تأكيد التعطيل",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        studentToDeactivate = null
                    }
                ) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun StudentItem(
    student: StudentEntity,
    onEdit: () -> Unit,
    onDeactivate: () -> Unit
) {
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
                text = "${student.lastName} ${student.firstName}",
                style = MaterialTheme.typography.titleMedium
            )

            if (!student.studentNumber.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "رقم التسجيل: ${student.studentNumber}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(onClick = onEdit) {
                    Text("تعديل")
                }

                TextButton(onClick = onDeactivate) {
                    Text(
                        "تعطيل",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun AddStudentDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String?) -> Unit
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var studentNumber by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة تلميذ جديد") },
        text = {
            Column {
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("اللقب") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("الاسم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = studentNumber,
                    onValueChange = { studentNumber = it },
                    label = { Text("رقم التسجيل (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (firstName.isNotBlank() && lastName.isNotBlank()) {
                        onAdd(
                            firstName.trim(),
                            lastName.trim(),
                            studentNumber.trim().takeIf { it.isNotEmpty() }
                        )
                    }
                },
                enabled = firstName.isNotBlank() && lastName.isNotBlank()
            ) {
                Text("إضافة")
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
private fun EditStudentDialog(
    student: StudentEntity,
    onDismiss: () -> Unit,
    onSave: (StudentEntity) -> Unit
) {
    var firstName by remember(student.id) {
        mutableStateOf(student.firstName)
    }

    var lastName by remember(student.id) {
        mutableStateOf(student.lastName)
    }

    var studentNumber by remember(student.id) {
        mutableStateOf(student.studentNumber.orEmpty())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تعديل بيانات التلميذ") },
        text = {
            Column {
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("اللقب") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("الاسم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = studentNumber,
                    onValueChange = { studentNumber = it },
                    label = { Text("رقم التسجيل") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (firstName.isNotBlank() && lastName.isNotBlank()) {
                        onSave(
                            student.copy(
                                firstName = firstName.trim(),
                                lastName = lastName.trim(),
                                studentNumber = studentNumber.trim()
                                    .takeIf { it.isNotEmpty() }
                            )
                        )
                    }
                },
                enabled = firstName.isNotBlank() && lastName.isNotBlank()
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
