package com.deeeelay.injectiontracker.ui.components

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

object Formatters {
    private val dateMedium: DateTimeFormatter =
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
    private val timeShort: DateTimeFormatter =
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
    private val dateTime: DateTimeFormatter =
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)

    fun dateTime(instant: Instant, zone: ZoneId = ZoneId.systemDefault()): String =
        dateTime.withZone(zone).format(instant)

    fun date(instant: Instant, zone: ZoneId = ZoneId.systemDefault()): String =
        dateMedium.withZone(zone).format(instant)

    fun time(instant: Instant, zone: ZoneId = ZoneId.systemDefault()): String =
        timeShort.withZone(zone).format(instant)

    private val monthDay: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d")
    private val monthDayYear: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

    /** Design polish spec date: `MMM d`, plus `, yyyy` only when it is not the current year. */
    fun shortDate(instant: Instant, now: Instant, zone: ZoneId = ZoneId.systemDefault()): String {
        val date = instant.atZone(zone)
        val sameYear = date.year == now.atZone(zone).year
        return (if (sameYear) monthDay else monthDayYear).format(date)
    }

    /**
     * Next shot date and time, set large on Home. The spaces inside each part don't break, so a
     * narrow screen or large text wraps only after the dot.
     */
    fun heroDateTime(instant: Instant, now: Instant, zone: ZoneId = ZoneId.systemDefault()): String {
        val date = shortDate(instant, now, zone).replace(' ', NBSP)
        val clock = time(instant, zone).replace(' ', NBSP)
        return "$date$NBSP\u00b7 $clock"
    }

    private const val NBSP = '\u00a0'

    fun monthTitle(yearMonth: java.time.YearMonth, locale: Locale = Locale.getDefault()): String {
        val month = yearMonth.month.getDisplayName(TextStyle.FULL, locale)
        return "$month ${yearMonth.year}"
    }
}
