package com.fsociety.attendancemanager.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "class_schedules",
    foreignKeys = [
        ForeignKey(
            entity = ClassEntity::class,
            parentColumns = ["id"],
            childColumns = ["classId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["classId", "sessionNumber"], unique = true),
        Index(value = ["classId", "dayOfWeek"], unique = true)
    ]
)
data class ClassScheduleEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val classId: Int,

    val sessionNumber: Int,

    val dayOfWeek: Int,

    val startTime: String? = null,

    val endTime: String? = null
)