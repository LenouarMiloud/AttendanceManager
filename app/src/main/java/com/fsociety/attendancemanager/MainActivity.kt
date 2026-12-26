
package com.fsociety.attendancemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fsociety.attendancemanager.presentation.viewmodel.AcademicYearViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.AttendanceRecordViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.AttendanceSessionViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.AttendanceViewModelFactory
import com.fsociety.attendancemanager.presentation.viewmodel.ClassScheduleViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.ClassViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.StudentViewModel
import com.fsociety.attendancemanager.ui.theme.AttendanceManagerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            AttendanceManagerTheme {

                val factory = AttendanceViewModelFactory(
                    applicationContext
                )

                val academicYearViewModel: AcademicYearViewModel =
                    viewModel(factory = factory)

                val classViewModel: ClassViewModel =
                    viewModel(factory = factory)

                val studentViewModel: StudentViewModel =
                    viewModel(factory = factory)

                val scheduleViewModel: ClassScheduleViewModel =
                    viewModel(factory = factory)

                val attendanceSessionViewModel: AttendanceSessionViewModel =
                    viewModel(factory = factory)

                val attendanceRecordViewModel: AttendanceRecordViewModel =
                    viewModel(factory = factory)

                AppNavigation(
                    academicYearViewModel = academicYearViewModel,
                    classViewModel = classViewModel,
                    studentViewModel = studentViewModel,
                    scheduleViewModel = scheduleViewModel,
                    attendanceSessionViewModel = attendanceSessionViewModel,
                    attendanceRecordViewModel = attendanceRecordViewModel
                )
            }
        }
    }
}
