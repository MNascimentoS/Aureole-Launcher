package dev.mnascimentos.aureole.feature.home.components.onboarding.extensions

import dev.mnascimentos.aureole.core.data.model.OnboardingTask
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.AppearancePicker
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.VisualChoice

// The checklist actions of the home, passed on to the onboarding area (`OnboardingChecklistLogic`) and, for the
// palette and the font, to the appearance area.

/**
 * The Visual step opens its sheet (Palette | Font) on the home. Every other task opens its own screen or the
 * edit mode, so the list collapses to the pill first. A skipped task tapped again is taken back.
 */
fun HomeViewModel.onTaskClick(task: OnboardingTask) = onboarding.checklist.onTaskClick(task)

fun HomeViewModel.openVisualSheet(tab: AppearancePicker = AppearancePicker.PALETTE) =
    onboarding.checklist.openVisualSheet(tab)

/** The Visual sheet closed, whichever way: applies what was tapped and the first-time defaults, then completes. */
fun HomeViewModel.closeVisualSheet(tapped: VisualChoice) = onboarding.checklist.closeVisualSheet(tapped)

/** Applies the palette right away so the whole home re-themes behind the picker. */
fun HomeViewModel.selectPalette(themeName: String) = appearance.selectPalette(themeName)

/** Turns the themed icons on or off, as the "Themed icons" switch of the settings does. */
fun HomeViewModel.setThemedAppIcons(enabled: Boolean) = onboarding.checklist.setThemedAppIcons(enabled)

/** Applies and saves the font [fontName]. */
fun HomeViewModel.selectFont(fontName: String) = appearance.selectFont(fontName)

fun HomeViewModel.setChecklistExpanded(expanded: Boolean) = onboarding.checklist.setChecklistExpanded(expanded)

fun HomeViewModel.dismissChecklist() = onboarding.checklist.dismissChecklist()

fun HomeViewModel.finishCelebration() = onboarding.checklist.finishCelebration()
