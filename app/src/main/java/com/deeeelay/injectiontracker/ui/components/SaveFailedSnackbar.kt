package com.deeeelay.injectiontracker.ui.components

import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.deeeelay.injectiontracker.R
import kotlinx.coroutines.launch

/** Tells the user a save didn't go through, so a tap on Save never fails silently. */
@Composable
fun SaveFailedSnackbarHost(failed: Boolean, onShown: () -> Unit) {
    val hostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val message = stringResource(R.string.error_save_failed)
    LaunchedEffect(failed) {
        if (failed) {
            // Shown from the screen's scope: onShown() changes the effect key, which would
            // otherwise cancel the snackbar right away.
            scope.launch {
                hostState.currentSnackbarData?.dismiss()
                hostState.showSnackbar(message = message, duration = SnackbarDuration.Long)
            }
            onShown()
        }
    }
    // The forms can fail while the keyboard is open; keep the message above it.
    SnackbarHost(hostState, modifier = Modifier.imePadding())
}
