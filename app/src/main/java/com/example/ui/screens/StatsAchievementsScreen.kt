package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.data.BidarPreferences
import com.example.ui.components.BidarBottomNavBar
import com.example.ui.components.BidarCard
import com.example.ui.components.BidarContentContainer
import com.example.ui.components.BidarMainTopBar
import com.example.ui.navigation.BidarRoutes
import com.example.ui.theme.BidarTheme
import com.example.util.PersianUtils

@Composable
fun StatsAchievementsScreen(
    prefs: BidarPreferences,
    onNavigateTab: (String) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            BidarMainTopBar(
                subtitle = "آمار، گزارش‌ها و دستاوردها",
                trailingContent = {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = "سطح ۷ • سحرخیز",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                },
            )
        },
        bottomBar = {
            BidarBottomNavBar(
                currentRoute = BidarRoutes.STATS,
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
                // 2x2 KPI Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            KpiCard(
                                label = "درصد موفقیت بیداری",
                                value = "۹۲٪",
                                sublabel = "۲۸ زنگ موفق در ماه",
                                valueColor = MaterialTheme.colorScheme.primary,
                                sublabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            KpiCard(
                                label = "میانگین بیدار شدن",
                                value = "۰۶:۳۴",
                                sublabel = "۴ دقیقه تأخیر میانگین",
                                valueColor = MaterialTheme.colorScheme.onSurface,
                                sublabelColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            KpiCard(
                                label = "مأموریت‌های انجام‌شده",
                                value = PersianUtils.toPersianDigits(prefs.completedMissionsTotal),
                                sublabel = "بدون بازگشت به خواب",
                                valueColor = MaterialTheme.colorScheme.onSurface,
                                sublabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            KpiCard(
                                label = "بهترین رکورد زنجیره",
                                value = "${PersianUtils.toPersianDigits(prefs.bestStreakDays)} روز",
                                sublabel = "رکورد فعلی: ${PersianUtils.toPersianDigits(prefs.currentStreakDays)} روز",
                                valueColor = BidarTheme.extraColors.accent,
                                sublabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Weekly Wake-up Consistency Bar Chart
                item {
                    BidarCard(cornerRadius = 24) {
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
                                    text = "نظم بیداری هفتگی",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                ) {
                                    Text(
                                        text = "هدف: ۰۶:۳۰",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            val weeklyBars = listOf(
                                Triple("ش", 0.80f, MaterialTheme.colorScheme.primary),
                                Triple("ی", 0.96f, MaterialTheme.colorScheme.primary),
                                Triple("د", 0.80f, MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)),
                                Triple("س", 0.96f, MaterialTheme.colorScheme.primary),
                                Triple("چ", 0.64f, BidarTheme.extraColors.accent),
                                Triple("پ", 0.56f, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                                Triple("ج", 0.80f, MaterialTheme.colorScheme.primary),
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(116.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                weeklyBars.forEach { (day, frac, color) ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom,
                                        modifier = Modifier.height(116.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(20.dp)
                                                .height((90 * frac).dp)
                                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                                .background(color),
                                        )
                                        Text(
                                            text = day,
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

                // Offline Challenges & Badges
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
                                    text = "چالش‌ها و نشان‌های انگیزشی",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${formatWithComma(prefs.totalPoints)} امتیاز",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }

                            ChallengeRow(
                                title = "چالش ۷ روز بیداری بدون اسنوز",
                                subtitle = "۵ از ۷ روز تکمیل شده",
                                percent = "۷۱٪",
                                icon = Icons.Outlined.EmojiEvents,
                                iconTint = BidarTheme.extraColors.accent,
                            )
                            ChallengeRow(
                                title = "چالش ۳۰ روز نظم خواب",
                                subtitle = "۱۲ از ۳۰ روز تکمیل شده",
                                percent = "۴۰٪",
                                icon = Icons.Outlined.MilitaryTech,
                                iconTint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    sublabel: String,
    valueColor: Color,
    sublabelColor: Color,
    modifier: Modifier = Modifier,
) {
    BidarCard(
        cornerRadius = 24,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = valueColor,
            )
            Text(
                text = sublabel,
                style = MaterialTheme.typography.labelSmall,
                color = sublabelColor,
            )
        }
    }
}

@Composable
private fun ChallengeRow(
    title: String,
    subtitle: String,
    percent: String,
    icon: ImageVector,
    iconTint: Color,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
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
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = percent,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private fun formatWithComma(value: Int): String {
    val raw = value.toString()
    val formatted = if (raw.length > 3) {
        raw.dropLast(3) + "," + raw.takeLast(3)
    } else {
        raw
    }
    return PersianUtils.toPersianDigits(formatted)
}
