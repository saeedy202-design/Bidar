package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val title: String,
    val category: String, // "work", "sport", "smart"
    val repeatDaysCsv: String, // e.g., "0,1,2,3,4"
    val repeatLabel: String,
    val missionsCsv: String, // e.g., "math,barcode"
    val missionSummary: String,
    val soundName: String,
    val soundSummary: String,
    val antiSnoozeEnabled: Boolean = true,
    val noSnoozeEnabled: Boolean = false,
    val gradualVolume: Boolean = true,
    val isEnabled: Boolean = true,
    val iconKey: String = "alarm",
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val isCompleted: Boolean = false,
    val streakDays: Int = 0,
    val tag: String = "صبحگاهی",
    val points: Int = 20,
    val isMorningRoutine: Boolean = true,
)

@Entity(tableName = "sleep_logs")
data class SleepLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayShort: String,
    val durationMinutes: Int,
    val bedtimeHour: Int,
    val bedtimeMinute: Int,
    val wakeHour: Int,
    val wakeMinute: Int,
    val qualityLabel: String,
    val sortOrder: Int,
)

@Entity(tableName = "mission_completions")
data class MissionCompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val missionType: String,
    val completedAtMillis: Long = System.currentTimeMillis(),
    val pointsEarned: Int = 20,
)
