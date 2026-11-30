package com.deeeelay.injectiontracker.ui

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

/** Reminders can show on a locked phone, so they must not name the medicine or the dose. */
class ReminderTextTest {
    private fun read(path: String): String =
        listOf("app/$path", path).map(::File).first { it.exists() }.readText()

    private val receiver =
        read("src/main/java/com/deeeelay/injectiontracker/notifications/ReminderReceiver.kt")
    private val strings = read("src/main/res/values/strings.xml")

    @Test
    fun receiverNeverReadsTheMedicineNameOrDose() {
        assertThat(receiver).doesNotContain("medicineName")
        assertThat(receiver).doesNotContain("dosage")
    }

    @Test
    fun reminderStringsHaveNoSlotForThem() {
        assertThat(strings).contains(
            "<string name=\"notif_day_before_text\">Your shot is due tomorrow at %1${'$'}s</string>",
        )
        assertThat(strings).contains("<string name=\"notif_at_time_text\">Your shot is due now</string>")
    }
}
