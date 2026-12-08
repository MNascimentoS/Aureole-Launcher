package dev.mnascimentos.aureole.feature.home.components.widgets.model

/** Fewest widgets a group needs for its position dots to turn on by themselves. */
private const val DOTS_MIN_WIDGETS = 2

/**
 * The dots of a group after it goes from [before] to [after] widgets (widgets-refactor RF-04, D-02 B): off when an
 * empty group gets its first widget (a group is born with one widget and no dots, the onboarding's included), on when
 * it reaches 2 widgets, off when it drops below 2; otherwise [current], the user's own choice, stays until the next
 * turn.
 */
fun dotsAfterChange(before: Int, after: Int, current: Boolean): Boolean = when {
    before == 0 && after == 1 -> false
    before < DOTS_MIN_WIDGETS && after >= DOTS_MIN_WIDGETS -> true
    before >= DOTS_MIN_WIDGETS && after < DOTS_MIN_WIDGETS -> false
    else -> current
}
