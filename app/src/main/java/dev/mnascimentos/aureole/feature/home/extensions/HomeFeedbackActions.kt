package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import kotlinx.coroutines.Job

// The snackbar actions of the home, passed on to `HomeFeedback`.

/**
 * Offers a 4 s "Undo" for an action that already happened; a new offer replaces the previous one. No offer shows
 * during the onboarding. [actionLabel] names the button when it is not an undo ("Try again").
 */
fun HomeViewModel.showUndo(
    message: TextResource,
    actionLabel: TextResource? = null,
    onDiscard: (() -> Unit)? = null,
    undo: () -> Unit
) = feedback.showUndo(message, actionLabel, onDiscard, undo)

/** Tells the user something in the snackbar, for 4 s and with no button; it shows during the onboarding too. */
fun HomeViewModel.showNotice(message: TextResource) = feedback.showNotice(message)

fun HomeViewModel.onUndo() = feedback.onUndo()

fun HomeViewModel.onUndoExpired(id: Long) = feedback.onUndoExpired(id)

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
): Job = feedback.saveOrOfferRetry(place, message, onFailed, onSaved, write)
