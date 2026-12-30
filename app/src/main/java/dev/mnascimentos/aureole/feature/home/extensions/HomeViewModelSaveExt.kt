package dev.mnascimentos.aureole.feature.home.extensions

import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.save.SaveAttempt
import dev.mnascimentos.aureole.core.save.saveOrOfferRetry
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import kotlinx.coroutines.Job

/**
 * Writes with [write] and, only once it worked, runs [onSaved]. A refused write never closes the launcher: [onFailed]
 * puts the screen back to what is saved and the home shows [message] with "Try again", which repeats the same write.
 */
fun HomeViewModel.saveOrOfferRetry(
    place: String,
    message: TextResource = TextResource.fromResId(R.string.home_save_changes_failed),
    onFailed: suspend () -> Unit = {},
    onSaved: suspend () -> Unit = {},
    write: suspend () -> Unit,
): Job = viewModelScope.saveOrOfferRetry(SaveAttempt(place, write, onSaved, onFailed), telemetry) { retry ->
    offerSaveRetry(message, retry)
}

/**
 * Shows [message] with "Try again". Unlike an undo it shows during the onboarding too: what the person did is not
 * saved, and only the retry keeps it.
 */
private fun HomeViewModel.offerSaveRetry(message: TextResource, retry: () -> Unit) {
    undoController.show(message, actionLabel = TextResource.fromResId(R.string.home_save_retry), undo = retry)
    syncUndoState()
}
