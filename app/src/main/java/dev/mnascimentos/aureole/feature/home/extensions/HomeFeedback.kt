package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.save.SaveAttempt
import dev.mnascimentos.aureole.core.save.saveOrOfferRetry
import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger
import dev.mnascimentos.aureole.core.undo.UndoController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job

/**
 * The snackbar of the home: the 4 s "Undo" offers, the notices and the "Try again" of a refused write. It keeps
 * the offer of [controller] in the main area of [holder], reports refused writes to [telemetry] and runs the
 * writes in [scope].
 */
class HomeFeedback(
    private val holder: HomeAreasHolder,
    private val controller: UndoController,
    private val telemetry: TelemetryLogger,
    private val scope: CoroutineScope,
) : HomeUndoOffers, HomeSaves {

    /**
     * Offers a 4 s "Undo" for an action that already happened; a new offer replaces the previous one. The onboarding
     * is busy teaching the user, so no offer shows until it is over. [actionLabel] names the button when it is not
     * an undo ("Try again").
     */
    fun showUndo(
        message: TextResource,
        actionLabel: TextResource? = null,
        onDiscard: (() -> Unit)? = null,
        undo: () -> Unit
    ) {
        if (holder.mainState.value.onboarding.stage != OnboardingStage.COMPLETED) {
            // No offer during the onboarding: the change is final at once.
            onDiscard?.invoke()
            return
        }
        controller.show(message, actionLabel, onDiscard, undo)
        syncUndoState()
    }

    override fun offerUndo(message: TextResource, onDiscard: (() -> Unit)?, undo: () -> Unit) =
        showUndo(message, onDiscard = onDiscard, undo = undo)

    /**
     * Offers a 4 s "Undo" that belongs to the onboarding itself (a ready-made layout just applied): unlike
     * [showUndo], it shows while the tour runs.
     */
    fun showUndoDuringOnboarding(message: TextResource, undo: () -> Unit) {
        controller.show(message) { undo() }
        syncUndoState()
    }

    /** Tells the user something in the snackbar, for 4 s and with no button; it shows during the onboarding too. */
    fun showNotice(message: TextResource) {
        controller.showNotice(message)
        syncUndoState()
    }

    /** Runs the pending undo. */
    fun onUndo() {
        controller.undo()
        syncUndoState()
    }

    /** The offer [id] timed out or was dismissed. */
    fun onUndoExpired(id: Long) {
        controller.expire(id)
        syncUndoState()
    }

    override fun saveOrOfferRetry(
        place: String,
        message: TextResource,
        onFailed: suspend () -> Unit,
        onSaved: suspend () -> Unit,
        write: suspend () -> Unit,
    ): Job = scope.saveOrOfferRetry(SaveAttempt(place, write, onSaved, onFailed), telemetry) { retry ->
        offerSaveRetry(message, retry)
    }

    /** Publishes the controller's current offer (or none) to the main area. */
    fun syncUndoState() {
        holder.updateRaw { it.copy(main = it.main.copy(undoSnackbar = controller.state.value)) }
    }

    /**
     * Shows [message] with "Try again". Unlike an undo it shows during the onboarding too: what the person did is not
     * saved, and only the retry keeps it.
     */
    private fun offerSaveRetry(message: TextResource, retry: () -> Unit) {
        controller.show(message, actionLabel = TextResource.fromResId(R.string.home_save_retry), undo = retry)
        syncUndoState()
    }
}
