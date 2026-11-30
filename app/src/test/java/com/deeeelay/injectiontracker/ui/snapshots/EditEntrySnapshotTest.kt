package com.deeeelay.injectiontracker.ui.snapshots

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.NightMode
import com.deeeelay.injectiontracker.domain.InjectionSite
import com.deeeelay.injectiontracker.ui.components.ConfirmSheetContent
import com.deeeelay.injectiontracker.ui.components.scheduleChangeText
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

/** Correcting a saved shot: the edit screen, and the sheet shown before the schedule moves. */
@RunWith(Parameterized::class)
class EditEntrySnapshotTest(private val night: Boolean) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun modes() = listOf(false, true)

        private val zone: ZoneId = ZoneId.of("America/Chicago")
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.NEXUS_5.copy(
            nightMode = if (night) NightMode.NIGHT else NightMode.NOTNIGHT,
        ),
        maxPercentDifference = 0.0,
    )

    private val mode get() = if (night) "dark" else "light"

    @Test
    fun editScreen() = paparazzi.snapshot("edit_entry_$mode") {
        InjectionTrackerTheme {
            Surface {
                LogDoneContent(
                    LogDoneState(
                        date = LocalDate.of(2026, 11, 7),
                        time = LocalTime.of(17, 50),
                        site = InjectionSite.RIGHT_UPPER_THIGH_MID,
                    ),
                    {}, {}, {}, {}, {},
                    zone = zone,
                    title = "Edit entry",
                    saveLabel = "Save changes",
                    actions = {
                        IconButton(onClick = {}) { Icon(Icons.Filled.Delete, contentDescription = "Delete entry") }
                    },
                )
            }
        }
    }

    @Test
    fun deleteConfirmation() = paparazzi.snapshot("delete_entry_sheet_$mode") {
        InjectionTrackerTheme {
            Surface {
                val now = ZonedDateTime.of(2026, 11, 14, 10, 0, 0, 0, zone).toInstant()
                ConfirmSheetContent(
                    title = "Delete this entry?",
                    body = "This removes it from your history. You can’t undo this.",
                    scheduleLine = scheduleChangeText(
                        from = ZonedDateTime.of(2026, 11, 28, 9, 10, 0, 0, zone).toInstant(),
                        to = ZonedDateTime.of(2026, 11, 21, 17, 50, 0, 0, zone).toInstant(),
                        now = now,
                        zone = zone,
                    ),
                    confirmLabel = "Delete entry",
                    onConfirm = {},
                    onCancel = {},
                )
            }
        }
    }
}
