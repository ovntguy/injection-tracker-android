package com.deeeelay.injectiontracker.ui.snapshots

import androidx.compose.material3.Surface
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.NightMode
import com.deeeelay.injectiontracker.domain.BodySide
import com.deeeelay.injectiontracker.domain.InjectionSite
import com.deeeelay.injectiontracker.ui.screens.logdone.LogDoneContent
import com.deeeelay.injectiontracker.ui.screens.logdone.LogDoneState
import com.deeeelay.injectiontracker.ui.theme.InjectionTrackerTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/** The enlarged thigh, on a typical and a small screen. */
abstract class ThighZoomShots(device: DeviceConfig, private val size: String, private val night: Boolean) {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = device.copy(nightMode = if (night) NightMode.NIGHT else NightMode.NOTNIGHT),
        maxPercentDifference = 0.0,
    )

    private val zone: ZoneId = ZoneId.of("America/Chicago")
    private val mode get() = if (night) "dark" else "light"

    private fun shot(name: String, side: BodySide, picked: InjectionSite?, last: InjectionSite) =
        paparazzi.snapshot(name = "thigh_${size}_${name}_$mode") {
            InjectionTrackerTheme {
                Surface {
                    LogDoneContent(
                        LogDoneState(
                            date = LocalDate.of(2026, 11, 14),
                            time = LocalTime.of(9, 8),
                            site = picked,
                            lastSite = last,
                            lastSiteAt = ZonedDateTime.of(2026, 11, 7, 17, 50, 0, 0, zone).toInstant(),
                        ),
                        {}, {}, {}, {}, {}, zone = zone, initialThigh = side,
                    )
                }
            }
        }

    @Test
    fun rightPicked() = shot(
        "right_picked", BodySide.RIGHT,
        InjectionSite.RIGHT_THIGH_ROW3_MIDDLE, InjectionSite.RIGHT_THIGH_ROW1_INNER,
    )

    @Test
    fun leftBeforeTap() = shot("left_before_tap", BodySide.LEFT, null, InjectionSite.LEFT_THIGH_ROW4_OUTER)
}

@RunWith(Parameterized::class)
class ThighZoomSnapshotTest(night: Boolean) : ThighZoomShots(DeviceConfig.PIXEL_5, "typical", night) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun modes() = listOf(false, true)
    }
}

@RunWith(Parameterized::class)
class ThighZoomSmallScreenSnapshotTest(night: Boolean) : ThighZoomShots(DeviceConfig.NEXUS_5, "small", night) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun modes() = listOf(false, true)
    }
}
