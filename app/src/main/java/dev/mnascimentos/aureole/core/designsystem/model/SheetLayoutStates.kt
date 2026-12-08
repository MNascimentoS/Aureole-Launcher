package dev.mnascimentos.aureole.core.designsystem.model

/**
 * What the layout that anchors the preview above the sheet reads.
 *
 * @property bounds Height limits of the sheet.
 * @property motion Live height of the sheet.
 * @property isExpanded Whether the sheet is expanded.
 */
internal data class AnchoredSheetState(
    val bounds: SheetBounds,
    val motion: OverlaySheetMotion,
    val isExpanded: Boolean
)

/**
 * State of the gesture zone at the top of the sheet.
 *
 * @property isExpanded Whether the sheet is expanded.
 * @property isLeftHanded Whether the settings action sits on the left.
 * @property canExpand False when the sheet at rest already shows all its content.
 * @property isDismissArmed A drag holds the sheet low enough that a release closes it: the handle lights up.
 */
data class GestureZoneState(
    val isExpanded: Boolean,
    val isLeftHanded: Boolean,
    val canExpand: Boolean = true,
    val isDismissArmed: Boolean = false
)

/**
 * What moves a stacked sheet and its preview while the overlay opens, closes or expands.
 *
 * @property hiddenFraction How much of the sheet is still below the screen (1 → 0 opening, 0 → 1 closing).
 * @property previewAlpha Opacity of the preview above the sheet; at 0 the preview is not placed.
 * @property pinsPreview The preview rises with the sheet up to the top of the safe area and stays there, and the
 * sheet stops below it (clock-round-14 RF-02, RF-03).
 */
internal data class StackedSheetMotion(
    val hiddenFraction: () -> Float,
    val previewAlpha: () -> Float,
    val pinsPreview: Boolean = false
)
