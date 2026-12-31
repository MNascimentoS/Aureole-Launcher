package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.designsystem.model.TextResource

/**
 * Offers the 4 s "Undo" of an action that already happened. The view model passes its own offer (which shows
 * nothing during the onboarding and then runs [onDiscard] at once); a test records the offers and runs them.
 * [onDiscard] runs once the offer is gone without being used (it expired or another one replaced it).
 */
fun interface HomeUndoOffers {
    fun offerUndo(message: TextResource, onDiscard: (() -> Unit)?, undo: () -> Unit)
}

/** Offers [undo] with [message], with nothing to do when the offer goes unused. */
fun HomeUndoOffers.offerUndo(message: TextResource, undo: () -> Unit) = offerUndo(message, null, undo)
