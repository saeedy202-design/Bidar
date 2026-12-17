package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AlarmEntity::class,
        HabitEntity::class,
        SleepLogEntity::class,
        MissionCompletionEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class BidarDatabase : RoomDatabase() {
    abstract fun bidarDao(): BidarDao

    companion object {
        @Volatile
        private var INSTANCE: BidarDatabase? = null

        fun getInstance(context: Context): BidarDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BidarDatabase::class.java,
                    "bidar_offline.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
