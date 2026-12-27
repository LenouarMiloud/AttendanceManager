
package com.fsociety.attendancemanager.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fsociety.attendancemanager.data.local.entities.AttendanceSessionEntity
import com.fsociety.attendancemanager.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AttendanceSessionViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    private val selectedClassId = MutableStateFlow<Int?>(null)

    val attendanceSessions = selectedClassId
        .flatMapLatest { classId ->
            if (classId == null) {
                flowOf(emptyList())
            } else {
                repository.getAttendanceSessions(classId)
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

    suspend fun getOrCreateAttendanceSession(
        classId: Int,
        date: Long,
        sessionType: String,
        sessionNumber: Int?,
        note: String? = null
    ): Int {
        val existingSession = repository.findAttendanceSession(
            classId = classId,
            date = date,
            sessionType = sessionType,
            sessionNumber = sessionNumber
        )

        if (existingSession != null) {
            return existingSession.id
        }

        val sessionId = repository.insertAttendanceSession(
            AttendanceSessionEntity(
                classId = classId,
                date = date,
                sessionType = sessionType,
                sessionNumber = sessionNumber,
                note = note
            )
        )

        return sessionId.toInt()
    }

    suspend fun findExistingSessionId(
        classId: Int,
        date: Long,
        sessionType: String,
        sessionNumber: Int?
    ): Int? {
        return repository.findAttendanceSession(
            classId = classId,
            date = date,
            sessionType = sessionType,
            sessionNumber = sessionNumber
        )?.id
    }
}
