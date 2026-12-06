package com.fsociety.attendancemanager.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.fsociety.attendancemanager.data.local.entities.StudentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {

    @Insert
    suspend fun insert(student: StudentEntity): Long

    @Update
    suspend fun update(student: StudentEntity)

    @Query("""
        SELECT * FROM students
        WHERE classId = :classId
        ORDER BY lastName ASC, firstName ASC
    """)
    fun getByClass(classId: Int): Flow<List<StudentEntity>>

    @Query("""
        SELECT * FROM students
        WHERE classId = :classId AND isActive = 1
        ORDER BY lastName ASC, firstName ASC
    """)
    fun getActiveStudents(classId: Int): Flow<List<StudentEntity>>

    @Query("""
        SELECT * FROM students
        WHERE id = :studentId
        LIMIT 1
    """)
    suspend fun getById(studentId: Int): StudentEntity?

    @Query("""
        UPDATE students
        SET isActive = 0
        WHERE id = :studentId
    """)
    suspend fun deactivate(studentId: Int)

    @Query("""
        SELECT COUNT(*) FROM students
        WHERE classId = :classId AND isActive = 1
    """)
    fun getActiveStudentsCount(classId: Int): Flow<Int>
}