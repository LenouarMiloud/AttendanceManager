
package com.fsociety.attendancemanager.presentation.classes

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
import com.fsociety.attendancemanager.data.local.entities.AcademicYearEntity
import com.fsociety.attendancemanager.data.local.entities.ClassEntity
import com.fsociety.attendancemanager.presentation.viewmodel.AcademicYearViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.ClassViewModel

@Composable
fun ClassesScreen(
    academicYearViewModel: AcademicYearViewModel,
    classViewModel: ClassViewModel
) {
    val academicYears by academicYearViewModel.academicYears.collectAsState()
    val classes by classViewModel.classes.collectAsState()

    var selectedYearId by remember { mutableStateOf<Int?>(null) }
    var yearMenuExpanded by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(academicYears) {
        if (selectedYearId == null && academicYears.isNotEmpty()) {
            selectedYearId = academicYears.first().id
        }
    }

    LaunchedEffect(selectedYearId) {
        selectedYearId?.let { classViewModel.selectAcademicYear(it) }
    }

    val selectedYear = academicYears.firstOrNull {
        it.id == selectedYearId
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "إدارة الأقسام",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "السنة الدراسية",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column {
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
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = { showAddDialog = true },
                enabled = selectedYearId != null
            ) {
                Text("إضافة قسم")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {
            academicYears.isEmpty() -> {
                Text("لا توجد سنة دراسية. أضف سنة دراسية أولاً.")
            }

            classes.isEmpty() -> {
                Text("لا توجد أقسام في هذه السنة الدراسية.")
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(classes, key = { it.id }) { classEntity ->
                        ClassItem(classEntity)
                    }
                }
            }
        }
    }

    if (showAddDialog && selectedYearId != null) {
        AddClassDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, level ->
                classViewModel.addClass(
                    academicYearId = selectedYearId!!,
                    name = name,
                    level = level
                )
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun ClassItem(classEntity: ClassEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = classEntity.name,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "المستوى: ${classEntity.level}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun AddClassDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit
) {
    var className by remember { mutableStateOf("") }
    var classLevel by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة قسم جديد") },
        text = {
            Column {
                OutlinedTextField(
                    value = className,
                    onValueChange = { className = it },
                    label = { Text("اسم القسم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = classLevel,
                    onValueChange = { classLevel = it },
                    label = { Text("المستوى الدراسي") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (className.isNotBlank() && classLevel.isNotBlank()) {
                        onAdd(className.trim(), classLevel.trim())
                    }
                },
                enabled = className.isNotBlank() && classLevel.isNotBlank()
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