package com.fsociety.attendancemanager.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.fsociety.attendancemanager.data.local.entities.ClassEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassDao {

    @Insert
    suspend fun insert(classEntity: ClassEntity): Long

    @Update
    suspend fun update(classEntity: ClassEntity)

    @Query("""
        SELECT * FROM classes
        WHERE academicYearId = :yearId
        AND isActive = 1
        ORDER BY name ASC
    """)
    fun getByAcademicYear(yearId: Int): Flow<List<ClassEntity>>

    @Query("""
        SELECT * FROM classes
        WHERE id = :classId
        LIMIT 1
    """)
    suspend fun getById(classId: Int): ClassEntity?

    @Query("""
        SELECT * FROM classes
        WHERE isActive = 1
        ORDER BY name ASC
    """)
    fun getActiveClasses(): Flow<List<ClassEntity>>

    @Query("""
        UPDATE classes
        SET isActive = 0
        WHERE id = :classId
    """)
    suspend fun deactivate(classId: Int)
}