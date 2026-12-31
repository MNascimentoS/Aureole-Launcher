package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.extensions.HomeUndoOffers

/** Keeps every "Undo" offered, so a test can check the message and run the undo. */
class RecordingUndoOffers : HomeUndoOffers {
    val offers = mutableListOf<Pair<TextResource, () -> Unit>>()

    override fun offerUndo(message: TextResource, undo: () -> Unit) {
        offers += message to undo
    }

    /** Runs the last undo offered. */
    fun undoLast() = offers.last().second()
}
