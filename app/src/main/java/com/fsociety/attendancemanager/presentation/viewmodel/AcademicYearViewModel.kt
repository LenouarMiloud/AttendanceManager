
package com.fsociety.attendancemanager.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fsociety.attendancemanager.data.local.entities.AcademicYearEntity
import com.fsociety.attendancemanager.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class AcademicYearViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    val academicYears = repository.getAllAcademicYears()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val currentAcademicYear = repository.getCurrentAcademicYear()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    init {
        createDefaultAcademicYearIfNeeded()
    }

    private fun createDefaultAcademicYearIfNeeded() {
        viewModelScope.launch {

            val existingYear = repository
                .getCurrentAcademicYear()
                .first()

            if (existingYear == null) {

                val today = Calendar.getInstance()
                val currentYear = today.get(Calendar.YEAR)
                val currentMonth = today.get(Calendar.MONTH)

                val startYear = if (
                    currentMonth >= Calendar.SEPTEMBER
                ) {
                    currentYear
                } else {
                    currentYear - 1
                }

                val startDate = Calendar.getInstance().apply {
                    set(startYear, Calendar.SEPTEMBER, 1, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis

                val endDate = Calendar.getInstance().apply {
                    set(startYear + 1, Calendar.AUGUST, 31, 23, 59, 59)
                    set(Calendar.MILLISECOND, 999)
                }.timeInMillis

                repository.insertAcademicYear(
                    AcademicYearEntity(
                        name = "$startYear-${startYear + 1}",
                        startDate = startDate,
                        endDate = endDate,
                        isCurrent = true
                    )
                )
            }
        }
    }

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
