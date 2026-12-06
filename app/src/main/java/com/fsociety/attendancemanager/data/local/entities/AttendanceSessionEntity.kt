package com.fsociety.attendancemanager.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "attendance_sessions",
    foreignKeys = [
        ForeignKey(
            entity = ClassEntity::class,
            parentColumns = ["id"],
            childColumns = ["classId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["classId", "date"])
    ]
)
data class AttendanceSessionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val classId: Int,

    val date: Long,

    val sessionType: String,

    val sessionNumber: Int? = null,

    val note: String? = null
)