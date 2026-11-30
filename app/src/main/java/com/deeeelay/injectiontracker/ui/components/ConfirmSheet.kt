package com.deeeelay.injectiontracker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.deeeelay.injectiontracker.R
import java.time.Instant
import java.time.ZoneId

/** How a change affects the next shot, in words, so it is known before it is confirmed. */
@Composable
fun scheduleChangeText(
    from: Instant,
    to: Instant,
    now: Instant = Instant.now(),
    zone: ZoneId = ZoneId.systemDefault(),
): String =
    if (from == to) {
        stringResource(R.string.schedule_stays, Formatters.heroDateTime(from, now, zone))
    } else {
        stringResource(
            R.string.schedule_moves,
            Formatters.heroDateTime(from, now, zone),
            Formatters.heroDateTime(to, now, zone),
        )
    }

@Composable
fun ConfirmSheetContent(
    title: String,
    body: String?,
    scheduleLine: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        body?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        Text(scheduleLine, style = MaterialTheme.typography.titleMedium)
        Button(onClick = onConfirm, modifier = Modifier.fillMaxWidth()) { Text(confirmLabel) }
        TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_cancel))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmSheet(
    title: String,
    body: String?,
    scheduleLine: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onCancel,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        ConfirmSheetContent(title, body, scheduleLine, confirmLabel, onConfirm, onCancel)
    }
}
