package dev.mnascimentos.aureole.feature.recovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.core.data.backup.DatabaseRecovery
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryState
import dev.mnascimentos.aureole.feature.recovery.model.RecoveryUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Drives the error screen and the "restored" notice from the recovery state of the home database. */
class RecoveryViewModel(
    private val recovery: DatabaseRecovery,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    val recoveryState: StateFlow<DatabaseRecoveryState> get() = recovery.state

    private val _uiState = MutableStateFlow(RecoveryUiState())
    val uiState: StateFlow<RecoveryUiState> = _uiState.asStateFlow()

    /** "Try again": repeats the restore from the copy; the copy is never deleted. */
    fun onTryAgain() = run { recovery.retry() }

    /** "Start fresh": keeps the empty database; the copy stays on disk. */
    fun onStartFresh() = run { recovery.startFresh() }

    /** The home showed the "restored" notice. */
    fun onRestoredNoticeShown() = recovery.acknowledgeRestored()

    private fun run(work: () -> Unit) {
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            try {
                withContext(ioDispatcher) { work() }
            } finally {
                _uiState.update { it.copy(isBusy = false) }
            }
        }
    }
}
