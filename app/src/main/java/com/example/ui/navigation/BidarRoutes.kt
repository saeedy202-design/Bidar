package com.example.ui.navigation

object BidarRoutes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val ALARMS = "alarms"
    const val SLEEP = "sleep"
    const val HABITS = "habits"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val ALARM_EDITOR = "alarm_editor/{alarmId}"
    const val MISSION_SOUND_SELECTOR = "mission_sound_selector"
    const val ALARM_RINGING_MISSION = "alarm_ringing_mission"
    const val BARCODE_IMAGE_MISSION = "barcode_image_mission"
    const val EXERCISE_MEMORY_MISSION = "exercise_memory_mission"
    const val NOTIFICATIONS_WIDGETS = "notifications_widgets"

    fun alarmEditor(alarmId: Int = -1): String = "alarm_editor/$alarmId"
}
