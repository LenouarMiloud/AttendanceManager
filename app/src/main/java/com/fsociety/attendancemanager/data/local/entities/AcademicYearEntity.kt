package com.fsociety.attendancemanager.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "academic_years")
data class AcademicYearEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,

    val startDate: Long,

    val endDate: Long,

    val isCurrent: Boolean = false
)