package com.example.util

import java.util.Calendar
import java.util.Locale

object PersianUtils {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    private val jalaliMonths = arrayOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    private val gregorianMonthsShort = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toPersianDigits(number: Int): String = toPersianDigits(number.toString())

    fun padTwoPersian(number: Int): String =
        toPersianDigits(String.format(Locale.US, "%02d", number))

    fun formatTime(hour: Int, minute: Int, second: Int? = null, is24Hour: Boolean = true): String {
        val displayHour: Int
        val suffix: String
        if (is24Hour) {
            displayHour = hour
            suffix = ""
        } else {
            suffix = if (hour >= 12) " ب.ظ" else " ق.ظ"
            displayHour = if (hour % 12 == 0) 12 else hour % 12
        }
        val base = if (second != null) {
            String.format(Locale.US, "%02d:%02d:%02d", displayHour, minute, second)
        } else {
            String.format(Locale.US, "%02d:%02d", displayHour, minute)
        }
        return toPersianDigits(base) + suffix
    }

    fun formatDurationHoursMinutes(totalMinutes: Int): String {
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return "${toPersianDigits(h)}:${padTwoPersian(m)}"
    }

    fun formatJalaliDate(calendar: Calendar): String {
        val (jy, jm, jd) = gregorianToJalali(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        return "${toPersianDigits(jd)} ${jalaliMonths[jm - 1]} ${toPersianDigits(jy)}"
    }

    fun formatGregorianDate(calendar: Calendar): String {
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val month = gregorianMonthsShort[calendar.get(Calendar.MONTH)]
        val year = calendar.get(Calendar.YEAR)
        return "$day $month $year"
    }

    fun formatDayStatus(calendar: Calendar): String {
        return when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> "شنبه • روز کاری"
            Calendar.SUNDAY -> "یک‌شنبه • روز کاری"
            Calendar.MONDAY -> "دوشنبه • روز کاری"
            Calendar.TUESDAY -> "سه‌شنبه • روز کاری"
            Calendar.WEDNESDAY -> "چهارشنبه • روز کاری"
            Calendar.THURSDAY -> "پنج‌شنبه • روز کاری"
            Calendar.FRIDAY -> "جمعه • آخر هفته"
            else -> "روز کاری"
        }
    }

    fun formatShortWeekday(calendar: Calendar): String {
        val dayName = when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> "شنبه"
            Calendar.SUNDAY -> "یک‌شنبه"
            Calendar.MONDAY -> "دوشنبه"
            Calendar.TUESDAY -> "سه‌شنبه"
            Calendar.WEDNESDAY -> "چهارشنبه"
            Calendar.THURSDAY -> "پنج‌شنبه"
            Calendar.FRIDAY -> "جمعه"
            else -> ""
        }
        val (_, jm, jd) = gregorianToJalali(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        return "$dayName ${toPersianDigits(jd)} ${jalaliMonths[jm - 1]}"
    }

    fun formatCountdownToAlarm(now: Calendar, alarmHour: Int, alarmMinute: Int): String {
        val currentTotalSeconds =
            now.get(Calendar.HOUR_OF_DAY) * 3600 + now.get(Calendar.MINUTE) * 60 + now.get(Calendar.SECOND)
        val alarmTotalSeconds = alarmHour * 3600 + alarmMinute * 60
        var diffSeconds = alarmTotalSeconds - currentTotalSeconds
        if (diffSeconds <= 0) {
            diffSeconds += 24 * 3600
        }
        val hours = diffSeconds / 3600
        val minutes = (diffSeconds % 3600) / 60
        val seconds = diffSeconds % 60
        return when {
            hours > 0 -> "${toPersianDigits(hours)} ساعت و ${toPersianDigits(minutes)} دقیقه دیگر"
            minutes > 0 -> "${toPersianDigits(minutes)} دقیقه و ${toPersianDigits(seconds)} ثانیه دیگر"
            else -> "${toPersianDigits(seconds)} ثانیه دیگر"
        }
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 + gd + gdm[gm - 1]
        var jy = -1595 + 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + days / 31
            jd = 1 + days % 31
        } else {
            jm = 7 + (days - 186) / 30
            jd = 1 + (days - 186) % 30
        }
        return Triple(jy, jm, jd)
    }
}
