package dev.mnascimentos.aureole.feature.home.grid.area

/**
 * Holds back what needs the saved layouts until they are on screen ([isOpen]): what arrives before waits, and runs
 * in the order it arrived once the gate opens. Used only on the main thread.
 */
class GridGate(isOpen: Boolean = false) {
    private val waiting = ArrayDeque<() -> Unit>()

    var isOpen: Boolean = isOpen
        private set

    /** Runs [action] now, or as soon as the gate opens. */
    fun whenOpen(action: () -> Unit) {
        if (isOpen) action() else waiting += action
    }

    /** Opens the gate, once: [first] runs before everything that was waiting. */
    fun open(first: () -> Unit) {
        if (isOpen) return
        isOpen = true
        first()
        while (waiting.isNotEmpty()) waiting.removeFirst()()
    }
}
