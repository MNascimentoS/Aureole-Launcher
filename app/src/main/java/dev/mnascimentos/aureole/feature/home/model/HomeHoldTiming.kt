package dev.mnascimentos.aureole.feature.home.model

import dev.mnascimentos.aureole.core.data.model.GestureCoachStep
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.currentGestureStep

/** After the mark, how long the component keeps its outline alone before the ring shows. */
const val HOLD_RING_DELAY_MS = 750L

/** How long the ring takes to fill. */
const val HOLD_RING_FILL_MS = 600L

/** On an empty spot, nothing happens before this; then the ring fills in [HOLD_RING_FILL_MS]. */
const val EMPTY_HOLD_RING_START_MS = 650L

/** Where a hold on the home is, by how long the finger has been down. */
sealed interface HomeHoldStage {
    /** Nothing yet: letting go is a tap. */
    data object Idle : HomeHoldStage

    /** The component is marked: letting go opens its menu. */
    data object Marked : HomeHoldStage

    /** The ring under the finger, [progress] full (0 to 1): letting go still opens the menu (nothing, if empty). */
    data class Ring(val progress: Float) : HomeHoldStage

    /** The ring closed: the Customize opens and the menu does not. */
    data object Customize : HomeHoldStage
}

/**
 * A hold on a component [elapsedMs] after the finger went down: idle until the system long press
 * ([longPressMs], ≈ 400 ms), marked for [HOLD_RING_DELAY_MS], then the ring fills in [HOLD_RING_FILL_MS] and, full,
 * opens the Customize (≈ 1.75 s).
 */
fun homeHoldStage(elapsedMs: Long, longPressMs: Long): HomeHoldStage {
    val ringStart = longPressMs + HOLD_RING_DELAY_MS
    return when {
        elapsedMs < longPressMs -> HomeHoldStage.Idle
        elapsedMs < ringStart -> HomeHoldStage.Marked
        else -> ringOrCustomize(elapsedMs - ringStart)
    }
}

/**
 * A hold on an empty spot of the home [elapsedMs] after the finger went down: nothing until
 * [EMPTY_HOLD_RING_START_MS], then the same ring, full at ≈ 1.25 s. With no outline to show first, it comes sooner
 * than over a component.
 */
fun emptyHoldStage(elapsedMs: Long): HomeHoldStage =
    if (elapsedMs < EMPTY_HOLD_RING_START_MS) {
        HomeHoldStage.Idle
    } else {
        ringOrCustomize(elapsedMs - EMPTY_HOLD_RING_START_MS)
    }

/**
 * A hold during the tutorial's "Touch and hold" step: anywhere, the Customize opens at the system
 * long press, with no mark, menu or ring.
 */
fun tutorialHoldStage(elapsedMs: Long, longPressMs: Long): HomeHoldStage =
    if (elapsedMs < longPressMs) HomeHoldStage.Idle else HomeHoldStage.Customize

/**
 * A hold on a component while the onboarding shows how to hold one: the mark at the system long press and
 * nothing after it, so the hold only ever opens the component's own options.
 */
fun demoHoldStage(elapsedMs: Long, longPressMs: Long): HomeHoldStage =
    if (elapsedMs < longPressMs) HomeHoldStage.Idle else HomeHoldStage.Marked

/** True while the onboarding shows how to hold a component: no tap, no ring and no Customize on the home. */
val MainUiState.isHoldDemo: Boolean
    get() = onboarding.holdDemoItemId != null

/**
 * True while the onboarding teaches "Touch and hold": every hold on the home opens the Customize.
 * [isAlphabetScrubberDisabled] comes from the drawer area: without the scrubber its step is not taught.
 */
fun MainUiState.isHoldTutorial(isLandscape: Boolean, isAlphabetScrubberDisabled: Boolean): Boolean =
    onboarding.stage == OnboardingStage.GESTURES &&
        onboarding.currentGestureStep(isAlphabetScrubberDisabled, isLandscape) == GestureCoachStep.CUSTOMIZE

private fun ringOrCustomize(ringElapsedMs: Long): HomeHoldStage =
    if (ringElapsedMs >= HOLD_RING_FILL_MS) {
        HomeHoldStage.Customize
    } else {
        HomeHoldStage.Ring(ringElapsedMs.toFloat() / HOLD_RING_FILL_MS)
    }
