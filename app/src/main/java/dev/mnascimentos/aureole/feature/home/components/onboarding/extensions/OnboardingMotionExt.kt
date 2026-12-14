package dev.mnascimentos.aureole.feature.home.components.onboarding.extensions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import dev.mnascimentos.aureole.core.designsystem.utils.AppMotion
import dev.mnascimentos.aureole.core.designsystem.utils.areAnimationsEnabled
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingMotionSpec
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingSurface

/**
 * How long the home shows alone after a task screen closes, before the checklist comes back: time for the new
 * item's outline to draw itself and for its chip to be read (onboarding-redesenho RF-D1, D-28).
 */
const val ONBOARDING_HOME_PEEK_MS = 2_000L

/** The peek with the system animations off: the outline is drawn whole and still, the chip still needs reading. */
const val ONBOARDING_HOME_PEEK_REDUCED_MS = 1_000L

/** The peek length: the full one with animations on, the short one without. */
fun onboardingHomePeekMillis(areAnimatorsEnabled: Boolean = AppMotion.areAnimationsEnabled): Long =
    if (areAnimatorsEnabled) ONBOARDING_HOME_PEEK_MS else ONBOARDING_HOME_PEEK_REDUCED_MS

/**
 * How long the home waits, back from Settings or another app, before it counts as shown: the window transition
 * runs out first, so "All set" never overlaps the closing screen (RF-D5). No wait with animations off.
 */
const val HOME_RETURN_SETTLE_MS = 400L

fun homeReturnSettleMillis(areAnimatorsEnabled: Boolean = AppMotion.areAnimationsEnabled): Long =
    if (areAnimatorsEnabled) HOME_RETURN_SETTLE_MS else 0L

/**
 * How long a tapped step waits before its screen rises: the card first shrinks back into the pill (RF-B5), so the
 * two never move at once. No wait with animations off.
 */
fun checklistCollapseDelayMillis(areAnimatorsEnabled: Boolean = AppMotion.areAnimationsEnabled): Long =
    if (areAnimatorsEnabled) OnboardingMotionSpec.CHECKLIST_MORPH_MS.toLong() else 0L

/**
 * How long a surface fades out when the next one takes over. The coach leaves at once when the gestures end, so no
 * frame shows its card over a bare home before the list is there (onboarding-redesenho RF-E3).
 */
fun surfaceExitMillis(from: OnboardingSurface): Int =
    if (from == OnboardingSurface.GESTURE_COACH) 0 else OnboardingMotionSpec.WELCOME_EXIT_MS

/**
 * False in previews and with the animations off, in the app or in the system. Compose animations already follow
 * that scale, but frame loops and particles must be skipped explicitly.
 */
@Composable
@ReadOnlyComposable
fun rememberOnboardingLoopsEnabled(): Boolean = areAnimationsEnabled()
