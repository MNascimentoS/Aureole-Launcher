package dev.mnascimentos.aureole.feature.recovery.model

/** The error screen shown when neither the migration nor the restore from the copy worked. */
data class RecoveryUiState(
    /** True while "Try again" or "Start fresh" is working; the buttons are off. */
    val isBusy: Boolean = false
)

/** What the error screen can ask for. */
data class RecoveryActions(
    val onTryAgain: () -> Unit,
    val onStartFresh: () -> Unit
)
