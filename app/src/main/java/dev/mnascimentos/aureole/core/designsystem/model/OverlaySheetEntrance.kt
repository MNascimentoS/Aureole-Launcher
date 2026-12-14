package dev.mnascimentos.aureole.core.designsystem.model

import androidx.compose.ui.unit.Density

/**
 * A sheet that is already in its place when the overlay opens, instead of sliding up: whoever opens it draws the
 * surface arriving behind it, in the same color (customize-screen-refactor D-36). Closing still slides it down.
 *
 * @property contentAlpha How visible the content of the sheet is. Read while drawing.
 * @property contentShift How far the content is from its place, in pixels, down when positive. Read while drawing.
 */
class OverlaySheetEntrance(val contentAlpha: () -> Float, val contentShift: Density.() -> Float)
