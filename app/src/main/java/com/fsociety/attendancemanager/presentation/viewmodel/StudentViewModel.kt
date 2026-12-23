package com.fsociety.attendancemanager.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fsociety.attendancemanager.data.local.entities.StudentEntity
import com.fsociety.attendancemanager.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudentViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    private val _selectedClassId = MutableStateFlow<Int?>(null)

    val selectedClassId: StateFlow<Int?> =
        _selectedClassId.asStateFlow()

    val students = _selectedClassId
        .flatMapLatest { classId ->
            if (classId == null) {
                flowOf(emptyList())
            } else {
                repository.getStudentsByClass(classId)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectClass(classId: Int) {
        _selectedClassId.value = classId
    }

    fun addStudent(
        classId: Int,
        firstName: String,
        lastName: String,
        studentNumber: String?
    ) {
        viewModelScope.launch {
            repository.insertStudent(
                StudentEntity(
                    classId = classId,
                    firstName = firstName.trim(),
                    lastName = lastName.trim(),
                    studentNumber = studentNumber
                        ?.trim()
                        ?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    fun updateStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.updateStudent(student)
        }
    }

    fun deactivateStudent(studentId: Int) {
        viewModelScope.launch {
            repository.deactivateStudent(studentId)
        }
    }
}