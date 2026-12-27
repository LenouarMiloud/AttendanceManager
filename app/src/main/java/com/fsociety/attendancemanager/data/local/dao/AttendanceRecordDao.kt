package com.fsociety.attendancemanager.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.fsociety.attendancemanager.data.local.entities.AttendanceRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: AttendanceRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<AttendanceRecordEntity>)

    @Update
    suspend fun update(record: AttendanceRecordEntity)

    @Query("""
        SELECT * FROM attendance_records
        WHERE sessionId = :sessionId
        ORDER BY studentId ASC
    """)
    fun getBySession(sessionId: Int): Flow<List<AttendanceRecordEntity>>

    @Query("""
        SELECT * FROM attendance_records
        WHERE studentId = :studentId
        ORDER BY id DESC
    """)
    fun getByStudent(studentId: Int): Flow<List<AttendanceRecordEntity>>

    @Query("""
        SELECT COUNT(*) FROM attendance_records
        WHERE sessionId = :sessionId AND status = 'ABSENT'
    """)
    suspend fun getAbsentCount(sessionId: Int): Int

    @Query("""
        SELECT COUNT(*) FROM attendance_records
        WHERE sessionId = :sessionId AND status = 'LATE'
    """)
    suspend fun getLateCount(sessionId: Int): Int

    @Query("""
        DELETE FROM attendance_records
        WHERE sessionId = :sessionId
    """)
    suspend fun deleteBySession(sessionId: Int)

    @Upsert
    suspend fun upsertAll(records: List<AttendanceRecordEntity>)
}