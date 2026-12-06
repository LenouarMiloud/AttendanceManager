package com.fsociety.attendancemanager.data.local.database

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: AttendanceDatabase? = null

    fun getDatabase(context: Context): AttendanceDatabase {

        return INSTANCE ?: synchronized(this) {

            val instance = Room.databaseBuilder(
                context.applicationContext,
                AttendanceDatabase::class.java,
                "attendance_manager_database"
            )
                .build()

            INSTANCE = instance

            instance
        }
    }
}