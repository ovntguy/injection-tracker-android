package com.deeeelay.injectiontracker.data.repo

import com.deeeelay.injectiontracker.data.local.InjectionLogDao
import com.deeeelay.injectiontracker.data.local.toDomain
import com.deeeelay.injectiontracker.data.local.toEntity
import com.deeeelay.injectiontracker.data.prefs.TrackerPreferences
import com.deeeelay.injectiontracker.domain.Frequency
import com.deeeelay.injectiontracker.domain.InjectionLog
import com.deeeelay.injectiontracker.domain.InjectionSite
import com.deeeelay.injectiontracker.domain.LogType
import com.deeeelay.injectiontracker.domain.Regimen
import com.deeeelay.injectiontracker.domain.Scheduling
import com.deeeelay.injectiontracker.domain.TrackerSnapshot
import com.deeeelay.injectiontracker.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

class TrackerRepository(
    private val logDao: InjectionLogDao,
    private val prefs: TrackerPreferences,
    private val scheduler: ReminderScheduler,
    private val idFactory: () -> String = { UUID.randomUUID().toString() },
    private val now: () -> Instant = { Instant.now() },
) {
    /** One log change at a time, so the schedule is always computed from a settled log table. */
    private val logChanges = Mutex()

    val snapshot: Flow<TrackerSnapshot> = combine(prefs.snapshot, logDao.observeAll()) { pref, logs ->
        TrackerSnapshot(
            setupComplete = pref.setupComplete,
            regimen = pref.regimen,
            logs = logs.mapNotNull { it.toDomain() },
            dayBeforeEnabled = pref.dayBeforeEnabled,
            atTimeEnabled = pref.atTimeEnabled,
        )
    }

    suspend fun saveSetup(
        medicineName: String,
        dosage: String,
        frequency: Frequency,
        startDateTime: Instant,
    ) {
        val regimen = Regimen(
            medicineName = medicineName.trim(),
            dosage = dosage.trim(),
            frequency = frequency,
            startDateTime = startDateTime,
            nextInjectionAt = startDateTime,
        )
        prefs.saveSetup(regimen)
        scheduler.reschedule(regimen.nextInjectionAt, dayBefore = true, atTime = true)
    }

    suspend fun logDone(loggedAt: Instant, site: InjectionSite) = logChanges.withLock {
        if (prefs.current().regimen == null) return@withLock
        val log = InjectionLog(
            id = idFactory(),
            type = LogType.DONE,
            loggedAt = loggedAt.truncatedTo(ChronoUnit.MILLIS),
            site = site,
        )
        changeLogs { logDao.insert(log.toEntity()) }
    }

    /** Returns false, and logs nothing, if the next shot isn't due yet. */
    suspend fun logMissed(loggedAt: Instant = now()): Boolean = logChanges.withLock {
        val current = prefs.current().regimen ?: return@withLock false
        if (!Scheduling.canMarkMissed(current.nextInjectionAt, loggedAt)) return@withLock false
        val log = InjectionLog(
            id = idFactory(),
            type = LogType.MISSED,
            loggedAt = loggedAt.truncatedTo(ChronoUnit.MILLIS),
            site = null,
        )
        changeLogs { logDao.insert(log.toEntity()) }
        true
    }

    /** Replaces the saved log that has [log]'s id. */
    suspend fun updateLog(log: InjectionLog) = logChanges.withLock {
        changeLogs { logDao.insert(log.toEntity()) }
    }

    suspend fun deleteLog(id: String) = logChanges.withLock {
        changeLogs { logDao.delete(id) }
    }

    /** Applies [write] to the log table, then updates the schedule and reminders to match. */
    private suspend fun changeLogs(write: suspend () -> Unit) {
        val regimen = prefs.current().regimen ?: return
        val newestBefore = newestLogAt()
        write()
        val next = Scheduling.nextAfterLogChange(
            currentNext = regimen.nextInjectionAt,
            newestBefore = newestBefore,
            newestAfter = newestLogAt(),
            startDateTime = regimen.startDateTime,
            frequency = regimen.frequency,
        )
        prefs.updateNextInjectionAt(next)
        val flags = prefs.current()
        scheduler.reschedule(next, flags.dayBeforeEnabled, flags.atTimeEnabled)
    }

    private suspend fun newestLogAt(): Instant? =
        logDao.getAll().mapNotNull { it.toDomain() }.maxOfOrNull { it.loggedAt }

    suspend fun updateRegimen(
        medicineName: String,
        dosage: String,
        frequency: Frequency,
        startDateTime: Instant,
    ) {
        val current = prefs.current()
        val old = current.regimen ?: return
        val lastLogAt = newestLogAt()
        val anchorChanged = startDateTime != old.startDateTime
        val next = if (anchorChanged || frequency != old.frequency) {
            Scheduling.nextAfterRegimenEdit(startDateTime, lastLogAt, frequency, anchorChanged)
        } else {
            old.nextInjectionAt
        }
        prefs.updateRegimen(
            old.copy(
                medicineName = medicineName.trim(),
                dosage = dosage.trim(),
                frequency = frequency,
                startDateTime = startDateTime,
                nextInjectionAt = next,
            ),
        )
        val flags = prefs.current()
        scheduler.reschedule(next, flags.dayBeforeEnabled, flags.atTimeEnabled)
    }

    suspend fun setDayBeforeEnabled(enabled: Boolean) {
        prefs.setDayBeforeEnabled(enabled)
        val current = prefs.current()
        scheduler.reschedule(current.regimen?.nextInjectionAt, enabled, current.atTimeEnabled)
    }

    suspend fun setAtTimeEnabled(enabled: Boolean) {
        prefs.setAtTimeEnabled(enabled)
        val current = prefs.current()
        scheduler.reschedule(current.regimen?.nextInjectionAt, current.dayBeforeEnabled, enabled)
    }

    /**
     * Re-sets reminders at app start and after a reboot. Also repairs a next shot saved less than
     * one interval after the newest log, which versions up to 1.3 did after a backdated entry.
     */
    suspend fun rescheduleFromStorage() = logChanges.withLock {
        val current = prefs.current()
        val next = current.regimen?.let { regimen ->
            val spaced = Scheduling.notBeforeSpacing(regimen.nextInjectionAt, newestLogAt(), regimen.frequency)
            if (spaced != regimen.nextInjectionAt) prefs.updateNextInjectionAt(spaced)
            spaced
        }
        scheduler.reschedule(next, current.dayBeforeEnabled, current.atTimeEnabled)
    }
}
