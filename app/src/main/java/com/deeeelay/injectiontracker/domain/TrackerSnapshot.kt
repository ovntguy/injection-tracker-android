package com.deeeelay.injectiontracker.domain

import java.time.Instant

data class TrackerSnapshot(
    val setupComplete: Boolean,
    val regimen: Regimen?,
    val logs: List<InjectionLog>,
    val dayBeforeEnabled: Boolean,
    val atTimeEnabled: Boolean,
) {
    /** Latest done log with a site; missed logs never count (Home last-site label and marker). */
    val lastDoneLog: InjectionLog?
        get() = logs
            .filter { it.type == LogType.DONE && it.site != null }
            .maxByOrNull { it.loggedAt }

    val lastDoneSite: InjectionSite?
        get() = lastDoneLog?.site

    val lastTerminalLogAt
        get() = logs.maxByOrNull { it.loggedAt }?.loggedAt

    /**
     * The next shot if the log with [removeId] were removed and [add] added (an edit does both).
     * Null without a regimen. Used to preview a change before it is saved.
     */
    fun nextAfterChange(removeId: String? = null, add: InjectionLog? = null): Instant? {
        val current = regimen ?: return null
        val after = logs.filterNot { it.id == removeId } + listOfNotNull(add)
        return Scheduling.nextAfterLogChange(
            currentNext = current.nextInjectionAt,
            newestBefore = lastTerminalLogAt,
            newestAfter = after.maxOfOrNull { it.loggedAt },
            startDateTime = current.startDateTime,
            frequency = current.frequency,
        )
    }
}
