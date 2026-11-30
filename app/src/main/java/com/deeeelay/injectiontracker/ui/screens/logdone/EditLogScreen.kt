package com.deeeelay.injectiontracker.ui.screens.logdone

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deeeelay.injectiontracker.R
import com.deeeelay.injectiontracker.ui.components.ConfirmSheet
import com.deeeelay.injectiontracker.ui.components.SaveFailedSnackbarHost
import com.deeeelay.injectiontracker.ui.components.scheduleChangeText

/** A saved shot, opened from the calendar to be corrected or deleted. */
@Composable
fun EditLogScreen(viewModel: EditLogViewModel, logId: String, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(logId) { viewModel.load(logId) }
    LaunchedEffect(state.finished) {
        if (state.finished) onBack()
    }
    val form = state.form ?: return
    LogDoneContent(
        state = form,
        onBack = onBack,
        onDateChange = viewModel::updateDate,
        onTimeChange = viewModel::updateTime,
        onSiteSelected = viewModel::selectSite,
        onSave = viewModel::requestSave,
        maxDate = viewModel.today(),
        snackbarHost = { SaveFailedSnackbarHost(form.saveFailed, onShown = viewModel::clearSaveFailed) },
        title = stringResource(R.string.edit_log_title),
        saveLabel = stringResource(R.string.action_save_changes),
        actions = {
            IconButton(onClick = viewModel::requestDelete, enabled = !form.saving) {
                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete_entry))
            }
        },
    )
    state.pending?.let { pending ->
        ConfirmSheet(
            title = stringResource(
                if (pending.delete) R.string.delete_entry_title else R.string.save_edit_title,
            ),
            body = if (pending.delete) stringResource(R.string.delete_entry_body) else null,
            scheduleLine = scheduleChangeText(pending.from, pending.to),
            confirmLabel = stringResource(
                if (pending.delete) R.string.action_delete_entry else R.string.action_save_changes,
            ),
            onConfirm = viewModel::confirmPending,
            onCancel = viewModel::dismissPending,
        )
    }
}
