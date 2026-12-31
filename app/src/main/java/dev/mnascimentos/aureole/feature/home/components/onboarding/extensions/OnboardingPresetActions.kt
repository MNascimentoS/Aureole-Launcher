package dev.mnascimentos.aureole.feature.home.components.onboarding.extensions

import dev.mnascimentos.aureole.core.data.model.LayoutPreset
import dev.mnascimentos.aureole.feature.home.HomeViewModel

// The ready-made layout actions of the welcome, passed on to the onboarding area (`OnboardingPresetLogic`).

/** "Use a ready-made layout" on the welcome: shows the presets, worked out from the installed apps. */
fun HomeViewModel.openPresets() = onboarding.presets.openPresets()

/** Back from the presets to the welcome (the system back does the same). */
fun HomeViewModel.closePresets() = onboarding.presets.closePresets()

fun HomeViewModel.selectPreset(preset: LayoutPreset) = onboarding.presets.selectPreset(preset)

/** "Use <name>": fills the empty home with the preset in one step, with a 4 s "Undo". */
fun HomeViewModel.applyPreset(preset: LayoutPreset) = onboarding.presets.applyPreset(preset)
