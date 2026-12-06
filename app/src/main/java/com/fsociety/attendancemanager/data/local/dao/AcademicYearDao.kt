package com.fsociety.attendancemanager.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.fsociety.attendancemanager.data.local.entities.AcademicYearEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AcademicYearDao {

    @Insert
    suspend fun insert(year: AcademicYearEntity): Long

    @Update
    suspend fun update(year: AcademicYearEntity)

    @Query("SELECT * FROM academic_years ORDER BY startDate DESC")
    fun getAll(): Flow<List<AcademicYearEntity>>

    @Query("SELECT * FROM academic_years WHERE isCurrent = 1 LIMIT 1")
    fun getCurrent(): Flow<AcademicYearEntity?>

    @Query("SELECT * FROM academic_years WHERE id = :yearId LIMIT 1")
    suspend fun getById(yearId: Int): AcademicYearEntity?
}