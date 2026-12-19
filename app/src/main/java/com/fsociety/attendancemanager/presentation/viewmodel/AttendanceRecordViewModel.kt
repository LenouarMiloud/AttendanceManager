
package com.fsociety.attendancemanager.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fsociety.attendancemanager.data.local.entities.AttendanceRecordEntity
import com.fsociety.attendancemanager.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AttendanceRecordViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    private val _selectedSessionId = MutableStateFlow<Int?>(null)

    val selectedSessionId: StateFlow<Int?> =
        _selectedSessionId.asStateFlow()

    val attendanceRecords = _selectedSessionId
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun selectSession(sessionId: Int) {
        _selectedSessionId.value = sessionId
    }

    fun getRecords(sessionId: Int) =
        repository.getAttendanceRecords(sessionId)

    fun saveAttendance(record: AttendanceRecordEntity) {
        viewModelScope.launch {
            repository.saveAttendanceRecord(record)
        }
    }

    fun saveAttendanceList(records: List<AttendanceRecordEntity>) {
        viewModelScope.launch {
            repository.saveAttendanceRecords(records)
        }
    }
}
