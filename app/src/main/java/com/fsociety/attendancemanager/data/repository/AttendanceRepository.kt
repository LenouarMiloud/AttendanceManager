package com.fsociety.attendancemanager.data.repository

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
import kotlinx.coroutines.flow.Flow

class AttendanceRepository(
    private val academicYearDao: AcademicYearDao,
    private val classDao: ClassDao,
    private val studentDao: StudentDao,
    private val classScheduleDao: ClassScheduleDao,
    private val attendanceSessionDao: AttendanceSessionDao,
    private val attendanceRecordDao: AttendanceRecordDao
) {

    // Academic Years

    fun getAllAcademicYears(): Flow<List<AcademicYearEntity>> =
        academicYearDao.getAll()

    fun getCurrentAcademicYear(): Flow<AcademicYearEntity?> =
        academicYearDao.getCurrent()

    suspend fun insertAcademicYear(year: AcademicYearEntity): Long =
        academicYearDao.insert(year)

    // Classes

    fun getClassesByYear(yearId: Int): Flow<List<ClassEntity>> =
        classDao.getByAcademicYear(yearId)

    suspend fun insertClass(classEntity: ClassEntity): Long =
        classDao.insert(classEntity)

    // Students

    fun getStudentsByClass(classId: Int): Flow<List<StudentEntity>> =
        studentDao.getActiveStudents(classId)

    suspend fun insertStudent(student: StudentEntity): Long =
        studentDao.insert(student)

    suspend fun updateStudent(student: StudentEntity) {
        studentDao.update(student)
    }

    suspend fun deactivateStudent(studentId: Int) {
        studentDao.deactivate(studentId)
    }

    suspend fun deactivateClass(classId: Int) {
        classDao.deactivate(classId)
    }

    suspend fun updateClass(classEntity: ClassEntity) {
        classDao.update(classEntity)
    }

    // Class Schedule

    fun getClassSchedule(classId: Int): Flow<List<ClassScheduleEntity>> =
        classScheduleDao.getByClass(classId)

    suspend fun insertSchedule(schedule: ClassScheduleEntity): Long =
        classScheduleDao.insert(schedule)

    suspend fun updateSchedule(schedule: ClassScheduleEntity) {
        classScheduleDao.update(schedule)
    }

    // Attendance Sessions

    fun getAttendanceSessions(classId: Int): Flow<List<AttendanceSessionEntity>> =
        attendanceSessionDao.getByClass(classId)

    suspend fun findAttendanceSession(
        classId: Int,
        date: Long,
        sessionType: String,
        sessionNumber: Int?
    ): AttendanceSessionEntity? =
        attendanceSessionDao.findSession(
            classId = classId,
            date = date,
            sessionType = sessionType,
            sessionNumber = sessionNumber
        )

    suspend fun insertAttendanceSession(
        session: AttendanceSessionEntity
    ): Long = attendanceSessionDao.insert(session)

    // Attendance Records

    fun getAttendanceRecords(
        sessionId: Int
    ): Flow<List<AttendanceRecordEntity>> =
        attendanceRecordDao.getBySession(sessionId)

    suspend fun saveAttendanceRecord(
        record: AttendanceRecordEntity
    ): Long = attendanceRecordDao.insert(record)

    suspend fun saveAttendanceRecords(records: List<AttendanceRecordEntity>) {
        if (records.isEmpty()) return
        attendanceRecordDao.upsertAll(records)
    }
}