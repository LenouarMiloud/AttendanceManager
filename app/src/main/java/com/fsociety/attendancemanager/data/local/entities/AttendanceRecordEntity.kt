package com.fsociety.attendancemanager.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "attendance_records",
    foreignKeys = [
        ForeignKey(
            entity = AttendanceSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["sessionId", "studentId"], unique = true),
        Index(value = ["studentId"])
    ]
)
data class AttendanceRecordEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val sessionId: Int,

    val studentId: Int,

    val status: String,

    val justification: String = "NOT_APPLICABLE",

    val minutesLate: Int = 0,

    val note: String? = null
)