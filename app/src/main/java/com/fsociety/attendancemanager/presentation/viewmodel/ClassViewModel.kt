package com.fsociety.attendancemanager.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fsociety.attendancemanager.data.local.entities.ClassEntity
import com.fsociety.attendancemanager.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ClassViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    private val _selectedYearId = MutableStateFlow<Int?>(null)

    val selectedYearId: StateFlow<Int?> =
        _selectedYearId.asStateFlow()

    val classes = _selectedYearId
        .flatMapLatest { yearId ->
            if (yearId == null) {
                flowOf(emptyList())
            } else {
                repository.getClassesByYear(yearId)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectAcademicYear(yearId: Int) {
        _selectedYearId.value = yearId
    }

    fun addClass(
        academicYearId: Int,
        name: String,
        level: String
    ) {
        viewModelScope.launch {
            repository.insertClass(
                ClassEntity(
                    academicYearId = academicYearId,
                    name = name.trim(),
                    level = level.trim()
                )
            )
        }
    }
    fun deactivateClass(classId: Int) {
        viewModelScope.launch {
            repository.deactivateClass(classId)
        }
    }

    fun updateClass(classEntity: ClassEntity) {
        viewModelScope.launch {
            repository.updateClass(classEntity)
        }
    }
}