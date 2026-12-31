package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.extensions.HomeUndoOffers

/** Keeps every "Undo" offered, so a test can check the message and run the undo or let the offer go. */
class RecordingUndoOffers : HomeUndoOffers {
    val offers = mutableListOf<Pair<TextResource, () -> Unit>>()
    private val discards = mutableListOf<(() -> Unit)?>()

    override fun offerUndo(message: TextResource, onDiscard: (() -> Unit)?, undo: () -> Unit) {
        offers += message to undo
        discards += onDiscard
    }

    /** Runs the last undo offered. */
    fun undoLast() = offers.last().second()

    /** Lets the last offer go unused: it expired. */
    fun discardLast() {
        discards.last()?.invoke()
    }
}
