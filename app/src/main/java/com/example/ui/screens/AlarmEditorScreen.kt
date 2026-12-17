package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.AlarmEntity
import com.example.ui.components.BidarCard
import com.example.ui.components.BidarContentContainer
import com.example.ui.components.BidarDetailTopBar
import com.example.ui.components.BidarPrimaryPillButton
import com.example.util.PersianUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AlarmEditorScreen(
    alarmId: Int,
    selectedMissions: Set<String>,
    selectedSound: String,
    loadAlarm: suspend (Int) -> AlarmEntity?,
    onToggleMission: (Set<String>) -> Unit,
    onOpenMissionSoundSelector: () -> Unit,
    onSaveAlarm: (
        alarmId: Int,
        hour: Int,
        minute: Int,
        title: String,
        repeatDays: Set<Int>,
        antiSnooze: Boolean,
        noSnooze: Boolean,
    ) -> Unit,
    onDeleteAlarm: (Int) -> Unit,
    onBack: () -> Unit,
) {
    var hour by remember { mutableIntStateOf(6) }
    var minute by remember { mutableIntStateOf(30) }
    var title by remember { mutableStateOf("بیداری روز کاری") }
    var repeatDays by remember { mutableStateOf(setOf(0, 1, 2, 3, 4)) }
    var antiSnooze by remember { mutableStateOf(true) }
    var noSnooze by remember { mutableStateOf(true) }
    var showSaveBanner by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(alarmId) {
        val loaded = loadAlarm(alarmId)
        if (loaded != null) {
            hour = loaded.hour
            minute = loaded.minute
            title = loaded.title
            repeatDays = loaded.repeatDaysCsv.split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .toSet()
            antiSnooze = loaded.antiSnoozeEnabled
            noSnooze = loaded.noSnoozeEnabled
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            BidarDetailTopBar(
                title = if (alarmId > 0) "ویرایش زنگ" else "تنظیم زنگ جدید",
                onBack = onBack,
                trailingContent = {
                    BidarPrimaryPillButton(
                        text = "ذخیره زنگ",
                        onClick = {
                            onSaveAlarm(alarmId, hour, minute, title, repeatDays, antiSnooze, noSnooze)
                            showSaveBanner = true
                            scope.launch {
                                delay(1200)
                                onBack()
                            }
                        },
                        modifier = Modifier.testTag("save_alarm_button"),
                    )
                },
            )
        },
    ) { innerPadding ->
        BidarContentContainer(modifier = Modifier.padding(innerPadding)) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                if (showSaveBanner) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "زنگ با موفقیت در حافظه دستگاه ذخیره شد",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    }
                }

                // Time stepper card
                item {
                    BidarCard(cornerRadius = 24) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "ساعت بیداری را تنظیم کنید",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    TimeUnitColumn(
                                        value = PersianUtils.padTwoPersian(hour),
                                        upDesc = "افزایش ساعت",
                                        downDesc = "کاهش ساعت",
                                        onUp = { hour = (hour + 1) % 24 },
                                        onDown = { hour = (hour + 23) % 24 },
                                    )
                                    Text(
                                        text = ":",
                                        style = MaterialTheme.typography.displayLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    TimeUnitColumn(
                                        value = PersianUtils.padTwoPersian(minute),
                                        upDesc = "افزایش دقیقه",
                                        downDesc = "کاهش دقیقه",
                                        onUp = { minute = (minute + 5) % 60 },
                                        onDown = { minute = (minute + 55) % 60 },
                                    )
                                }
                            }
                        }
                    }
                }

                // Title and Repeat Days
                item {
                    BidarCard(cornerRadius = 16) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "عنوان زنگ",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("alarm_title_input"),
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "روزهای تکرار",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                val days = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    days.forEachIndexed { index, label ->
                                        val selected = repeatDays.contains(index)
                                        Surface(
                                            onClick = {
                                                repeatDays = if (selected) repeatDays - index else repeatDays + index
                                            },
                                            shape = CircleShape,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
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
                        }
                    }
                }

                // Wake-up Mission Selector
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
                                    text = "موتور مأموریت بیداری",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                TextButton(onClick = onOpenMissionSoundSelector) {
                                    Text(
                                        text = if (selectedMissions.size > 1) "مأموریت ترکیبی فعال" else "همه ۱۰ مأموریت",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }

                            val quickMissions = listOf(
                                Triple("math", "ریاضی (۳ سؤال)", Icons.Outlined.Calculate),
                                Triple("barcode", "اسکن بارکد", Icons.Outlined.QrCodeScanner),
                                Triple("walk", "قدم زدن", Icons.Outlined.DirectionsWalk),
                                Triple("exercise", "ورزش (اسکات)", Icons.Outlined.FitnessCenter),
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (rowIndex in 0..1) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        for (colIndex in 0..1) {
                                            val (key, label, icon) = quickMissions[rowIndex * 2 + colIndex]
                                            val active = selectedMissions.contains(key)
                                            MissionOptionTile(
                                                label = label,
                                                icon = icon,
                                                selected = active,
                                                onClick = {
                                                    val next = if (active) selectedMissions - key else selectedMissions + key
                                                    onToggleMission(next)
                                                },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Sound, Anti-snooze & No-snooze
                item {
                    BidarCard(cornerRadius = 16) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onOpenMissionSoundSelector)
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = "صدای زنگ",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "$selectedSound • افزایش تدریجی",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Outlined.VolumeUp,
                                    contentDescription = "انتخاب صدا",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { antiSnooze = !antiSnooze },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "سیستم ضدخواب مجدد",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "بررسی مجدد هوشیاری پس از ۵ دقیقه",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Checkbox(
                                    checked = antiSnooze,
                                    onCheckedChange = { antiSnooze = it },
                                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                                )
                            }

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { noSnooze = !noSnooze },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "حالت بدون اسنوز",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "حذف دکمه تعویق برای بیداری قطعی",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Checkbox(
                                    checked = noSnooze,
                                    onCheckedChange = { noSnooze = it },
                                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                                )
                            }
                        }
                    }
                }

                if (alarmId > 0) {
                    item {
                        OutlinedButton(
                            onClick = {
                                onDeleteAlarm(alarmId)
                                onBack()
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "حذف این زنگ",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeUnitColumn(
    value: String,
    upDesc: String,
    downDesc: String,
    onUp: () -> Unit,
    onDown: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        IconButton(onClick = onUp) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = upDesc,
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Text(
            text = value,
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        IconButton(onClick = onDown) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = downDesc,
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun MissionOptionTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
