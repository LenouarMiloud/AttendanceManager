package com.fsociety.attendancemanager.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.fsociety.attendancemanager.data.local.entities.AttendanceSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceSessionDao {

    @Insert
    suspend fun insert(session: AttendanceSessionEntity): Long

    @Query("""
        SELECT * FROM attendance_sessions
        WHERE classId = :classId
        ORDER BY date DESC
    """)
    fun getByClass(classId: Int): Flow<List<AttendanceSessionEntity>>

    @Query("""
        SELECT * FROM attendance_sessions
        WHERE classId = :classId
        AND date = :date
        AND sessionType = :sessionType
        AND (
            sessionNumber = :sessionNumber
            OR (sessionNumber IS NULL AND :sessionNumber IS NULL)
        )
        LIMIT 1
    """)
    suspend fun findSession(
        classId: Int,
        date: Long,
        sessionType: String,
        sessionNumber: Int?
    ): AttendanceSessionEntity?

    @Query("""
        SELECT * FROM attendance_sessions
        WHERE id = :sessionId
        LIMIT 1
    """)
    suspend fun getById(sessionId: Int): AttendanceSessionEntity?

    @Query("""
        DELETE FROM attendance_sessions
        WHERE id = :sessionId
    """)
    suspend fun delete(sessionId: Int)
}