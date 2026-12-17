package com.example.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.navigation.BidarRoutes
import com.example.ui.screens.AlarmEditorScreen
import com.example.ui.screens.AlarmRingingMissionScreen
import com.example.ui.screens.AlarmsListScreen
import com.example.ui.screens.BarcodeImageMissionScreen
import com.example.ui.screens.ExerciseMemoryMissionScreen
import com.example.ui.screens.HabitsRoutineScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MissionSoundSelectorScreen
import com.example.ui.screens.NotificationsWidgetsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SleepManagerScreen
import com.example.ui.screens.StatsAchievementsScreen
import com.example.ui.theme.BidarTheme

@Composable
fun BidarApp(viewModel: BidarViewModel) {
    val prefsLoaded by viewModel.preferencesLoaded.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val sleepLogs by viewModel.sleepLogs.collectAsStateWithLifecycle()
    val clock by viewModel.currentClock.collectAsStateWithLifecycle()
    val isAmbientPlaying by viewModel.isAmbientPlaying.collectAsStateWithLifecycle()
    val editorMissions by viewModel.editorSelectedMissions.collectAsStateWithLifecycle()
    val editorSound by viewModel.editorSelectedSound.collectAsStateWithLifecycle()

    if (!prefsLoaded) {
        BidarTheme(darkTheme = prefs.darkTheme) {
            androidx.compose.material3.Surface(
                color = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                modifier = androidx.compose.ui.Modifier.fillMaxSize(),
            ) {}
        }
        return
    }

    val navController = rememberNavController()

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(BidarRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BidarTheme(darkTheme = prefs.darkTheme) {
        NavHost(
            navController = navController,
            startDestination = if (prefs.onboardingCompleted) BidarRoutes.HOME else BidarRoutes.ONBOARDING,
        ) {
            composable(BidarRoutes.ONBOARDING) {
                OnboardingScreen(
                    onFinish = { bedH, bedM, wakeH, wakeM ->
                        viewModel.completeOnboarding(bedH, bedM, wakeH, wakeM)
                        navController.navigate(BidarRoutes.HOME) {
                            popUpTo(BidarRoutes.ONBOARDING) { inclusive = true }
                        }
                    },
                    onSkip = {
                        viewModel.skipOnboarding()
                        navController.navigate(BidarRoutes.HOME) {
                            popUpTo(BidarRoutes.ONBOARDING) { inclusive = true }
                        }
                    },
                )
            }

            composable(BidarRoutes.HOME) {
                HomeDashboardScreen(
                    clock = clock,
                    prefs = prefs,
                    alarms = alarms,
                    habits = habits,
                    sleepLogs = sleepLogs,
                    onNavigateTab = navigateToTab,
                    onAddAlarm = { navController.navigate(BidarRoutes.alarmEditor(-1)) },
                    onEditAlarm = { id -> navController.navigate(BidarRoutes.alarmEditor(id)) },
                    onToggleAlarm = viewModel::toggleAlarmEnabled,
                    onToggleHabit = viewModel::toggleHabit,
                    onToggle24Hour = viewModel::toggle24Hour,
                    onSaveCustomization = viewModel::updateDashboardCustomization,
                    onTestMission = { navController.navigate(BidarRoutes.ALARM_RINGING_MISSION) },
                )
            }

            composable(BidarRoutes.ALARMS) {
                AlarmsListScreen(
                    clock = clock,
                    prefs = prefs,
                    alarms = alarms,
                    onNavigateTab = navigateToTab,
                    onAddAlarm = { navController.navigate(BidarRoutes.alarmEditor(-1)) },
                    onEditAlarm = { id -> navController.navigate(BidarRoutes.alarmEditor(id)) },
                    onToggleAlarm = viewModel::toggleAlarmEnabled,
                    onPreviewAlarm = { navController.navigate(BidarRoutes.ALARM_RINGING_MISSION) },
                )
            }

            composable(BidarRoutes.SLEEP) {
                SleepManagerScreen(
                    prefs = prefs,
                    sleepLogs = sleepLogs,
                    isAmbientPlaying = isAmbientPlaying,
                    onNavigateTab = navigateToTab,
                    onLogSleep = viewModel::logSleep,
                    onUpdateSoundVolumes = viewModel::updateSoundVolumes,
                    onToggleAmbientPlayback = viewModel::toggleAmbientPlayback,
                    onToggleNightMonitoring = viewModel::setNightSoundMonitoring,
                )
            }

            composable(BidarRoutes.HABITS) {
                HabitsRoutineScreen(
                    prefs = prefs,
                    habits = habits,
                    onNavigateTab = navigateToTab,
                    onToggleHabit = viewModel::toggleHabit,
                    onAddHabit = viewModel::addHabit,
                )
            }

            composable(BidarRoutes.STATS) {
                StatsAchievementsScreen(
                    prefs = prefs,
                    onNavigateTab = navigateToTab,
                )
            }

            composable(BidarRoutes.SETTINGS) {
                SettingsScreen(
                    prefs = prefs,
                    onNavigateTab = navigateToTab,
                    onOpenNotificationsWidgets = { navController.navigate(BidarRoutes.NOTIFICATIONS_WIDGETS) },
                    onToggleDarkTheme = viewModel::setDarkTheme,
                    onToggleFingerprintLock = viewModel::setFingerprintLock,
                    onExportBackupJson = viewModel::exportLocalBackupJson,
                )
            }

            composable(
                route = BidarRoutes.ALARM_EDITOR,
                arguments = listOf(navArgument("alarmId") { type = NavType.IntType }),
            ) { backStackEntry ->
                val alarmId = backStackEntry.arguments?.getInt("alarmId") ?: -1
                AlarmEditorScreen(
                    alarmId = alarmId,
                    selectedMissions = editorMissions,
                    selectedSound = editorSound,
                    loadAlarm = viewModel::loadAlarmForEdit,
                    onToggleMission = viewModel::setEditorMissions,
                    onOpenMissionSoundSelector = { navController.navigate(BidarRoutes.MISSION_SOUND_SELECTOR) },
                    onSaveAlarm = viewModel::saveAlarm,
                    onDeleteAlarm = viewModel::deleteAlarm,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(BidarRoutes.MISSION_SOUND_SELECTOR) {
                MissionSoundSelectorScreen(
                    selectedMissions = editorMissions,
                    selectedSound = editorSound,
                    onUpdateMissions = viewModel::setEditorMissions,
                    onSelectSound = viewModel::setEditorSound,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(BidarRoutes.ALARM_RINGING_MISSION) {
                AlarmRingingMissionScreen(
                    audioEngine = viewModel.audioEngine,
                    onProceedBarcodeMission = { navController.navigate(BidarRoutes.BARCODE_IMAGE_MISSION) },
                    onProceedExerciseMission = { navController.navigate(BidarRoutes.EXERCISE_MEMORY_MISSION) },
                    onMissionFinished = { viewModel.completeMission("math", 25) },
                    onExitPreview = { navController.popBackStack() },
                )
            }

            composable(BidarRoutes.BARCODE_IMAGE_MISSION) {
                BarcodeImageMissionScreen(
                    onScanVerified = {
                        viewModel.completeMission("barcode", 30)
                        navController.popBackStack(BidarRoutes.HOME, inclusive = false)
                    },
                    onBack = { navController.popBackStack() },
                )
            }

            composable(BidarRoutes.EXERCISE_MEMORY_MISSION) {
                ExerciseMemoryMissionScreen(
                    onMissionComplete = {
                        viewModel.completeMission("exercise_memory", 35)
                        navController.popBackStack(BidarRoutes.HOME, inclusive = false)
                    },
                    onClose = { navController.popBackStack() },
                )
            }

            composable(BidarRoutes.NOTIFICATIONS_WIDGETS) {
                NotificationsWidgetsScreen(
                    clock = clock,
                    prefs = prefs,
                    onUpdateNotificationSettings = viewModel::updateNotificationSettings,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
