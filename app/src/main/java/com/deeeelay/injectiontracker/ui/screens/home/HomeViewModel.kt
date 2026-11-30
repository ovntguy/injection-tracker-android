package com.deeeelay.injectiontracker.ui.screens.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deeeelay.injectiontracker.data.repo.TrackerRepository
import com.deeeelay.injectiontracker.domain.Frequency
import com.deeeelay.injectiontracker.domain.InjectionSite
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant

data class HomeUiState(
    val loading: Boolean = true,
    val medicineName: String = "",
    val dosage: String = "",
    val frequency: Frequency = Frequency.EVERY_WEEK,
    val nextInjectionAt: Instant? = null,
    val lastSite: InjectionSite? = null,
    /** When [lastSite] was logged (last done log, never a miss). */
    val lastSiteAt: Instant? = null,
)

enum class MissedResult { Saved, Failed }

private const val TAG = "HomeViewModel"

class HomeViewModel(
    private val repository: TrackerRepository,
) : ViewModel() {
    val state: StateFlow<HomeUiState> = repository.snapshot
        .map { snap ->
            val regimen = snap.regimen
            HomeUiState(
                loading = false,
                medicineName = regimen?.medicineName.orEmpty(),
                dosage = regimen?.dosage.orEmpty(),
                frequency = regimen?.frequency ?: Frequency.EVERY_WEEK,
                nextInjectionAt = regimen?.nextInjectionAt,
                lastSite = snap.lastDoneSite,
                lastSiteAt = snap.lastDoneLog?.loggedAt,
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    private var missedJob: Job? = null
    private val _missedResult = MutableStateFlow<MissedResult?>(null)
    /** Set once a mark-as-missed has actually finished, so success is never announced early. */
    val missedResult: StateFlow<MissedResult?> = _missedResult.asStateFlow()

    fun clearMissedResult() {
        _missedResult.value = null
    }

    /** Returns false (and logs nothing) while a previous mark is still being saved. */
    fun logMissed(): Boolean {
        if (missedJob?.isActive == true) return false
        missedJob = viewModelScope.launch {
            try {
                if (repository.logMissed()) _missedResult.value = MissedResult.Saved
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e(TAG, "Mark missed failed", e)
                _missedResult.value = MissedResult.Failed
            }
        }
        return true
    }
}
