package com.vitalpulse.app.core.common

import com.vitalpulse.app.domain.model.AppLanguage
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    private val viLocale = Locale("vi", "VN")
    private val enLocale = Locale.ENGLISH

    private val viShortDay = DateTimeFormatter.ofPattern("EEE", viLocale)
    private val enShortDay = DateTimeFormatter.ofPattern("EEE", enLocale)
    private val viMonthDay = DateTimeFormatter.ofPattern("d/M", viLocale)
    private val enMonthDay = DateTimeFormatter.ofPattern("MMM d", enLocale)
    private val viFullDate = DateTimeFormatter.ofPattern("EEEE, d 'thg' M", viLocale)
    private val enFullDate = DateTimeFormatter.ofPattern("EEEE, MMM d", enLocale)
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", enLocale)

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

    fun formatFullDate(epochDay: Long, lang: AppLanguage = AppLanguage.VI): String {
        val raw = LocalDate.ofEpochDay(epochDay)
            .format(if (lang == AppLanguage.VI) viFullDate else enFullDate)
        return raw.replaceFirstChar { it.uppercase() }
    }

    fun formatShortDay(epochDay: Long, lang: AppLanguage = AppLanguage.VI): String =
        LocalDate.ofEpochDay(epochDay)
            .format(if (lang == AppLanguage.VI) viShortDay else enShortDay)

    fun formatMonthDay(epochDay: Long, lang: AppLanguage = AppLanguage.VI): String =
        LocalDate.ofEpochDay(epochDay)
            .format(if (lang == AppLanguage.VI) viMonthDay else enMonthDay)

    fun formatTime(timestampMillis: Long): String =
        Instant.ofEpochMilli(timestampMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalTime()
            .format(timeFormatter)

    fun formatElapsedDuration(elapsedMillis: Long, lang: AppLanguage): String {
        val totalMinutes = (elapsedMillis / 60_000L).coerceAtLeast(0L)
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        val secs = ((elapsedMillis / 1_000L) % 60L).coerceAtLeast(0L)
        return if (lang == AppLanguage.VI) {
            if (hours > 0) "${hours}g ${"%02d".format(mins)}p" else "${mins}p ${"%02d".format(secs)}s"
        } else {
            if (hours > 0) "${hours}h ${"%02d".format(mins)}m" else "${mins}m ${"%02d".format(secs)}s"
        }
    }

    fun currentHourOfDay(): Int = LocalTime.now().hour
}
