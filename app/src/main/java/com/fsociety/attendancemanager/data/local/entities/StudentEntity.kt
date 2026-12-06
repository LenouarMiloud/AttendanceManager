package com.fsociety.attendancemanager.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "students",
    foreignKeys = [
        ForeignKey(
            entity = ClassEntity::class,
            parentColumns = ["id"],
            childColumns = ["classId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["classId"]),
        Index(value = ["classId", "studentNumber"], unique = true)
    ]
)
data class StudentEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val classId: Int,

    val firstName: String,

    val lastName: String,

    val studentNumber: String? = null,

    val isActive: Boolean = true
)