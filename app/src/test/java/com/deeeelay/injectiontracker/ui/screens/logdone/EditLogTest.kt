package com.deeeelay.injectiontracker.ui.screens.logdone

import com.deeeelay.injectiontracker.domain.InjectionLog
import com.deeeelay.injectiontracker.domain.InjectionSite
import com.deeeelay.injectiontracker.domain.LogType
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

class EditLogTest {
    private val zone = ZoneId.of("America/Chicago")
    private val saved = Instant.parse("2026-11-21T18:00:42.500Z")
    private val log = InjectionLog("a", LogType.DONE, saved, InjectionSite.RIGHT_UPPER_THIGH_MID)

    @Test
    fun fixingOnlyTheSiteKeepsTheExactSavedTime() {
        val (date, time) = editFields(saved, zone)
        val edited = editedLog(log, date, time, InjectionSite.LEFT_UPPER_THIGH_MID, zone)
        assertThat(edited.loggedAt).isEqualTo(saved)
        assertThat(edited.site).isEqualTo(InjectionSite.LEFT_UPPER_THIGH_MID)
        assertThat(edited.id).isEqualTo("a")
    }

    @Test
    fun changingTheDateMovesTheShot() {
        val (date, time) = editFields(saved, zone)
        val edited = editedLog(log, date.minusDays(1), time, InjectionSite.RIGHT_UPPER_THIGH_MID, zone)
        assertThat(edited.loggedAt)
            .isEqualTo(Instant.parse("2026-11-20T18:00:00Z"))
        assertThat(Duration.between(edited.loggedAt, saved).toDays()).isEqualTo(1)
    }
}
