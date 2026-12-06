package com.fsociety.attendancemanager.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "classes",
    foreignKeys = [
        ForeignKey(
            entity = AcademicYearEntity::class,
            parentColumns = ["id"],
            childColumns = ["academicYearId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["academicYearId", "name"], unique = true)
    ]
)
data class ClassEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val academicYearId: Int,

    val name: String,

    val level: String,

    val isActive: Boolean = true
)