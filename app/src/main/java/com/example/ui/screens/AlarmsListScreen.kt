package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlarmOn
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Weekend
import androidx.compose.material.icons.rounded.AddAlarm
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AlarmEntity
import com.example.data.BidarPreferences
import com.example.ui.components.BidarBottomNavBar
import com.example.ui.components.BidarCard
import com.example.ui.components.BidarContentContainer
import com.example.ui.components.BidarMainTopBar
import com.example.ui.components.BidarPrimaryPillButton
import com.example.ui.components.BidarSwitch
import com.example.ui.navigation.BidarRoutes
import com.example.ui.theme.BidarTheme
import com.example.util.PersianUtils
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlarmsListScreen(
    clock: Calendar,
    prefs: BidarPreferences,
    alarms: List<AlarmEntity>,
    onNavigateTab: (String) -> Unit,
    onAddAlarm: () -> Unit,
    onEditAlarm: (Int) -> Unit,
    onToggleAlarm: (AlarmEntity) -> Unit,
    onPreviewAlarm: () -> Unit,
) {
    var selectedFilter by remember { mutableStateOf("all") }

    val filteredAlarms = remember(alarms, selectedFilter) {
        if (selectedFilter == "all") alarms else alarms.filter { it.category == selectedFilter }
    }
    val nextAlarm = remember(alarms) {
        alarms.firstOrNull { it.isEnabled } ?: alarms.firstOrNull()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            BidarMainTopBar(
                subtitle = "مدیریت زنگ‌های هشدار",
                trailingContent = {
                    BidarPrimaryPillButton(
                        text = "زنگ جدید",
                        icon = Icons.Rounded.AddAlarm,
                        onClick = onAddAlarm,
                        modifier = Modifier.testTag("alarms_add_button"),
                    )
                },
            )
        },
        bottomBar = {
            BidarBottomNavBar(
                currentRoute = BidarRoutes.ALARMS,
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
                // Next alarm summary banner
                if (nextAlarm != null) {
                    item {
                        BidarCard(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            cornerRadius = 24,
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.AlarmOn,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Column {
                                        val timeLabel = PersianUtils.formatTime(
                                            nextAlarm.hour,
                                            nextAlarm.minute,
                                            is24Hour = prefs.is24Hour,
                                        )
                                        Text(
                                            text = "زنگ بعدی: $timeLabel",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = PersianUtils.formatCountdownToAlarm(clock, nextAlarm.hour, nextAlarm.minute),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }

                                Surface(
                                    onClick = onPreviewAlarm,
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 40.dp)
                                        .testTag("alarms_preview_button"),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    ) {
                                        Text(
                                            text = "پیش‌نمایش",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Filter chips
                item {
                    val filters = listOf(
                        "all" to "همه (${PersianUtils.toPersianDigits(alarms.size)})",
                        "work" to "روزهای کاری",
                        "sport" to "باشگاه و ورزش",
                        "smart" to "هوشمند خواب",
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        filters.forEach { (key, label) ->
                            val selected = selectedFilter == key
                            Surface(
                                onClick = { selectedFilter = key },
                                shape = CircleShape,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                // Alarm list
                items(filteredAlarms, key = { it.id }) { alarm ->
                    BidarCard(
                        cornerRadius = 24,
                        onClick = { onEditAlarm(alarm.id) },
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    val iconVec = when (alarm.iconKey) {
                                        "sunny" -> Icons.Outlined.WbSunny
                                        "weekend" -> Icons.Outlined.Weekend
                                        "fitness_center" -> Icons.Outlined.FitnessCenter
                                        "menu_book" -> Icons.Outlined.MenuBook
                                        else -> Icons.Outlined.AlarmOn
                                    }
                                    val iconTint = when (alarm.iconKey) {
                                        "weekend" -> BidarTheme.extraColors.accent
                                        "menu_book" -> MaterialTheme.colorScheme.tertiary
                                        else -> MaterialTheme.colorScheme.primary
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainerLow),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = iconVec,
                                            contentDescription = null,
                                            tint = iconTint,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = PersianUtils.formatTime(
                                                alarm.hour,
                                                alarm.minute,
                                                is24Hour = prefs.is24Hour,
                                            ),
                                            style = MaterialTheme.typography.headlineLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = alarm.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                                BidarSwitch(
                                    checked = alarm.isEnabled,
                                    onCheckedChange = { onToggleAlarm(alarm) },
                                    contentDescription = "تغییر وضعیت ${alarm.title}",
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = alarm.repeatLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                ) {
                                    Text(
                                        text = alarm.missionSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                if (alarm.antiSnoozeEnabled) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    ) {
                                        Text(
                                            text = "ضدخواب مجدد",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = alarm.soundSummary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = if (alarm.category == "work") "آزمایش زنگ" else "ویرایش",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clickable {
                                            if (alarm.category == "work") onPreviewAlarm() else onEditAlarm(alarm.id)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
