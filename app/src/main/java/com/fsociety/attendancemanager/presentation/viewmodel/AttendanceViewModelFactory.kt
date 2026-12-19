
package com.fsociety.attendancemanager.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.fsociety.attendancemanager.data.local.database.DatabaseProvider
import com.fsociety.attendancemanager.data.repository.AttendanceRepository

class AttendanceViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    private val database =
        DatabaseProvider.getDatabase(context)

    private val repository = AttendanceRepository(
        academicYearDao = database.academicYearDao(),
        classDao = database.classDao(),
        studentDao = database.studentDao(),
        classScheduleDao = database.classScheduleDao(),
        attendanceSessionDao = database.attendanceSessionDao(),
        attendanceRecordDao = database.attendanceRecordDao()
    )

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        return when {

            modelClass.isAssignableFrom(
                AcademicYearViewModel::class.java
            ) -> AcademicYearViewModel(repository) as T

            modelClass.isAssignableFrom(
                ClassViewModel::class.java
            ) -> ClassViewModel(repository) as T

            modelClass.isAssignableFrom(
                StudentViewModel::class.java
            ) -> StudentViewModel(repository) as T

            modelClass.isAssignableFrom(
                ClassScheduleViewModel::class.java
            ) -> ClassScheduleViewModel(repository) as T

            modelClass.isAssignableFrom(
                AttendanceSessionViewModel::class.java
            ) -> AttendanceSessionViewModel(repository) as T

            modelClass.isAssignableFrom(
                AttendanceRecordViewModel::class.java
            ) -> AttendanceRecordViewModel(repository) as T

            else -> throw IllegalArgumentException(
                "Unknown ViewModel class: ${modelClass.name}"
            )
        }
    }
}
