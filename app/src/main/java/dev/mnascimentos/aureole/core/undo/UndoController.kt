package dev.mnascimentos.aureole.core.undo

import dev.mnascimentos.aureole.composable.undo.model.UndoSnackbarState
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Holds at most one pending undo. Pure Kotlin: the timer lives in the UI, which calls [expire].
 * A new [show] replaces the previous offer, which stays applied with no way back.
 */
class UndoController {
    private val _state = MutableStateFlow<UndoSnackbarState?>(null)
    val state: StateFlow<UndoSnackbarState?> = _state.asStateFlow()

    private var pendingUndo: (() -> Unit)? = null
    private var pendingDiscard: (() -> Unit)? = null
    private var lastId = 0L

    /**
     * Offers [undo] with [message]; [actionLabel] names the button when it is not "Undo". [onDiscard] runs once
     * when the offer ends without being used (it expires, is dismissed or is replaced by another one), for what can
     * only be let go when there is no way back (the widgets of a deleted folder).
     */
    fun show(
        message: TextResource,
        actionLabel: TextResource? = null,
        onDiscard: (() -> Unit)? = null,
        undo: () -> Unit
    ) {
        discardPending()
        lastId += 1
        pendingUndo = undo
        pendingDiscard = onDiscard
        _state.value = UndoSnackbarState(id = lastId, message = message, actionLabel = actionLabel)
    }

    /** Shows [message] as a notice with no button; it replaces a pending offer, which stays applied. */
    fun showNotice(message: TextResource) {
        discardPending()
        lastId += 1
        pendingUndo = null
        _state.value = UndoSnackbarState(id = lastId, message = message, hasAction = false)
    }

    /** Runs the pending undo, if any, and clears the offer. */
    fun undo() {
        val action = pendingUndo ?: return
        pendingUndo = null
        pendingDiscard = null
        _state.value = null
        action()
    }

    /** Clears the offer only when [id] is still the current one; stale timers are ignored. */
    fun expire(id: Long) {
        if (_state.value?.id != id) return
        discardPending()
        _state.value = null
    }

    /** Ends the pending offer, if any, as not used: its [show] `onDiscard` runs. */
    private fun discardPending() {
        val discard = pendingDiscard
        pendingUndo = null
        pendingDiscard = null
        discard?.invoke()
    }
}
