
package com.fsociety.attendancemanager.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fsociety.attendancemanager.data.local.entities.AttendanceRecordEntity
import com.fsociety.attendancemanager.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AttendanceRecordViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    private val _selectedSessionId = MutableStateFlow<Int?>(null)

    val selectedSessionId = _selectedSessionId.asStateFlow()

    val attendanceRecords = _selectedSessionId
        .flatMapLatest { sessionId ->
            if (sessionId == null) {
                flowOf(emptyList())
            } else {
                repository.getAttendanceRecords(sessionId)
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    fun selectSession(sessionId: Int) {
        _selectedSessionId.value = sessionId
    }

    suspend fun saveAttendanceList(
        records: List<AttendanceRecordEntity>
    ) {
        if (records.isEmpty()) return

        repository.saveAttendanceRecords(records)
    }

    fun saveAttendance(record: AttendanceRecordEntity) {
        viewModelScope.launch {
            repository.saveAttendanceRecord(record)
        }
    }

    suspend fun getAttendanceRecordsOnce(
        sessionId: Int
    ): List<AttendanceRecordEntity> {
        return repository.getAttendanceRecords(sessionId).first()
    }
}
