package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.bidarDataStore: DataStore<Preferences> by preferencesDataStore(name = "bidar_prefs")

data class BidarPreferences(
    val onboardingCompleted: Boolean = false,
    val darkTheme: Boolean = false,
    val showSeconds: Boolean = true,
    val is24Hour: Boolean = true,
    val showHabitsCard: Boolean = true,
    val showAlarmsCard: Boolean = true,
    val targetBedHour: Int = 23,
    val targetBedMinute: Int = 0,
    val targetWakeHour: Int = 6,
    val targetWakeMinute: Int = 30,
    val sleepGoalMinutes: Int = 480,
    val rainVolume: Float = 0.7f,
    val forestVolume: Float = 0.4f,
    val fireplaceVolume: Float = 0.0f,
    val nightSoundMonitoring: Boolean = false,
    val fingerprintLock: Boolean = true,
    val notifSleepAndNextAlarm: Boolean = true,
    val notifWakeAndMission: Boolean = true,
    val notifHabitReminders: Boolean = true,
    val notifPermissionWarnings: Boolean = true,
    val completedMissionsTotal: Int = 64,
    val totalPoints: Int = 1480,
    val bestStreakDays: Int = 18,
    val currentStreakDays: Int = 12,
    val morningMissionsDoneToday: Int = 2,
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val IS_24_HOUR = booleanPreferencesKey("is_24_hour")
        val SHOW_HABITS_CARD = booleanPreferencesKey("show_habits_card")
        val SHOW_ALARMS_CARD = booleanPreferencesKey("show_alarms_card")
        val TARGET_BED_HOUR = intPreferencesKey("target_bed_hour")
        val TARGET_BED_MINUTE = intPreferencesKey("target_bed_minute")
        val TARGET_WAKE_HOUR = intPreferencesKey("target_wake_hour")
        val TARGET_WAKE_MINUTE = intPreferencesKey("target_wake_minute")
        val SLEEP_GOAL_MINUTES = intPreferencesKey("sleep_goal_minutes")
        val RAIN_VOLUME = floatPreferencesKey("rain_volume")
        val FOREST_VOLUME = floatPreferencesKey("forest_volume")
        val FIREPLACE_VOLUME = floatPreferencesKey("fireplace_volume")
        val NIGHT_SOUND_MONITORING = booleanPreferencesKey("night_sound_monitoring")
        val FINGERPRINT_LOCK = booleanPreferencesKey("fingerprint_lock")
        val NOTIF_SLEEP_ALARM = booleanPreferencesKey("notif_sleep_alarm")
        val NOTIF_WAKE_MISSION = booleanPreferencesKey("notif_wake_mission")
        val NOTIF_HABITS = booleanPreferencesKey("notif_habits")
        val NOTIF_PERMISSIONS = booleanPreferencesKey("notif_permissions")
        val COMPLETED_MISSIONS_TOTAL = intPreferencesKey("completed_missions_total")
        val TOTAL_POINTS = intPreferencesKey("total_points")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val MORNING_MISSIONS_TODAY = intPreferencesKey("morning_missions_today")
    }

    val preferencesFlow: Flow<BidarPreferences> = context.bidarDataStore.data.map { prefs ->
        BidarPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            darkTheme = prefs[Keys.DARK_THEME] ?: false,
            showSeconds = prefs[Keys.SHOW_SECONDS] ?: true,
            is24Hour = prefs[Keys.IS_24_HOUR] ?: true,
            showHabitsCard = prefs[Keys.SHOW_HABITS_CARD] ?: true,
            showAlarmsCard = prefs[Keys.SHOW_ALARMS_CARD] ?: true,
            targetBedHour = prefs[Keys.TARGET_BED_HOUR] ?: 23,
            targetBedMinute = prefs[Keys.TARGET_BED_MINUTE] ?: 0,
            targetWakeHour = prefs[Keys.TARGET_WAKE_HOUR] ?: 6,
            targetWakeMinute = prefs[Keys.TARGET_WAKE_MINUTE] ?: 30,
            sleepGoalMinutes = prefs[Keys.SLEEP_GOAL_MINUTES] ?: 480,
            rainVolume = prefs[Keys.RAIN_VOLUME] ?: 0.7f,
            forestVolume = prefs[Keys.FOREST_VOLUME] ?: 0.4f,
            fireplaceVolume = prefs[Keys.FIREPLACE_VOLUME] ?: 0.0f,
            nightSoundMonitoring = prefs[Keys.NIGHT_SOUND_MONITORING] ?: false,
            fingerprintLock = prefs[Keys.FINGERPRINT_LOCK] ?: true,
            notifSleepAndNextAlarm = prefs[Keys.NOTIF_SLEEP_ALARM] ?: true,
            notifWakeAndMission = prefs[Keys.NOTIF_WAKE_MISSION] ?: true,
            notifHabitReminders = prefs[Keys.NOTIF_HABITS] ?: true,
            notifPermissionWarnings = prefs[Keys.NOTIF_PERMISSIONS] ?: true,
            completedMissionsTotal = prefs[Keys.COMPLETED_MISSIONS_TOTAL] ?: 64,
            totalPoints = prefs[Keys.TOTAL_POINTS] ?: 1480,
            bestStreakDays = prefs[Keys.BEST_STREAK] ?: 18,
            currentStreakDays = prefs[Keys.CURRENT_STREAK] ?: 12,
            morningMissionsDoneToday = prefs[Keys.MORNING_MISSIONS_TODAY] ?: 2,
        )
    }

    suspend fun completeOnboarding(bedHour: Int, bedMinute: Int, wakeHour: Int, wakeMinute: Int) {
        context.bidarDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.TARGET_BED_HOUR] = bedHour
            prefs[Keys.TARGET_BED_MINUTE] = bedMinute
            prefs[Keys.TARGET_WAKE_HOUR] = wakeHour
            prefs[Keys.TARGET_WAKE_MINUTE] = wakeMinute
        }
    }

    suspend fun skipOnboarding() {
        context.bidarDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = true }
    }

    suspend fun updateDashboardCustomization(
        showSeconds: Boolean,
        is24Hour: Boolean,
        showHabitsCard: Boolean,
        showAlarmsCard: Boolean,
    ) {
        context.bidarDataStore.edit { prefs ->
            prefs[Keys.SHOW_SECONDS] = showSeconds
            prefs[Keys.IS_24_HOUR] = is24Hour
            prefs[Keys.SHOW_HABITS_CARD] = showHabitsCard
            prefs[Keys.SHOW_ALARMS_CARD] = showAlarmsCard
        }
    }

    suspend fun toggle24Hour(is24Hour: Boolean) {
        context.bidarDataStore.edit { it[Keys.IS_24_HOUR] = is24Hour }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.bidarDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun updateSoundVolumes(rain: Float, forest: Float, fireplace: Float) {
        context.bidarDataStore.edit { prefs ->
            prefs[Keys.RAIN_VOLUME] = rain
            prefs[Keys.FOREST_VOLUME] = forest
            prefs[Keys.FIREPLACE_VOLUME] = fireplace
        }
    }

    suspend fun setNightSoundMonitoring(enabled: Boolean) {
        context.bidarDataStore.edit { it[Keys.NIGHT_SOUND_MONITORING] = enabled }
    }

    suspend fun setFingerprintLock(enabled: Boolean) {
        context.bidarDataStore.edit { it[Keys.FINGERPRINT_LOCK] = enabled }
    }

    suspend fun updateNotificationSetting(
        sleepAndNextAlarm: Boolean,
        wakeAndMission: Boolean,
        habitReminders: Boolean,
        permissionWarnings: Boolean,
    ) {
        context.bidarDataStore.edit { prefs ->
            prefs[Keys.NOTIF_SLEEP_ALARM] = sleepAndNextAlarm
            prefs[Keys.NOTIF_WAKE_MISSION] = wakeAndMission
            prefs[Keys.NOTIF_HABITS] = habitReminders
            prefs[Keys.NOTIF_PERMISSIONS] = permissionWarnings
        }
    }

    suspend fun recordMissionCompletion(pointsEarned: Int) {
        context.bidarDataStore.edit { prefs ->
            val currentTotal = prefs[Keys.COMPLETED_MISSIONS_TOTAL] ?: 64
            val currentPoints = prefs[Keys.TOTAL_POINTS] ?: 1480
            val todayDone = prefs[Keys.MORNING_MISSIONS_TODAY] ?: 2
            prefs[Keys.COMPLETED_MISSIONS_TOTAL] = currentTotal + 1
            prefs[Keys.TOTAL_POINTS] = currentPoints + pointsEarned
            prefs[Keys.MORNING_MISSIONS_TODAY] = (todayDone + 1).coerceAtMost(3)
        }
    }

    suspend fun addHabitPoints(delta: Int) {
        context.bidarDataStore.edit { prefs ->
            val currentPoints = prefs[Keys.TOTAL_POINTS] ?: 1480
            prefs[Keys.TOTAL_POINTS] = (currentPoints + delta).coerceAtLeast(0)
        }
    }
}
