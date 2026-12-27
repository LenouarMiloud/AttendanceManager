
package com.fsociety.attendancemanager

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.fsociety.attendancemanager.presentation.attendance.AttendanceScreen
import com.fsociety.attendancemanager.presentation.classes.ClassesScreen
import com.fsociety.attendancemanager.presentation.schedule.ScheduleScreen
import com.fsociety.attendancemanager.presentation.students.StudentsScreen
import com.fsociety.attendancemanager.presentation.viewmodel.AcademicYearViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.AttendanceRecordViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.AttendanceSessionViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.ClassViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.ClassScheduleViewModel
import com.fsociety.attendancemanager.presentation.viewmodel.StudentViewModel

private object AppRoutes {
    const val CLASSES = "classes"
    const val STUDENTS = "students"
    const val SCHEDULE = "schedule"
    const val ATTENDANCE = "attendance"
}

@Composable
fun AppNavigation(
    academicYearViewModel: AcademicYearViewModel,
    classViewModel: ClassViewModel,
    studentViewModel: StudentViewModel,
    scheduleViewModel: ClassScheduleViewModel,
    attendanceSessionViewModel: AttendanceSessionViewModel,
    attendanceRecordViewModel: AttendanceRecordViewModel
) {
    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {

                NavigationBarItem(
                    selected = currentRoute == AppRoutes.CLASSES,
                    onClick = {
                        navController.navigate(AppRoutes.CLASSES) {
                            launchSingleTop = true
                        }
                    },
                    icon = {},
                    label = { Text("الأقسام") }
                )

                NavigationBarItem(
                    selected = currentRoute == AppRoutes.STUDENTS,
                    onClick = {
                        navController.navigate(AppRoutes.STUDENTS) {
                            launchSingleTop = true
                        }
                    },
                    icon = {},
                    label = { Text("التلاميذ") }
                )

                NavigationBarItem(
                    selected = currentRoute == AppRoutes.SCHEDULE,
                    onClick = {
                        navController.navigate(AppRoutes.SCHEDULE) {
                            launchSingleTop = true
                        }
                    },
                    icon = {},
                    label = { Text("الجدول") }
                )

                NavigationBarItem(
                    selected = currentRoute == AppRoutes.ATTENDANCE,
                    onClick = {
                        navController.navigate(AppRoutes.ATTENDANCE) {
                            launchSingleTop = true
                        }
                    },
                    icon = {},
                    label = { Text("الحضور") }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = AppRoutes.CLASSES,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(AppRoutes.CLASSES) {
                ClassesScreen(
                    academicYearViewModel = academicYearViewModel,
                    classViewModel = classViewModel
                )
            }

            composable(AppRoutes.STUDENTS) {
                StudentsScreen(
                    academicYearViewModel = academicYearViewModel,
                    classViewModel = classViewModel,
                    studentViewModel = studentViewModel
                )
            }

            composable(AppRoutes.SCHEDULE) {
                ScheduleScreen(
                    academicYearViewModel = academicYearViewModel,
                    classViewModel = classViewModel,
                    scheduleViewModel = scheduleViewModel
                )
            }

            composable(AppRoutes.ATTENDANCE) {
                AttendanceScreen(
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
