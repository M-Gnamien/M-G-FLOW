package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val frenchLocale: Locale = Locale.FRENCH

    private fun isoFormatter(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun displayFormatter(): SimpleDateFormat =
        SimpleDateFormat("dd MMM yyyy", frenchLocale)

    private fun fullFrenchFormatter(): SimpleDateFormat =
        SimpleDateFormat("EEEE d MMMM yyyy", frenchLocale)

    private fun shortDayFormatter(): SimpleDateFormat =
        SimpleDateFormat("EEE", frenchLocale)

    private fun shortDayNumFormatter(): SimpleDateFormat =
        SimpleDateFormat("d MMM", frenchLocale)

    private fun monthYearFormatter(): SimpleDateFormat =
        SimpleDateFormat("MMMM yyyy", frenchLocale)

    fun todayIso(): String = isoFormatter().format(Date())

    fun offsetDaysIso(daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return isoFormatter().format(cal.time)
    }

    fun formatShortDisplay(isoDate: String): String {
        val date = parseIso(isoDate) ?: return isoDate
        return displayFormatter().format(date).replaceFirstChar { it.uppercase(frenchLocale) }
    }

    fun formatDayNum(isoDate: String): String {
        val date = parseIso(isoDate) ?: return isoDate
        return shortDayNumFormatter().format(date)
    }

    fun formatFullFrench(isoDate: String): String {
        val date = parseIso(isoDate) ?: return isoDate
        return fullFrenchFormatter().format(date).replaceFirstChar { it.uppercase(frenchLocale) }
    }

    fun formatShortWeekday(isoDate: String): String {
        val date = parseIso(isoDate) ?: return isoDate
        return shortDayFormatter().format(date)
            .replace(".", "")
            .take(3)
            .replaceFirstChar { it.uppercase(frenchLocale) }
    }

    fun formatMonthYear(monthOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.add(Calendar.MONTH, monthOffset)
        return monthYearFormatter().format(cal.time).replaceFirstChar { it.uppercase(frenchLocale) }
    }

    fun parseIso(isoDate: String): Date? = runCatching {
        isoFormatter().parse(isoDate)
    }.getOrNull()

    fun isValidIsoDate(isoDate: String): Boolean {
        val trimmed = isoDate.trim()
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(trimmed)) return false
        val formatter = isoFormatter().apply { isLenient = false }
        return runCatching { formatter.parse(trimmed) != null }.getOrDefault(false)
    }

    fun lastNDaysIso(days: Int, endOffset: Int = 0): List<String> {
        return (days - 1 downTo 0).map { back ->
            offsetDaysIso(endOffset - back)
        }
    }

    fun weekRangeIso(weekOffset: Int): Pair<String, String> {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        cal.add(Calendar.WEEK_OF_YEAR, weekOffset)
        val start = isoFormatter().format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, 6)
        val end = isoFormatter().format(cal.time)
        return start to end
    }

    fun weekDaysIso(weekOffset: Int): List<String> {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        cal.add(Calendar.WEEK_OF_YEAR, weekOffset)
        return (0..6).map { offset ->
            val day = isoFormatter().format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            day
        }
    }

    fun monthRangeIso(monthOffset: Int): Pair<String, String> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.add(Calendar.MONTH, monthOffset)
        val start = isoFormatter().format(cal.time)
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        cal.set(Calendar.DAY_OF_MONTH, maxDay)
        val end = isoFormatter().format(cal.time)
        return start to end
    }
}

object FormatUtils {
    private val frenchNumber: NumberFormat = NumberFormat.getIntegerInstance(Locale.FRENCH)

    fun formatInt(value: Int): String = frenchNumber.format(value)

    fun formatQty(value: Double): String {
        return if (value % 1.0 == 0.0) {
            frenchNumber.format(value.toLong())
        } else {
            String.format(Locale.FRENCH, "%.1f", value)
        }
    }

    fun formatPercent(value: Double): String {
        return String.format(Locale.FRENCH, "%.1f%%", value)
    }

    fun formatDuration(minutes: Int): String {
        return when {
            minutes <= 0 -> "0 min"
            minutes < 60 -> "$minutes min"
            minutes % 60 == 0 -> "${minutes / 60} h"
            else -> "${minutes / 60} h ${minutes % 60} min"
        }
    }

    fun calculatePercent(part: Int, total: Int): Double {
        if (total <= 0) return 0.0
        return (part.toDouble() / total.toDouble()) * 100.0
    }
}
