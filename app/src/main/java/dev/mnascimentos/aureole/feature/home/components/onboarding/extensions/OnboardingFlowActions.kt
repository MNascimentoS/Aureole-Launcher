package dev.mnascimentos.aureole.feature.home.components.onboarding.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingSignal

// The progress, welcome and gesture coach actions of the home, passed on to the onboarding area
// (`OnboardingProgressLogic`, `OnboardingFlowLogic`).

/**
 * Loads the stored progress on every resume. The in-memory state wins unless the stored one changed
 * outside the home (for example, Settings restarting the tour), so transient flags survive a resume.
 */
fun HomeViewModel.syncOnboarding() = onboarding.progress.syncOnboarding()

/** Called when the user comes back from the home app role dialog or the system settings. */
fun HomeViewModel.refreshDefaultLauncherStatus() = onboarding.progress.refreshDefaultLauncherStatus()

fun HomeViewModel.onOnboardingSignal(signal: OnboardingSignal) = onboarding.progress.onOnboardingSignal(signal)

/** Returns true when the onboarding consumed the back press. */
fun HomeViewModel.onOnboardingBack(): Boolean = onboarding.progress.onOnboardingBack()

fun HomeViewModel.startOnboarding() = onboarding.flow.startOnboarding()

/** Nothing essential is lost: setting the home app is the first checklist item. */
fun HomeViewModel.skipIntro() = onboarding.flow.skipIntro()

/** Leaves the home app step, either after "Not now" or after its success message. */
fun HomeViewModel.postponeDefaultHome() = onboarding.flow.postponeDefaultHome()

fun HomeViewModel.skipGestures() = onboarding.flow.skipGestures()

/** Performs the current gesture for the user; the reducer then completes the step. */
fun HomeViewModel.showMeGesture() = onboarding.flow.showMeGesture()
