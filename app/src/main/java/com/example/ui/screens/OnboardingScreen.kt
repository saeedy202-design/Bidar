package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.components.BidarCard
import com.example.ui.components.BidarContentContainer
import com.example.util.PersianUtils

private const val ONBOARDING_SUNRISE_URL =
    "https://lh3.googleusercontent.com/aida/ALJJyrD-6RKNM7ZWtPmQKcdLAAqZdQj7QT80EoZx7re6qzLy3a_ptSU6ajcTpwXEB8dClReGv0TbhItmybw7YvzKcyUCGZJuGJQJ4pfX47vDFyNriOGBwxG7a5FSrz0wElDOgJduRPNxmzFjONI7PNPvl_AzvoyRibEyc2_fRvg7S8jnVo7KRJJzZDFwu277VSYkTasg3df7Y6jGVmv-o3YoKk2WezIbyvPA-CPlBM-v55TYam5E9zUuGWFm-mS4vw"

@Composable
fun OnboardingScreen(
    onFinish: (bedHour: Int, bedMinute: Int, wakeHour: Int, wakeMinute: Int) -> Unit,
    onSkip: () -> Unit,
) {
    var step by remember { mutableIntStateOf(0) }
    var bedHour by remember { mutableIntStateOf(23) }
    var bedMinute by remember { mutableIntStateOf(0) }
    var wakeHour by remember { mutableIntStateOf(6) }
    var wakeMinute by remember { mutableIntStateOf(30) }
    var exactAlarmGranted by remember { mutableStateOf(true) }
    var cameraMissionGranted by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxSize(),
    ) {
        BidarContentContainer {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(24.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Header: step dots + skip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(3) { index ->
                            val isActive = index == step
                            Box(
                                modifier = Modifier
                                    .width(if (isActive) 24.dp else 8.dp)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isActive) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant
                                    ),
                            )
                        }
                    }
                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.testTag("onboarding_skip_button"),
                    ) {
                        Text(
                            text = "رد کردن",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Step Content
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(targetState = step, label = "onboardingStep") { currentStep ->
                        when (currentStep) {
                            0 -> OnboardingStepIntro()
                            1 -> OnboardingStepSleepSchedule(
                                bedHour = bedHour,
                                bedMinute = bedMinute,
                                wakeHour = wakeHour,
                                wakeMinute = wakeMinute,
                                onBedChange = { h, m -> bedHour = h; bedMinute = m },
                                onWakeChange = { h, m -> wakeHour = h; wakeMinute = m },
                            )
                            else -> OnboardingStepPermissions(
                                exactAlarmGranted = exactAlarmGranted,
                                cameraMissionGranted = cameraMissionGranted,
                                onExactAlarmChange = { exactAlarmGranted = it },
                                onCameraChange = { cameraMissionGranted = it },
                            )
                        }
                    }
                }

                // Footer CTA
                Button(
                    onClick = {
                        if (step < 2) {
                            step++
                        } else {
                            onFinish(bedHour, bedMinute, wakeHour, wakeMinute)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("onboarding_next_button"),
                ) {
                    Text(
                        text = when (step) {
                            0 -> "شروع راه‌اندازی"
                            1 -> "ادامه"
                            else -> "ورود به داشبورد بیدار"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepIntro() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            shadowElevation = 2.dp,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.WbTwilight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    modifier = Modifier.size(48.dp),
                )
                AsyncImage(
                    model = ONBOARDING_SUNRISE_URL,
                    contentDescription = "طلوع آفتاب بیدار",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "به بیدار خوش آمدید",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "هر صبح، یک شروع تازه. زنگ هوشیار با مأموریت‌های واقعی، مدیریت خواب و عادت‌سازی روزانه — کاملاً رایگان و بدون نیاز به اینترنت.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            BidarCard(cornerRadius = 16) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Psychology,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "مأموریت‌های بیداری و سیستم ضدخواب مجدد",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            BidarCard(cornerRadius = 16) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "ذخیره‌سازی ۱۰۰٪ آفلاین و خصوصی روی گوشی",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepSleepSchedule(
    bedHour: Int,
    bedMinute: Int,
    wakeHour: Int,
    wakeMinute: Int,
    onBedChange: (Int, Int) -> Unit,
    onWakeChange: (Int, Int) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "برنامه خواب شما",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "ساعت خواب و بیداری پیشنهادی خود را مشخص کنید.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        BidarCard(cornerRadius = 24) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TimeStepperRow(
                    label = "ساعت خواب هدف",
                    hour = bedHour,
                    minute = bedMinute,
                    highlight = true,
                    onStep = { deltaMin ->
                        val total = ((bedHour * 60 + bedMinute + deltaMin) + 1440) % 1440
                        onBedChange(total / 60, total % 60)
                    },
                )
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                )
                TimeStepperRow(
                    label = "ساعت بیداری",
                    hour = wakeHour,
                    minute = wakeMinute,
                    highlight = false,
                    onStep = { deltaMin ->
                        val total = ((wakeHour * 60 + wakeMinute + deltaMin) + 1440) % 1440
                        onWakeChange(total / 60, total % 60)
                    },
                )
            }
        }
    }
}

@Composable
private fun TimeStepperRow(
    label: String,
    hour: Int,
    minute: Int,
    highlight: Boolean,
    onStep: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(onClick = { onStep(-15) }) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "کاهش $label",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = PersianUtils.formatTime(hour, minute),
                style = MaterialTheme.typography.headlineMedium,
                color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
            IconButton(onClick = { onStep(15) }) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "افزایش $label",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun OnboardingStepPermissions(
    exactAlarmGranted: Boolean,
    cameraMissionGranted: Boolean,
    onExactAlarmChange: (Boolean) -> Unit,
    onCameraChange: (Boolean) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "تأیید مجوزهای ضروری",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "هیچ دسترسی حساسی بدون توضیح و رضایت شما فعال نمی‌شود.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BidarCard(
                cornerRadius = 16,
                onClick = { onExactAlarmChange(!exactAlarmGranted) },
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "زنگ دقیق و اعلان‌ها",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "برای اجرای به‌موقع زنگ حتی در حالت بسته",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Checkbox(
                        checked = exactAlarmGranted,
                        onCheckedChange = onExactAlarmChange,
                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                    )
                }
            }

            BidarCard(
                cornerRadius = 16,
                onClick = { onCameraChange(!cameraMissionGranted) },
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "دوربین (فقط برای مأموریت‌ها)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "برای اسکن بارکد و تشخیص تصویر صبحگاهی",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Checkbox(
                        checked = cameraMissionGranted,
                        onCheckedChange = onCameraChange,
                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                    )
                }
            }
        }
    }
}
