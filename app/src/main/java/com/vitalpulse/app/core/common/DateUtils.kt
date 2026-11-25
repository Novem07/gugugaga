package com.vitalpulse.app.core.common

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    private val shortDayFormatter = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())
    private val monthDayFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
    private val fullDateFormatter = DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault())
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

    fun epochDayDaysAgo(daysAgo: Long): Long = LocalDate.now().minusDays(daysAgo).toEpochDay()

    fun formatFullDate(epochDay: Long): String =
        LocalDate.ofEpochDay(epochDay).format(fullDateFormatter)

    fun formatShortDay(epochDay: Long): String =
        LocalDate.ofEpochDay(epochDay).format(shortDayFormatter)

    fun formatMonthDay(epochDay: Long): String =
        LocalDate.ofEpochDay(epochDay).format(monthDayFormatter)

    fun formatTime(timestampMillis: Long): String =
        Instant.ofEpochMilli(timestampMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalTime()
            .format(timeFormatter)

    fun currentHourOfDay(): Int = LocalTime.now().hour
}
