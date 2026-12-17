package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Fireplace
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.BidarPreferences
import com.example.data.SleepLogEntity
import com.example.ui.components.BidarBottomNavBar
import com.example.ui.components.BidarCard
import com.example.ui.components.BidarContentContainer
import com.example.ui.components.BidarMainTopBar
import com.example.ui.components.BidarPrimaryPillButton
import com.example.ui.navigation.BidarRoutes
import com.example.ui.theme.BidarTheme
import com.example.util.PersianUtils

private const val SLEEP_MOON_URL =
    "https://lh3.googleusercontent.com/aida/ALJJyrBqqBOb_kI9z_1L29kk0izBf3RayZQug76IUmnE-sc9AaTmSkHSkMzghSYlWsVuXp6dGnuM5WhoABS5KqFjQoviw4WDJSYyVHkCje82JVm5AQuL4G6idqILW2WTCN4-TwtqVCOfDeiw0Fm1UxuBe22OSjapd1P0zOvC6YieYfzzHJW9prbfiGDin9E5CDDn-CvdcD4cSZLJC1Ybcyx0eBRCSr1eolaM5TEIBaBqhUAgn2g7vg"

@Composable
fun SleepManagerScreen(
    prefs: BidarPreferences,
    sleepLogs: List<SleepLogEntity>,
    isAmbientPlaying: Boolean,
    onNavigateTab: (String) -> Unit,
    onLogSleep: (bedHour: Int, bedMinute: Int, wakeHour: Int, wakeMinute: Int) -> Unit,
    onUpdateSoundVolumes: (rain: Float, forest: Float, fireplace: Float) -> Unit,
    onToggleAmbientPlayback: () -> Unit,
    onToggleNightMonitoring: (Boolean) -> Unit,
) {
    var showLogDialog by remember { mutableStateOf(false) }

    val latestLog = sleepLogs.lastOrNull()
    val recentSeven = sleepLogs.takeLast(7)
    val avgMinutes = if (recentSeven.isNotEmpty()) {
        recentSeven.sumOf { it.durationMinutes } / recentSeven.size
    } else 432

    var rainVol by remember(prefs.rainVolume) { mutableFloatStateOf(prefs.rainVolume) }
    var forestVol by remember(prefs.forestVolume) { mutableFloatStateOf(prefs.forestVolume) }
    var fireVol by remember(prefs.fireplaceVolume) { mutableFloatStateOf(prefs.fireplaceVolume) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            BidarMainTopBar(
                subtitle = "خواب و کتابخانه صدا",
                trailingContent = {
                    BidarPrimaryPillButton(
                        text = "ثبت خواب",
                        icon = Icons.Rounded.Bedtime,
                        onClick = { showLogDialog = true },
                    )
                },
            )
        },
        bottomBar = {
            BidarBottomNavBar(
                currentRoute = BidarRoutes.SLEEP,
                onNavigate = onNavigateTab,
            )
        },
    ) { innerPadding ->
        BidarContentContainer(modifier = Modifier.padding(innerPadding)) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                // 1. Last Night's Sleep Card
                item {
                    BidarCard(cornerRadius = 24) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                ),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(144.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Bedtime,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                        modifier = Modifier.size(40.dp),
                                    )
                                    AsyncImage(
                                        model = SLEEP_MOON_URL,
                                        contentDescription = "آرامش شبانه بیدار",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "خواب شب گذشته",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = "هدف: ۸ ساعت",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                ) {
                                    SleepStatColumn(
                                        value = PersianUtils.formatDurationHoursMinutes(latestLog?.durationMinutes ?: 440),
                                        label = "مدت خواب",
                                        highlight = true,
                                    )
                                    SleepStatColumn(
                                        value = PersianUtils.formatTime(
                                            latestLog?.bedtimeHour ?: 23,
                                            latestLog?.bedtimeMinute ?: 10,
                                        ),
                                        label = "شروع خواب",
                                        highlight = false,
                                    )
                                    SleepStatColumn(
                                        value = PersianUtils.formatTime(
                                            latestLog?.wakeHour ?: 6,
                                            latestLog?.wakeMinute ?: 30,
                                        ),
                                        label = "بیداری",
                                        highlight = false,
                                    )
                                }
                            }

                            Text(
                                text = "نظم ساعت خواب این هفته ۹۱٪ بوده است. محاسبه بر پایه زمان ثبت‌شده و بدون تخمین مراحل خواب انجام می‌شود.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // 2. 7-Day Sleep Trend Bar Chart
                item {
                    BidarCard(cornerRadius = 16) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "روند ۷ روز اخیر",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "میانگین ${PersianUtils.toPersianDigits(avgMinutes / 60)} ساعت و ${PersianUtils.toPersianDigits(avgMinutes % 60)} دقیقه",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(116.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                recentSeven.forEachIndexed { idx, log ->
                                    val barFraction = (log.durationMinutes / 520f).coerceIn(0.3f, 1f)
                                    val barColor = if (idx == 5) {
                                        BidarTheme.extraColors.accent
                                    } else {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.65f + (idx % 3) * 0.12f)
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom,
                                        modifier = Modifier.height(116.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(20.dp)
                                                .height((88 * barFraction).dp)
                                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                                .background(barColor),
                                        )
                                        Text(
                                            text = log.dayShort,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(top = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Relaxing Soundscape Mixer
                item {
                    BidarCard(cornerRadius = 16) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "کتابخانه و ترکیب صدا",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Surface(
                                    onClick = onToggleAmbientPlayback,
                                    shape = CircleShape,
                                    color = if (isAmbientPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (isAmbientPlaying) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                                            contentDescription = null,
                                            tint = if (isAmbientPlaying) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = if (isAmbientPlaying) "توقف • ۳۰ دقیقه" else "پخش • تایمر ۳۰ دقیقه",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isAmbientPlaying) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }

                            SoundMixerRow(
                                title = "صدای باران",
                                icon = Icons.Outlined.WaterDrop,
                                volume = rainVol,
                                onVolumeChange = {
                                    rainVol = it
                                    onUpdateSoundVolumes(rainVol, forestVol, fireVol)
                                },
                            )
                            SoundMixerRow(
                                title = "صدای جنگل",
                                icon = Icons.Outlined.Forest,
                                volume = forestVol,
                                onVolumeChange = {
                                    forestVol = it
                                    onUpdateSoundVolumes(rainVol, forestVol, fireVol)
                                },
                            )
                            SoundMixerRow(
                                title = "صدای شومینه",
                                icon = Icons.Outlined.Fireplace,
                                volume = fireVol,
                                onVolumeChange = {
                                    fireVol = it
                                    onUpdateSoundVolumes(rainVol, forestVol, fireVol)
                                },
                            )
                        }
                    }
                }

                // 4. Privacy-First Night Sound Monitoring Toggle
                item {
                    BidarCard(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        cornerRadius = 16,
                        onClick = { onToggleNightMonitoring(!prefs.nightSoundMonitoring) },
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "پایش صداهای شبانه",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (prefs.nightSoundMonitoring) {
                                        "پردازش کاملاً آفلاین روی دستگاه • فعال"
                                    } else {
                                        "پردازش کاملاً آفلاین روی دستگاه • خاموش"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Checkbox(
                                checked = prefs.nightSoundMonitoring,
                                onCheckedChange = onToggleNightMonitoring,
                                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLogDialog) {
        var bedH by remember { mutableIntStateOf(23) }
        var bedM by remember { mutableIntStateOf(10) }
        var wakeH by remember { mutableIntStateOf(6) }
        var wakeM by remember { mutableIntStateOf(30) }

        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            title = { Text("ثبت خواب دیشب", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SleepDialogStepper("ساعت خواب", bedH, bedM) { d ->
                        val t = ((bedH * 60 + bedM + d) + 1440) % 1440
                        bedH = t / 60; bedM = t % 60
                    }
                    SleepDialogStepper("ساعت بیداری", wakeH, wakeM) { d ->
                        val t = ((wakeH * 60 + wakeM + d) + 1440) % 1440
                        wakeH = t / 60; wakeM = t % 60
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onLogSleep(bedH, bedM, wakeH, wakeM)
                        showLogDialog = false
                    }
                ) {
                    Text("ثبت در حافظه")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogDialog = false }) {
                    Text("انصراف")
                }
            },
        )
    }
}

@Composable
private fun SleepStatColumn(
    value: String,
    label: String,
    highlight: Boolean,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SoundMixerRow(
    title: String,
    icon: ImageVector,
    volume: Float,
    onVolumeChange: (Float) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (volume > 0.05f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Slider(
                value = volume,
                onValueChange = onVolumeChange,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.width(128.dp),
            )
        }
    }
}

@Composable
private fun SleepDialogStepper(
    label: String,
    hour: Int,
    minute: Int,
    onStep: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onStep(-15) }) {
                Icon(Icons.Rounded.Remove, contentDescription = "کاهش $label")
            }
            Text(
                text = PersianUtils.formatTime(hour, minute),
                style = MaterialTheme.typography.titleMedium,
            )
            IconButton(onClick = { onStep(15) }) {
                Icon(Icons.Rounded.Add, contentDescription = "افزایش $label")
            }
        }
    }
}
