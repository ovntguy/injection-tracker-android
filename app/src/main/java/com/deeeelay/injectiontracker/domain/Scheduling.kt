package com.deeeelay.injectiontracker.domain

import java.time.Duration
import java.time.Instant

object Scheduling {
    fun interval(frequency: Frequency): Duration =
        Duration.ofDays(frequency.intervalDays)

    /** After a done or missed log, next due is the terminal log timestamp plus the interval. */
    fun nextAfterTerminalLog(loggedAt: Instant, frequency: Frequency): Instant =
        loggedAt.plus(interval(frequency))

    /**
     * Upcoming after logs are added, edited or deleted. Only the newest log (done or missed) drives
     * the schedule, so adding or fixing an older entry never makes a dose due sooner.
     *
     * - No logs left: back to the regimen's start date/time.
     * - The newest log's time is unchanged: keep [currentNext], and never closer than one interval.
     * - The newest log's time changed: that time plus the interval.
     */
    fun nextAfterLogChange(
        currentNext: Instant,
        newestBefore: Instant?,
        newestAfter: Instant?,
        startDateTime: Instant,
        frequency: Frequency,
    ): Instant {
        if (newestAfter == null) return if (newestBefore == null) currentNext else startDateTime
        if (newestAfter == newestBefore) return notBeforeSpacing(currentNext, newestAfter, frequency)
        return nextAfterTerminalLog(newestAfter, frequency)
    }

    /** [next], moved later if it is less than one interval after the newest log. */
    fun notBeforeSpacing(next: Instant, newestLogAt: Instant?, frequency: Frequency): Instant {
        if (newestLogAt == null) return next
        val earliest = nextAfterTerminalLog(newestLogAt, frequency)
        return if (next.isBefore(earliest)) earliest else next
    }

    /** A shot can only be marked missed once it is due. */
    fun canMarkMissed(nextInjectionAt: Instant, now: Instant): Boolean =
        !now.isBefore(nextInjectionAt)

    /**
     * Upcoming after a frequency or anchor (start date/time) edit. Past logs are not rewritten.
     *
     * - No terminal log yet: upcoming is the (possibly new) start date/time.
     * - Anchor changed: upcoming is the first slot on the new anchor's cadence
     *   (start + k × interval, k ≥ 0) that is at least one full interval after the last log.
     *   The prescribed interval counts from the actual injection, so a dose is never due sooner.
     * - Only the frequency changed: upcoming is last log + the new interval.
     */
    fun nextAfterRegimenEdit(
        startDateTime: Instant,
        lastTerminalLogAt: Instant?,
        frequency: Frequency,
        anchorChanged: Boolean = false,
    ): Instant {
        if (lastTerminalLogAt == null) return startDateTime
        val step = interval(frequency)
        val earliest = lastTerminalLogAt.plus(step)
        if (!anchorChanged) return earliest
        if (!startDateTime.isBefore(earliest)) return startDateTime
        val gapMillis = Duration.between(startDateTime, earliest).toMillis()
        val periods = (gapMillis + step.toMillis() - 1) / step.toMillis()
        return startDateTime.plus(step.multipliedBy(periods))
    }

    fun dayBeforeReminderAt(nextInjectionAt: Instant): Instant =
        nextInjectionAt.minus(Duration.ofHours(24))

    fun isOverdue(nextInjectionAt: Instant, now: Instant): Boolean =
        nextInjectionAt.isBefore(now)
}
