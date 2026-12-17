package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

class BidarRepository(private val dao: BidarDao) {
    val alarms: Flow<List<AlarmEntity>> = dao.getAllAlarms()
    val habits: Flow<List<HabitEntity>> = dao.getAllHabits()
    val sleepLogs: Flow<List<SleepLogEntity>> = dao.getAllSleepLogs()
    val missionCompletions: Flow<List<MissionCompletionEntity>> = dao.getAllMissionCompletions()

    suspend fun seedInitialDataIfEmpty() {
        if (dao.countAlarms() == 0) {
            dao.insertAlarms(
                listOf(
                    AlarmEntity(
                        hour = 6,
                        minute = 30,
                        title = "بیداری روز کاری",
                        category = "work",
                        repeatDaysCsv = "0,1,2,3,4",
                        repeatLabel = "ش تا چ",
                        missionsCsv = "math,barcode",
                        missionSummary = "مأموریت: ریاضی + بارکد",
                        soundName = "باران ملایم (طبیعت)",
                        soundSummary = "صدای باران • افزایش تدریجی • بدون اسنوز",
                        antiSnoozeEnabled = true,
                        noSnoozeEnabled = true,
                        gradualVolume = true,
                        isEnabled = true,
                        iconKey = "sunny",
                    ),
                    AlarmEntity(
                        hour = 8,
                        minute = 0,
                        title = "آخر هفته آرام",
                        category = "smart",
                        repeatDaysCsv = "5,6",
                        repeatLabel = "پنج‌شنبه و جمعه",
                        missionsCsv = "typing",
                        missionSummary = "مأموریت: تایپ متن",
                        soundName = "آوای پرندگان سحرگاهی",
                        soundSummary = "صدای پرندگان • ۲ بار اسنوز (۵ دقیقه)",
                        antiSnoozeEnabled = false,
                        noSnoozeEnabled = false,
                        gradualVolume = true,
                        isEnabled = false,
                        iconKey = "weekend",
                    ),
                    AlarmEntity(
                        hour = 17,
                        minute = 30,
                        title = "یادآور باشگاه و تمرین",
                        category = "sport",
                        repeatDaysCsv = "0,2,4",
                        repeatLabel = "روزهای زوج",
                        missionsCsv = "exercise",
                        missionSummary = "مأموریت: ۱۵ اسکات",
                        soundName = "باران ملایم (طبیعت)",
                        soundSummary = "ویبره قدرتمند • زنگ ورزشی",
                        antiSnoozeEnabled = false,
                        noSnoozeEnabled = true,
                        gradualVolume = false,
                        isEnabled = true,
                        iconKey = "fitness_center",
                    ),
                    AlarmEntity(
                        hour = 21,
                        minute = 45,
                        title = "آماده‌سازی خواب و مطالعه",
                        category = "smart",
                        repeatDaysCsv = "0,1,2,3,4,5,6",
                        repeatLabel = "هر شب",
                        missionsCsv = "smart_sleep",
                        missionSummary = "هوشمند بر اساس برنامه خواب",
                        soundName = "آوای پرندگان سحرگاهی",
                        soundSummary = "موسیقی آرام • شروع ملایم",
                        antiSnoozeEnabled = false,
                        noSnoozeEnabled = false,
                        gradualVolume = true,
                        isEnabled = true,
                        iconKey = "menu_book",
                    ),
                )
            )
        }

        if (dao.countHabits() == 0) {
            dao.insertHabits(
                listOf(
                    HabitEntity(
                        title = "نوشیدن یک لیوان آب",
                        isCompleted = true,
                        streakDays = 12,
                        tag = "زنجیره ۱۲ روز",
                        points = 20,
                        isMorningRoutine = true,
                    ),
                    HabitEntity(
                        title = "مرتب کردن تخت",
                        isCompleted = true,
                        streakDays = 7,
                        tag = "زنجیره ۷ روز",
                        points = 20,
                        isMorningRoutine = true,
                    ),
                    HabitEntity(
                        title = "۱۵ دقیقه ورزش کششی",
                        isCompleted = false,
                        streakDays = 4,
                        tag = "صبحگاهی",
                        points = 25,
                        isMorningRoutine = true,
                    ),
                    HabitEntity(
                        title = "مطالعه ۱۰ صفحه‌ای",
                        isCompleted = false,
                        streakDays = 3,
                        tag = "پیش از خواب",
                        points = 15,
                        isMorningRoutine = false,
                    ),
                )
            )
        }

        if (dao.countSleepLogs() == 0) {
            dao.insertSleepLogs(
                listOf(
                    SleepLogEntity(dayShort = "ش", durationMinutes = 400, bedtimeHour = 23, bedtimeMinute = 50, wakeHour = 6, wakeMinute = 30, qualityLabel = "متوسط", sortOrder = 0),
                    SleepLogEntity(dayShort = "ی", durationMinutes = 450, bedtimeHour = 23, bedtimeMinute = 0, wakeHour = 6, wakeMinute = 30, qualityLabel = "مطلوب", sortOrder = 1),
                    SleepLogEntity(dayShort = "د", durationMinutes = 370, bedtimeHour = 0, bedtimeMinute = 20, wakeHour = 6, wakeMinute = 30, qualityLabel = "متوسط", sortOrder = 2),
                    SleepLogEntity(dayShort = "س", durationMinutes = 490, bedtimeHour = 22, bedtimeMinute = 20, wakeHour = 6, wakeMinute = 30, qualityLabel = "عالی", sortOrder = 3),
                    SleepLogEntity(dayShort = "چ", durationMinutes = 445, bedtimeHour = 23, bedtimeMinute = 5, wakeHour = 6, wakeMinute = 30, qualityLabel = "مطلوب", sortOrder = 4),
                    SleepLogEntity(dayShort = "پ", durationMinutes = 495, bedtimeHour = 22, bedtimeMinute = 45, wakeHour = 7, wakeMinute = 0, qualityLabel = "عالی", sortOrder = 5),
                    SleepLogEntity(dayShort = "ج", durationMinutes = 440, bedtimeHour = 23, bedtimeMinute = 10, wakeHour = 6, wakeMinute = 30, qualityLabel = "مطلوب", sortOrder = 6),
                )
            )
        }
    }

    suspend fun getAlarmById(id: Int): AlarmEntity? = dao.getAlarmById(id)

    suspend fun saveAlarm(alarm: AlarmEntity): Long = dao.insertAlarm(alarm)

    suspend fun updateAlarm(alarm: AlarmEntity) = dao.updateAlarm(alarm)

    suspend fun deleteAlarmById(id: Int) = dao.deleteAlarmById(id)

    suspend fun insertHabit(habit: HabitEntity) = dao.insertHabit(habit)

    suspend fun updateHabit(habit: HabitEntity) = dao.updateHabit(habit)

    suspend fun deleteHabitById(id: Int) = dao.deleteHabitById(id)

    suspend fun insertSleepLog(log: SleepLogEntity) = dao.insertSleepLog(log)

    suspend fun logMissionCompletion(missionType: String, points: Int) {
        dao.insertMissionCompletion(
            MissionCompletionEntity(missionType = missionType, pointsEarned = points)
        )
    }

    suspend fun exportLocalBackupJson(): String {
        val alarmsList = dao.getAllAlarms().first()
        val habitsList = dao.getAllHabits().first()
        val root = JSONObject()
        root.put("app", "Bidar")
        root.put("exportedAt", System.currentTimeMillis())

        val alarmsJson = JSONArray()
        alarmsList.forEach { a ->
            alarmsJson.put(
                JSONObject().apply {
                    put("hour", a.hour)
                    put("minute", a.minute)
                    put("title", a.title)
                    put("category", a.category)
                    put("repeatDaysCsv", a.repeatDaysCsv)
                    put("repeatLabel", a.repeatLabel)
                    put("missionsCsv", a.missionsCsv)
                    put("missionSummary", a.missionSummary)
                    put("soundName", a.soundName)
                    put("soundSummary", a.soundSummary)
                    put("antiSnoozeEnabled", a.antiSnoozeEnabled)
                    put("noSnoozeEnabled", a.noSnoozeEnabled)
                    put("gradualVolume", a.gradualVolume)
                    put("isEnabled", a.isEnabled)
                    put("iconKey", a.iconKey)
                }
            )
        }
        root.put("alarms", alarmsJson)

        val habitsJson = JSONArray()
        habitsList.forEach { h ->
            habitsJson.put(
                JSONObject().apply {
                    put("title", h.title)
                    put("isCompleted", h.isCompleted)
                    put("streakDays", h.streakDays)
                    put("tag", h.tag)
                    put("points", h.points)
                    put("isMorningRoutine", h.isMorningRoutine)
                }
            )
        }
        root.put("habits", habitsJson)
        return root.toString(2)
    }
}
