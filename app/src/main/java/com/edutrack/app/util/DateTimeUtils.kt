package com.edutrack.app.util

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.roundToInt

private val zone: ZoneId
    get() = ZoneId.systemDefault()

private val fullDateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)
private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
private val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)

/** Converts a stored epoch value to the calendar date the user sees. */
fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(zone).toLocalDate()

/** Normalises a date to midnight so all sessions on one day share a key. */
fun LocalDate.toEpochMillis(): Long =
    atStartOfDay(zone).toInstant().toEpochMilli()

/** Monday is treated as the first day of the study week. */
fun LocalDate.startOfWeek(): LocalDate =
    with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

fun formatDuration(minutes: Int): String {
    if (minutes <= 0) return "0m"
    val hours = minutes / 60
    val remaining = minutes % 60
    return when {
        hours > 0 && remaining > 0 -> "${hours}h ${remaining}m"
        hours > 0 -> "${hours}h"
        else -> "${remaining}m"
    }
}

/** Formats a weekly goal stored in minutes as a compact hour label. */
fun formatGoalHours(minutes: Int): String {
    val hours = minutes / 60.0
    return if (hours % 1.0 == 0.0) "${hours.toInt()}h" else String.format(Locale.ENGLISH, "%.1fh", hours)
}

/** Hours with one decimal place, used on the statistics screen. */
fun formatDecimalHours(minutes: Int): String =
    String.format(Locale.ENGLISH, "%.1f h", minutes / 60.0)

fun formatFullDate(epochMillis: Long): String =
    epochMillis.toLocalDate().format(fullDateFormatter)

fun formatShortDate(epochMillis: Long): String =
    epochMillis.toLocalDate().format(shortDateFormatter)

fun formatMonth(epochMillis: Long): String =
    epochMillis.toLocalDate().format(monthFormatter)

/** Three-letter weekday label ("Mon") for the weekly bar chart. */
fun formatWeekday(date: LocalDate): String =
    date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)

/** "Today", "Yesterday" or a short date, used as history group headers. */
fun formatRelativeDay(date: LocalDate, today: LocalDate = LocalDate.now()): String =
    when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> date.format(fullDateFormatter)
    }

/** Human-friendly "last studied" label used on subject cards. */
fun formatLastStudied(epochMillis: Long?, today: LocalDate = LocalDate.now()): String {
    if (epochMillis == null) return "No sessions yet"
    val days = ChronoUnit.DAYS.between(epochMillis.toLocalDate(), today)
    return when {
        days <= 0L -> "Studied today"
        days == 1L -> "Studied yesterday"
        else -> "Studied $days days ago"
    }
}

/** Parses a decimal number of hours into whole minutes. */
fun hoursToMinutes(hours: String): Int? {
    val value = hours.trim().toDoubleOrNull() ?: return null
    return (value * 60).roundToInt()
}

/** Minutes rendered as an editable hour value, e.g. 90 -> "1.5". */
fun minutesToHoursInput(minutes: Int): String {
    val hours = minutes / 60.0
    return if (hours % 1.0 == 0.0) hours.toInt().toString() else String.format(Locale.ENGLISH, "%.1f", hours)
}
