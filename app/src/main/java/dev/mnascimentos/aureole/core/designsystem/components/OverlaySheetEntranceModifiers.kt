package dev.mnascimentos.aureole.core.designsystem.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.toSize
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetEntrance

/** The content of a sheet that opens in its place, as its [entrance] says; nothing with none. */
internal fun Modifier.sheetEntrance(entrance: OverlaySheetEntrance?): Modifier {
    if (entrance == null) return this
    return graphicsLayer {
        alpha = entrance.contentAlpha()
        translationY = entrance.contentShift(this)
    }
}

/**
 * Tells [onRestBounds] where the sheet rests while [isAtRest]: on the bottom of the window, over [bottomInsetPx], even
 * while it still slides there.
 */
internal fun Modifier.reportsRestBounds(
    onRestBounds: ((Rect) -> Unit)?,
    bottomInsetPx: Int,
    isAtRest: () -> Boolean
): Modifier {
    if (onRestBounds == null) return this
    return onGloballyPositioned { sheet ->
        if (!isAtRest()) return@onGloballyPositioned
        val bottom = (sheet.findRootCoordinates().size.height - bottomInsetPx).toFloat()
        onRestBounds(Rect(Offset(sheet.positionInWindow().x, bottom - sheet.size.height), sheet.size.toSize()))
    }
}
