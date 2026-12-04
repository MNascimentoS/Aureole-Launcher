package dev.mnascimentos.aureole.composable.sheets.model

import androidx.compose.runtime.Composable

/**
 * Optional extras of the palette and font sheets.
 *
 * @property footer Content below the grid, such as the onboarding hint.
 * @property onSettingsClick Opens the Aureole settings from the header logo; null hides the logo (used inside
 * the settings themselves, where it would be circular).
 * @property hasExternalBackdrop True when the screen around draws the backdrop itself.
 * @property onPreview Called when the user taps an option to preview it (even one equal to the current).
 * @property componentFont Font sheet only: opened by a component with its own font (the clock) instead of by
 * Customize › Font; null keeps the launcher font picker.
 */
data class ThemePickerSheetOptions(
    val footer: (@Composable () -> Unit)? = null,
    val onSettingsClick: (() -> Unit)? = null,
    val hasExternalBackdrop: Boolean = false,
    val onPreview: () -> Unit = {},
    val componentFont: ComponentFontOptions? = null
)

/**
 * Layout of `ThemePickerGrid`.
 *
 * @property label Small section label above the grid.
 * @property columns Number of grid columns.
 * @property footer Content below the grid.
 * @property fadesEdges The grid fades where it meets a fixed tab bar instead of being cut (sheets with tabs).
 * @property showsLabel Whether [label] stays fixed above the grid; off when the grid draws it among its own items, so
 * it scrolls with them (a color page with "None", clock-round-10-2 RF-14).
 */
/** What a picker grid draws around its tiles: a [footer] below them and the fading edge over a bottom tab bar. */
data class PickerGridExtras(
    val footer: (@Composable () -> Unit)? = null,
    val fadesEdges: Boolean = false
)

data class ThemePickerGridParams(
    val label: String,
    val columns: Int,
    val footer: (@Composable () -> Unit)? = null,
    val fadesEdges: Boolean = false,
    val showsLabel: Boolean = true
)
