package com.fsociety.attendancemanager.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.fsociety.attendancemanager.data.local.entities.ClassScheduleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassScheduleDao {

    @Insert
    suspend fun insert(schedule: ClassScheduleEntity): Long

    @Update
    suspend fun update(schedule: ClassScheduleEntity)

    @Query("""
        SELECT * FROM class_schedules
        WHERE classId = :classId
        ORDER BY sessionNumber ASC
    """)
    fun getByClass(classId: Int): Flow<List<ClassScheduleEntity>>

    @Query("""
        SELECT * FROM class_schedules
        WHERE classId = :classId AND sessionNumber = :sessionNumber
        LIMIT 1
    """)
    suspend fun getSession(
        classId: Int,
        sessionNumber: Int
    ): ClassScheduleEntity?

    @Query("""
        DELETE FROM class_schedules
        WHERE id = :scheduleId
    """)
    suspend fun delete(scheduleId: Int)
}