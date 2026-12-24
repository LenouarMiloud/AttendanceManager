
package com.fsociety.attendancemanager.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fsociety.attendancemanager.data.local.entities.ClassScheduleEntity
import com.fsociety.attendancemanager.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ClassScheduleViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    private val selectedClassId = MutableStateFlow<Int?>(null)

    val schedules = selectedClassId
        .flatMapLatest { classId ->
            if (classId == null) {
                flowOf(emptyList())
            } else {
                repository.getClassSchedule(classId)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectClass(classId: Int) {
        selectedClassId.value = classId
    }

    fun addSchedule(
        classId: Int,
        sessionNumber: Int,
        dayOfWeek: Int,
        startTime: String?,
        endTime: String?
    ) {
        viewModelScope.launch {
            repository.insertSchedule(
                ClassScheduleEntity(
                    classId = classId,
                    sessionNumber = sessionNumber,
                    dayOfWeek = dayOfWeek,
                    startTime = startTime,
                    endTime = endTime
                )
            )
        }
    }

    fun updateSchedule(schedule: ClassScheduleEntity) {
        viewModelScope.launch {
            repository.updateSchedule(schedule)
        }
    }
}
