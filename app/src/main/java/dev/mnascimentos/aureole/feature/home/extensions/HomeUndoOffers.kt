package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.designsystem.model.TextResource

/**
 * Offers the 4 s "Undo" of an action that already happened. The view model passes its own offer (which shows
 * nothing during the onboarding); a test records the offers and runs them.
 */
fun interface HomeUndoOffers {
    fun offerUndo(message: TextResource, undo: () -> Unit)
}
