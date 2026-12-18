package com.fsociety.attendancemanager.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fsociety.attendancemanager.data.local.entities.AcademicYearEntity
import com.fsociety.attendancemanager.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AcademicYearViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    val academicYears = repository.getAllAcademicYears()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val currentAcademicYear = repository.getCurrentAcademicYear()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun addAcademicYear(
        name: String,
        startDate: Long,
        endDate: Long
    ) {
        viewModelScope.launch {
            repository.insertAcademicYear(
                AcademicYearEntity(
                    name = name,
                    startDate = startDate,
                    endDate = endDate
                )
            )
        }
    }
}