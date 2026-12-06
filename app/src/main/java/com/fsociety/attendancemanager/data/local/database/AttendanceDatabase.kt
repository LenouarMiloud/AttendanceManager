package com.fsociety.attendancemanager.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.fsociety.attendancemanager.data.local.dao.AcademicYearDao
import com.fsociety.attendancemanager.data.local.dao.AttendanceRecordDao
import com.fsociety.attendancemanager.data.local.dao.AttendanceSessionDao
import com.fsociety.attendancemanager.data.local.dao.ClassDao
import com.fsociety.attendancemanager.data.local.dao.ClassScheduleDao
import com.fsociety.attendancemanager.data.local.dao.StudentDao
import com.fsociety.attendancemanager.data.local.entities.AcademicYearEntity
import com.fsociety.attendancemanager.data.local.entities.AttendanceRecordEntity
import com.fsociety.attendancemanager.data.local.entities.AttendanceSessionEntity
import com.fsociety.attendancemanager.data.local.entities.ClassEntity
import com.fsociety.attendancemanager.data.local.entities.ClassScheduleEntity
import com.fsociety.attendancemanager.data.local.entities.StudentEntity

@Database(
    entities = [
        AcademicYearEntity::class,
        ClassEntity::class,
        StudentEntity::class,
        ClassScheduleEntity::class,
        AttendanceSessionEntity::class,
        AttendanceRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AttendanceDatabase : RoomDatabase() {

    abstract fun academicYearDao(): AcademicYearDao

    abstract fun classDao(): ClassDao

    abstract fun studentDao(): StudentDao

    abstract fun classScheduleDao(): ClassScheduleDao

    abstract fun attendanceSessionDao(): AttendanceSessionDao

    abstract fun attendanceRecordDao(): AttendanceRecordDao
}