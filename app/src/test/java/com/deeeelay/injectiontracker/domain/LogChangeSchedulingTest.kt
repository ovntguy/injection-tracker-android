package com.deeeelay.injectiontracker.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.Duration
import java.time.Instant

/** The schedule after logs are added, edited or deleted. */
class LogChangeSchedulingTest {
    private val every = Frequency.EVERY_OTHER_WEEK
    private val start = Instant.parse("2026-11-01T12:00:00Z")
    private val nov7 = Instant.parse("2026-11-07T12:00:00Z")
    private val nov21 = Instant.parse("2026-11-21T12:00:00Z")
    private val dec5 = Instant.parse("2026-12-05T12:00:00Z")

    private fun done(id: String, at: Instant) =
        InjectionLog(id, LogType.DONE, at, InjectionSite.RIGHT_UPPER_THIGH_MID)

    private fun snapshot(next: Instant, vararg logs: InjectionLog) = TrackerSnapshot(
        setupComplete = true,
        regimen = Regimen("Examplimab", "25mg", every, start, next),
        logs = logs.toList(),
        dayBeforeEnabled = true,
        atTimeEnabled = true,
    )

    @Test
    fun addingAnOlderShotAfterANewerOneDoesNotMoveTheNextShot() {
        val next = snapshot(dec5, done("new", nov21)).nextAfterChange(add = done("old", nov7))
        assertThat(next).isEqualTo(dec5)
    }

    @Test
    fun addingANewerShotCountsFromIt() {
        val next = snapshot(nov21, done("old", nov7)).nextAfterChange(add = done("new", nov21))
        assertThat(next).isEqualTo(dec5)
    }

    @Test
    fun aLaterChosenSlotSurvivesAnOlderEntryAndASiteFix() {
        val slot = dec5.plus(Duration.ofDays(2))
        val saved = snapshot(slot, done("new", nov21))
        assertThat(saved.nextAfterChange(add = done("old", nov7))).isEqualTo(slot)
        val moved = done("new", nov21).copy(site = InjectionSite.LEFT_UPPER_THIGH_MID)
        assertThat(saved.nextAfterChange(removeId = "new", add = moved)).isEqualTo(slot)
    }

    @Test
    fun deletingTheNewestEntryGoesBackToTheOneBefore() {
        val miss = InjectionLog("miss", LogType.MISSED, nov21, null)
        val next = snapshot(dec5, done("old", nov7), miss).nextAfterChange(removeId = "miss")
        assertThat(next).isEqualTo(nov21)
    }

    @Test
    fun deletingAnOlderEntryKeepsTheSchedule() {
        val next = snapshot(dec5, done("old", nov7), done("new", nov21)).nextAfterChange(removeId = "old")
        assertThat(next).isEqualTo(dec5)
    }

    @Test
    fun deletingTheOnlyEntryGoesBackToTheStart() {
        assertThat(snapshot(dec5, done("only", nov21)).nextAfterChange(removeId = "only")).isEqualTo(start)
    }

    @Test
    fun editingTheNewestShotsTimeCountsFromTheNewTime() {
        val later = nov21.plus(Duration.ofDays(1))
        val next = snapshot(dec5, done("new", nov21)).nextAfterChange("new", done("new", later))
        assertThat(next).isEqualTo(dec5.plus(Duration.ofDays(1)))
    }

    @Test
    fun movingTheNewestShotBeforeAnotherCountsFromThatOne() {
        val early = Instant.parse("2026-11-02T12:00:00Z")
        val next = snapshot(dec5, done("old", nov7), done("new", nov21))
            .nextAfterChange("new", done("new", early))
        assertThat(next).isEqualTo(nov21)
    }

    @Test
    fun aSavedDateThatIsTooEarlyIsRepaired() {
        assertThat(Scheduling.notBeforeSpacing(nov21, nov21, every)).isEqualTo(dec5)
        assertThat(Scheduling.notBeforeSpacing(dec5, nov21, every)).isEqualTo(dec5)
        assertThat(Scheduling.notBeforeSpacing(nov7, null, every)).isEqualTo(nov7)
    }

    @Test
    fun missedIsOnlyAllowedOnceTheShotIsDue() {
        assertThat(Scheduling.canMarkMissed(nov21, nov21.minusSeconds(1))).isFalse()
        assertThat(Scheduling.canMarkMissed(nov21, nov21)).isTrue()
        assertThat(Scheduling.canMarkMissed(nov21, dec5)).isTrue()
    }
}
