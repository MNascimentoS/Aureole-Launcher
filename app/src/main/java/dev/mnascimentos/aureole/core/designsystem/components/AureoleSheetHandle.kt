package dev.mnascimentos.aureole.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview

/**
 * The handle of a sheet: a short rounded bar, centered in the thin strip at the top of the sheet and drawn `xxSmall`
 * lower, a light margin from the top edge (the offset does not change the layout, so no sheet grows). Brighter while
 * [isDismissArmed], when a release would close the sheet. It only draws: gestures and TalkBack are up to the sheet
 * (`OverlaySheetGestureZone` in the overlay sheets).
 */
@Composable
fun AureoleSheetHandle(modifier: Modifier = Modifier, isDismissArmed: Boolean = false) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(AureoleDS.dimens.smallCompact),
        contentAlignment = Alignment.Center
    ) {
        val colors = AureoleDS.colors
        val barColor = if (isDismissArmed) colors.onSurfaceHigh else colors.onSurfaceLow
        Box(
            modifier = Modifier
                .offset(y = AureoleDS.dimens.xxSmall)
                .size(width = AureoleDS.dimens.xxLarge, height = AureoleDS.dimens.sheetHandleBarHeight)
                .background(barColor, RoundedCornerShape(AureoleDS.dimens.radiusFull))
        )
    }
}

@AureolePreview
@Composable
private fun AureoleSheetHandlePreview() {
    AureoleLauncherTheme {
        Box(modifier = Modifier.background(AureoleDS.colors.surface)) {
            AureoleSheetHandle()
        }
    }
}
