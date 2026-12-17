package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundscapeAudioEngine
import com.example.data.AlarmEntity
import com.example.data.BidarDatabase
import com.example.data.BidarPreferences
import com.example.data.BidarRepository
import com.example.data.HabitEntity
import com.example.data.SleepLogEntity
import com.example.data.UserPreferencesRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

class BidarViewModel(application: Application) : AndroidViewModel(application) {
    private val db = BidarDatabase.getInstance(application)
    private val repository = BidarRepository(db.bidarDao())
    private val prefsRepo = UserPreferencesRepository(application)
    val audioEngine = SoundscapeAudioEngine(application)

    private val _preferencesLoaded = MutableStateFlow(false)
    val preferencesLoaded: StateFlow<Boolean> = _preferencesLoaded.asStateFlow()

    val preferences: StateFlow<BidarPreferences> = prefsRepo.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BidarPreferences(),
        )

    val alarms: StateFlow<List<AlarmEntity>> = repository.alarms.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val habits: StateFlow<List<HabitEntity>> = repository.habits.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val sleepLogs: StateFlow<List<SleepLogEntity>> = repository.sleepLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    private val _currentClock = MutableStateFlow(Calendar.getInstance())
    val currentClock: StateFlow<Calendar> = _currentClock.asStateFlow()

    private val _isAmbientPlaying = MutableStateFlow(false)
    val isAmbientPlaying: StateFlow<Boolean> = _isAmbientPlaying.asStateFlow()

    // Draft selections passed between AlarmEditor and MissionSoundSelector
    private val _editorSelectedMissions = MutableStateFlow(setOf("math", "barcode"))
    val editorSelectedMissions: StateFlow<Set<String>> = _editorSelectedMissions.asStateFlow()

    private val _editorSelectedSound = MutableStateFlow("باران ملایم (طبیعت)")
    val editorSelectedSound: StateFlow<String> = _editorSelectedSound.asStateFlow()

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect {
                _preferencesLoaded.value = true
            }
        }
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
        viewModelScope.launch {
            while (isActive) {
                _currentClock.value = Calendar.getInstance()
                delay(1000L)
            }
        }
    }

    fun completeOnboarding(bedHour: Int, bedMinute: Int, wakeHour: Int, wakeMinute: Int) {
        viewModelScope.launch {
            prefsRepo.completeOnboarding(bedHour, bedMinute, wakeHour, wakeMinute)
        }
    }

    fun skipOnboarding() {
        viewModelScope.launch {
            prefsRepo.skipOnboarding()
        }
    }

    fun toggle24Hour(is24Hour: Boolean) {
        viewModelScope.launch {
            prefsRepo.toggle24Hour(is24Hour)
        }
    }

    fun updateDashboardCustomization(
        showSeconds: Boolean,
        is24Hour: Boolean,
        showHabits: Boolean,
        showAlarms: Boolean,
    ) {
        viewModelScope.launch {
            prefsRepo.updateDashboardCustomization(showSeconds, is24Hour, showHabits, showAlarms)
        }
    }

    fun toggleAlarmEnabled(alarm: AlarmEntity) {
        viewModelScope.launch {
            repository.updateAlarm(alarm.copy(isEnabled = !alarm.isEnabled))
        }
    }

    suspend fun loadAlarmForEdit(alarmId: Int): AlarmEntity? {
        val existing = if (alarmId > 0) repository.getAlarmById(alarmId) else null
        if (existing != null) {
            _editorSelectedMissions.value = existing.missionsCsv.split(",")
                .map { it.trim() }.filter { it.isNotEmpty() }.toSet()
            _editorSelectedSound.value = existing.soundName
        } else {
            _editorSelectedMissions.value = setOf("math", "barcode")
            _editorSelectedSound.value = "باران ملایم (طبیعت)"
        }
        return existing
    }

    fun setEditorMissions(missions: Set<String>) {
        _editorSelectedMissions.value = missions.ifEmpty { setOf("math") }
    }

    fun setEditorSound(sound: String) {
        _editorSelectedSound.value = sound
    }

    fun saveAlarm(
        alarmId: Int,
        hour: Int,
        minute: Int,
        title: String,
        repeatDays: Set<Int>,
        antiSnooze: Boolean,
        noSnooze: Boolean,
    ) {
        viewModelScope.launch {
            val missions = _editorSelectedMissions.value
            val sound = _editorSelectedSound.value
            val sortedDays = repeatDays.sorted()
            val repeatLabel = buildRepeatLabel(sortedDays)
            val missionSummary = buildMissionSummary(missions)
            val soundShort = when {
                sound.contains("باران") -> "صدای باران"
                sound.contains("پرندگان") -> "صدای پرندگان"
                else -> "صدای شخصی"
            }
            val snoozeNote = if (noSnooze) "بدون اسنوز" else "۲ بار اسنوز (۵ دقیقه)"
            val category = when {
                missions.contains("exercise") -> "sport"
                missions.contains("smart_sleep") -> "smart"
                else -> "work"
            }
            val iconKey = when (category) {
                "sport" -> "fitness_center"
                "smart" -> "weekend"
                else -> "sunny"
            }
            val entity = AlarmEntity(
                id = if (alarmId > 0) alarmId else 0,
                hour = hour,
                minute = minute,
                title = title.ifBlank { "زنگ بیداری" },
                category = category,
                repeatDaysCsv = sortedDays.joinToString(","),
                repeatLabel = repeatLabel,
                missionsCsv = missions.joinToString(","),
                missionSummary = missionSummary,
                soundName = sound,
                soundSummary = "$soundShort • افزایش تدریجی • $snoozeNote",
                antiSnoozeEnabled = antiSnooze,
                noSnoozeEnabled = noSnooze,
                gradualVolume = true,
                isEnabled = true,
                iconKey = iconKey,
            )
            repository.saveAlarm(entity)
        }
    }

    fun deleteAlarm(alarmId: Int) {
        viewModelScope.launch {
            repository.deleteAlarmById(alarmId)
        }
    }

    fun toggleHabit(habit: HabitEntity) {
        viewModelScope.launch {
            val nextDone = !habit.isCompleted
            val nextStreak = if (nextDone) habit.streakDays + 1 else (habit.streakDays - 1).coerceAtLeast(0)
            repository.updateHabit(
                habit.copy(
                    isCompleted = nextDone,
                    streakDays = nextStreak,
                    tag = if (nextDone) "زنجیره ${com.example.util.PersianUtils.toPersianDigits(nextStreak)} روز" else habit.tag,
                )
            )
            prefsRepo.addHabitPoints(if (nextDone) habit.points else -habit.points)
        }
    }

    fun addHabit(title: String, tag: String, isMorning: Boolean) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.insertHabit(
                HabitEntity(
                    title = title.trim(),
                    isCompleted = false,
                    streakDays = 0,
                    tag = tag.ifBlank { if (isMorning) "صبحگاهی" else "پیش از خواب" },
                    points = 20,
                    isMorningRoutine = isMorning,
                )
            )
        }
    }

    fun logSleep(bedHour: Int, bedMinute: Int, wakeHour: Int, wakeMinute: Int) {
        viewModelScope.launch {
            var duration = (wakeHour * 60 + wakeMinute) - (bedHour * 60 + bedMinute)
            if (duration <= 0) duration += 24 * 60
            val quality = when {
                duration >= 460 -> "عالی"
                duration >= 410 -> "مطلوب"
                else -> "متوسط"
            }
            val currentLogs = sleepLogs.value
            val nextOrder = (currentLogs.maxOfOrNull { it.sortOrder } ?: 6) + 1
            val dayLabels = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
            val dayShort = dayLabels[nextOrder % dayLabels.size]
            repository.insertSleepLog(
                SleepLogEntity(
                    dayShort = dayShort,
                    durationMinutes = duration,
                    bedtimeHour = bedHour,
                    bedtimeMinute = bedMinute,
                    wakeHour = wakeHour,
                    wakeMinute = wakeMinute,
                    qualityLabel = quality,
                    sortOrder = nextOrder,
                )
            )
        }
    }

    fun updateSoundVolumes(rain: Float, forest: Float, fireplace: Float) {
        viewModelScope.launch {
            prefsRepo.updateSoundVolumes(rain, forest, fireplace)
        }
        if (_isAmbientPlaying.value) {
            audioEngine.updateAmbientMix(rain, forest, fireplace, viewModelScope)
        }
    }

    fun toggleAmbientPlayback() {
        val next = !_isAmbientPlaying.value
        _isAmbientPlaying.value = next
        if (next) {
            val p = preferences.value
            audioEngine.updateAmbientMix(p.rainVolume, p.forestVolume, p.fireplaceVolume, viewModelScope)
        } else {
            audioEngine.stopAmbient()
        }
    }

    fun setNightSoundMonitoring(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setNightSoundMonitoring(enabled)
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDarkTheme(enabled)
        }
    }

    fun setFingerprintLock(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setFingerprintLock(enabled)
        }
    }

    fun updateNotificationSettings(
        sleepAndNextAlarm: Boolean,
        wakeAndMission: Boolean,
        habitReminders: Boolean,
        permissionWarnings: Boolean,
    ) {
        viewModelScope.launch {
            prefsRepo.updateNotificationSetting(
                sleepAndNextAlarm,
                wakeAndMission,
                habitReminders,
                permissionWarnings,
            )
        }
    }

    fun completeMission(missionType: String, points: Int = 25) {
        viewModelScope.launch {
            repository.logMissionCompletion(missionType, points)
            prefsRepo.recordMissionCompletion(points)
        }
    }

    suspend fun exportLocalBackupJson(): String = repository.exportLocalBackupJson()

    override fun onCleared() {
        super.onCleared()
        audioEngine.releaseAll()
    }

    private fun buildRepeatLabel(days: List<Int>): String {
        if (days.isEmpty()) return "یک‌بار"
        if (days.size == 7) return "هر روز"
        if (days == listOf(0, 1, 2, 3, 4)) return "ش تا چ"
        if (days == listOf(5, 6)) return "پنج‌شنبه و جمعه"
        if (days == listOf(0, 2, 4)) return "روزهای زوج"
        val names = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
        return days.mapNotNull { names.getOrNull(it) }.joinToString("، ")
    }

    private fun buildMissionSummary(missions: Set<String>): String {
        val labels = mapOf(
            "math" to "ریاضی",
            "barcode" to "بارکد",
            "image" to "تصویر",
            "shake" to "تکان گوشی",
            "exercise" to "ورزش",
            "memory" to "حافظه",
            "typing" to "تایپ متن",
            "puzzle" to "پازل",
            "walk" to "قدم زدن",
            "combined" to "ترکیبی",
            "smart_sleep" to "هوشمند خواب",
        )
        val selectedNames = missions.mapNotNull { labels[it] }
        return if (selectedNames.isEmpty()) "بدون مأموریت" else "مأموریت: ${selectedNames.joinToString(" + ")}"
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BidarViewModel(application) as T
        }
    }
}
