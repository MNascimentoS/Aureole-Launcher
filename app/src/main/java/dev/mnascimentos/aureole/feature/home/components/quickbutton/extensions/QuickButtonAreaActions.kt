package dev.mnascimentos.aureole.feature.home.components.quickbutton.extensions

import dev.mnascimentos.aureole.core.data.model.QuickButtonAppearance
import dev.mnascimentos.aureole.core.data.model.QuickButtonShortcuts
import dev.mnascimentos.aureole.feature.home.HomeViewModel

// The quick button actions of the home, passed on to the grid area (`QuickButtonLogic`).

/** Opens the settings of the quick button [id], on the grid or in a group. */
fun HomeViewModel.onOpenQuickButtonSettings(id: String) = grid.quickButton.onOpenQuickButtonSettings(id)

fun HomeViewModel.onCloseQuickButtonSettings() = grid.quickButton.onCloseQuickButtonSettings()

fun HomeViewModel.onOpenQuickButtonAppearance() = grid.quickButton.onOpenQuickButtonAppearance()

fun HomeViewModel.onCloseQuickButtonAppearance() = grid.quickButton.onCloseQuickButtonAppearance()

/** Saves the appearance and offers an "Undo" that brings back the previous one. */
fun HomeViewModel.onUpdateQuickButtonAppearance(appearance: QuickButtonAppearance) =
    grid.quickButton.onUpdateQuickButtonAppearance(appearance)

/** Saves the shortcuts and offers an "Undo" naming the shortcut that changed. */
fun HomeViewModel.onUpdateQuickButtonShortcuts(shortcuts: QuickButtonShortcuts) =
    grid.quickButton.onUpdateQuickButtonShortcuts(shortcuts)
