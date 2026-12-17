package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlarmOn
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.BidarPreferences
import com.example.ui.components.BidarCard
import com.example.ui.components.BidarContentContainer
import com.example.ui.components.BidarDetailTopBar
import com.example.util.PersianUtils
import java.util.Calendar

@Composable
fun NotificationsWidgetsScreen(
    clock: Calendar,
    prefs: BidarPreferences,
    onUpdateNotificationSettings: (
        sleepAndNextAlarm: Boolean,
        wakeAndMission: Boolean,
        habitReminders: Boolean,
        permissionWarnings: Boolean,
    ) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            BidarDetailTopBar(
                title = "اعلان‌ها و ویجت‌های صفحه اصلی",
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        BidarContentContainer(modifier = Modifier.padding(innerPadding)) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                // Independent notification categories
                item {
                    BidarCard(cornerRadius = 16) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "مدیریت مستقل اعلان‌ها",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(bottom = 4.dp),
                            )

                            NotificationCheckboxRow(
                                label = "اعلان زمان خواب و زنگ بعدی",
                                checked = prefs.notifSleepAndNextAlarm,
                                onCheckedChange = {
                                    onUpdateNotificationSettings(
                                        it,
                                        prefs.notifWakeAndMission,
                                        prefs.notifHabitReminders,
                                        prefs.notifPermissionWarnings,
                                    )
                                },
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            NotificationCheckboxRow(
                                label = "اعلان تأیید بیداری و مأموریت ناقص",
                                checked = prefs.notifWakeAndMission,
                                onCheckedChange = {
                                    onUpdateNotificationSettings(
                                        prefs.notifSleepAndNextAlarm,
                                        it,
                                        prefs.notifHabitReminders,
                                        prefs.notifPermissionWarnings,
                                    )
                                },
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            NotificationCheckboxRow(
                                label = "یادآور عادت‌های روزانه",
                                checked = prefs.notifHabitReminders,
                                onCheckedChange = {
                                    onUpdateNotificationSettings(
                                        prefs.notifSleepAndNextAlarm,
                                        prefs.notifWakeAndMission,
                                        it,
                                        prefs.notifPermissionWarnings,
                                    )
                                },
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            NotificationCheckboxRow(
                                label = "هشدار خطای مجوز و زنگ ازدست‌رفته",
                                checked = prefs.notifPermissionWarnings,
                                onCheckedChange = {
                                    onUpdateNotificationSettings(
                                        prefs.notifSleepAndNextAlarm,
                                        prefs.notifWakeAndMission,
                                        prefs.notifHabitReminders,
                                        it,
                                    )
                                },
                            )
                        }
                    }
                }

                // Android Home Widgets Previews
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "پیش‌نمایش ویجت‌های اندروید",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        // 4x2 Clock & Next Alarm widget preview
                        BidarCard(cornerRadius = 24) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = PersianUtils.formatTime(
                                            clock.get(Calendar.HOUR_OF_DAY),
                                            clock.get(Calendar.MINUTE),
                                        ),
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = PersianUtils.formatShortWeekday(clock),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    ) {
                                        Text(
                                            text = "زنگ بعدی: ۰۶:۳۰",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                    Text(
                                        text = "عادت‌ها: ۲ از ۴",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        // 2x1 Quick Action Widgets
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.weight(1f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "زنگ سریع ۰۶:۳۰",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                    Icon(
                                        imageVector = Icons.Outlined.AlarmOn,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }

                            BidarCard(
                                cornerRadius = 16,
                                modifier = Modifier.weight(1f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "خواب: ۷:۲۰",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Icon(
                                        imageVector = Icons.Outlined.Bedtime,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationCheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
        )
    }
}
