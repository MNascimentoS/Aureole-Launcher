package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.HomeViewModel

/**
 * Offers a 4 s "Undo" for an action that already happened; a new offer replaces the previous one. The onboarding
 * is busy teaching the user, so no offer shows until it is over. [actionLabel] names the button when it is not an
 * undo ("Try again", hub-widgets RF-23).
 */
fun HomeViewModel.showUndo(message: TextResource, actionLabel: TextResource? = null, undo: () -> Unit) {
    if (uiState.value.onboarding.stage != OnboardingStage.COMPLETED) return
    undoController.show(message, actionLabel, undo)
    syncUndoState()
}

/** Tells the user something in the snackbar, for 4 s and with no button; it shows during the onboarding too. */
fun HomeViewModel.showNotice(message: TextResource) {
    undoController.showNotice(message)
    syncUndoState()
}

fun HomeViewModel.onUndo() {
    undoController.undo()
    syncUndoState()
}

fun HomeViewModel.onUndoExpired(id: Long) {
    undoController.expire(id)
    syncUndoState()
}
