package com.deeeelay.injectiontracker.ui.screens.logdone

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deeeelay.injectiontracker.data.repo.TrackerRepository
import com.deeeelay.injectiontracker.domain.InjectionLog
import com.deeeelay.injectiontracker.domain.InjectionSite
import com.deeeelay.injectiontracker.ui.components.combineLocalDateTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** A change waiting for the user to confirm it, with the next shot before and after. */
data class PendingChange(val delete: Boolean, val from: Instant, val to: Instant)

data class EditLogState(
    /** Null until the entry has loaded. */
    val form: LogDoneState? = null,
    val pending: PendingChange? = null,
    val finished: Boolean = false,
)

/** The date and time fields' starting values for a saved log (the fields stop at minutes). */
fun editFields(loggedAt: Instant, zone: ZoneId): Pair<LocalDate, LocalTime> {
    val local = loggedAt.atZone(zone)
    return local.toLocalDate() to local.toLocalTime().truncatedTo(ChronoUnit.MINUTES)
}

/**
 * [original] with the form's values. Untouched date and time keep the exact saved instant, so
 * fixing only the site never counts as moving the shot.
 */
fun editedLog(
    original: InjectionLog,
    date: LocalDate,
    time: LocalTime,
    site: InjectionSite,
    zone: ZoneId,
): InjectionLog {
    val untouched = editFields(original.loggedAt, zone) == (date to time)
    return original.copy(
        loggedAt = if (untouched) original.loggedAt else combineLocalDateTime(date, time, zone),
        site = site,
    )
}

class EditLogViewModel(
    private val repository: TrackerRepository,
    private val now: () -> Instant = Instant::now,
    private val zone: ZoneId = ZoneId.systemDefault(),
) : ViewModel() {
    private val _state = MutableStateFlow(EditLogState())
    val state: StateFlow<EditLogState> = _state.asStateFlow()
    private var original: InjectionLog? = null

    /** Safe to call again after a configuration change: the form is only filled once. */
    fun load(id: String) {
        if (original != null) return
        viewModelScope.launch {
            val log = repository.snapshot.first().logs.find { it.id == id }
            if (log?.site == null) {
                _state.update { it.copy(finished = true) }
                return@launch
            }
            original = log
            val (date, time) = editFields(log.loggedAt, zone)
            _state.update { it.copy(form = LogDoneState(date = date, time = time, site = log.site)) }
        }
    }

    fun today(): LocalDate = now().atZone(zone).toLocalDate()

    fun updateDate(value: LocalDate) = updateForm { checkFuture(it.copy(date = value)) }
    fun updateTime(value: LocalTime) = updateForm { checkFuture(it.copy(time = value)) }
    fun selectSite(site: InjectionSite) = updateForm { it.copy(site = site) }
    fun clearSaveFailed() = updateForm { it.copy(saveFailed = false) }
    fun dismissPending() = _state.update { it.copy(pending = null) }

    /** Saves straight away, unless the change would move the next shot: then ask first. */
    fun requestSave() {
        val edited = edited() ?: return
        viewModelScope.launch {
            val change = change(delete = false, add = edited) ?: return@launch
            if (change.from == change.to) commit(delete = false)
            else _state.update { it.copy(pending = change) }
        }
    }

    fun requestDelete() {
        if (original == null) return
        viewModelScope.launch {
            val change = change(delete = true, add = null) ?: return@launch
            _state.update { it.copy(pending = change) }
        }
    }

    fun confirmPending() {
        val pending = _state.value.pending ?: return
        _state.update { it.copy(pending = null) }
        commit(pending.delete)
    }

    private suspend fun change(delete: Boolean, add: InjectionLog?): PendingChange? {
        val id = original?.id ?: return null
        val snapshot = repository.snapshot.first()
        val from = snapshot.regimen?.nextInjectionAt ?: return null
        val to = snapshot.nextAfterChange(removeId = id, add = add) ?: return null
        return PendingChange(delete, from, to)
    }

    private fun edited(): InjectionLog? {
        val source = original ?: return null
        val form = _state.value.form?.let(::checkFuture) ?: return null
        updateForm { form }
        val site = form.site ?: return null
        return if (form.canSave) editedLog(source, form.date, form.time, site, zone) else null
    }

    private fun commit(delete: Boolean) {
        val source = original ?: return
        val edited = if (delete) null else edited() ?: return
        updateForm { it.copy(saving = true) }
        viewModelScope.launch {
            try {
                if (edited == null) repository.deleteLog(source.id) else repository.updateLog(edited)
                _state.update { it.copy(finished = true) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                updateForm { it.copy(saving = false, saveFailed = true) }
            }
        }
    }

    private fun checkFuture(form: LogDoneState): LogDoneState =
        form.copy(inFuture = combineLocalDateTime(form.date, form.time, zone).isAfter(now()))

    private fun updateForm(change: (LogDoneState) -> LogDoneState) =
        _state.update { state -> state.copy(form = state.form?.let(change)) }
}
