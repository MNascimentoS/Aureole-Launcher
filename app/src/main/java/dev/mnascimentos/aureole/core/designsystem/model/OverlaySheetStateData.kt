package dev.mnascimentos.aureole.core.designsystem.model

import androidx.compose.animation.AnimatedVisibilityScope

/**
 * What the sheet reads from and reports to the overlay state. [onCollapserChanged] hands the overlay what takes the
 * sheet back to rest ([AureoleEditOverlayState.collapse]), or null when the sheet leaves.
 */
internal data class OverlaySheetStateData(
    val isExpanded: Boolean,
    val onExpandedChanged: (Boolean) -> Unit,
    val effectiveAnimated: Boolean,
    val triggerDismiss: () -> Unit,
    val animScope: AnimatedVisibilityScope,
    val onCollapserChanged: ((() -> Unit)?) -> Unit = {}
)
