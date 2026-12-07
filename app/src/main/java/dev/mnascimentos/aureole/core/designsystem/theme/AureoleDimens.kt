package dev.mnascimentos.aureole.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository

/**
 * Design system dimension tokens for Aureole Launcher based on Figma rules.
 */
@Immutable
data class AureoleDimens(
    // 01. Principais e Composição (Spacings & Radii)
    val zero: Dp = 0.dp,
    val minimal: Dp = 2.dp,
    val xxSmall: Dp = 4.dp,
    val xSmall: Dp = 8.dp,
    val smallCompact: Dp = 10.dp,
    val small: Dp = 12.dp,
    val medium: Dp = 16.dp,
    val large: Dp = 24.dp,
    val xLarge: Dp = 32.dp,
    val xxLarge: Dp = 40.dp,
    val minTouchTarget: Dp = 48.dp,
    val sheetHeaderGap: Dp = 12.dp,
    val fadingEdge: Dp = 16.dp,
    val swatchLabelWidth: Dp = 64.dp,
    val homeTopGrabZone: Dp = 40.dp,
    val homeSideGrabZone: Dp = 64.dp,

    // Specific Sizes
    val itemHeightExtraLarge: Dp = 52.dp,
    val menuRowHeight: Dp = 56.dp,
    val avatarSize: Dp = 64.dp,
    val quickActionIconSize: Dp = 50.dp,
    val sizeLarge: Dp = 68.dp,
    val sizeExtraLarge: Dp = 120.dp,
    val controlHeight: Dp = 44.dp,
    val dragHandleWidth: Dp = 44.dp,
    val dragHandleHeight: Dp = 38.dp,
    /** Height of the bar of the sheet handle; 0 hides the bar, as Settings › Appearance asks (its touch area stays). */
    val sheetHandleBarHeight: Dp = 5.dp,
    val clockLineHeightLarge: Dp = 14.dp,
    val dashLength: Dp = 6.dp,
    val floatingElevation: Dp = 8.dp,
    val previewListMaxHeight: Dp = 300.dp,
    val shortcutTileHeight: Dp = 92.dp,
    val settingsContentMaxWidth: Dp = 480.dp,
    val sideSheetMaxWidth: Dp = 400.dp,
    val backgroundThumbHeight: Dp = 84.dp,

    // 02. Ícones
    val iconXSmall: Dp = 12.dp,
    val iconSmallCompact: Dp = 14.dp,
    val iconSmall: Dp = 16.dp,
    val sheetHeaderLogo: Dp = 20.dp,
    val iconMediumSmall: Dp = 18.dp,
    val iconMedium: Dp = 20.dp,
    val iconLargePlus: Dp = 22.dp,
    val iconLarge: Dp = 24.dp,
    val iconXLargeSmall: Dp = 26.dp,
    val iconXLargeMedium: Dp = 28.dp,
    /** Color dot of a color row, centered in the 36 dp icon column (`clock-round-11` D-03). */
    val iconXLargeDot: Dp = 32.dp,
    val iconXLarge: Dp = 36.dp,
    val iconHuge: Dp = 40.dp,

    // 03. Radius and Borders
    val borderMinimal: Dp = 1.dp,
    val borderMax: Dp = 3.dp,
    val radiusMinimal: Dp = 4.dp,
    val radiusXSmall: Dp = 8.dp,
    val radiusSmallCompact: Dp = 10.dp,
    val radiusSmall: Dp = 12.dp,
    val radiusMedium: Dp = 16.dp,
    val radiusMediumLarge: Dp = 20.dp,
    val radiusLarge: Dp = 24.dp,
    val radiusAppIcon: Dp = 12.dp,
    val radiusFull: Dp = 100.dp,
) {
    /** These tokens with the sheet handle bar drawn, or not ([isHidden]); the handle gestures do not change. */
    fun withSheetHandleHidden(isHidden: Boolean): AureoleDimens =
        if (isHidden) copy(sheetHandleBarHeight = 0.dp) else this

    companion object {
        /**
         * Derives every radius token from the "Cartões e vidro" corner radius chosen by the user.
         * The default radius (20 dp) keeps today's visual; 0 makes everything straight, pills included.
         */
        fun forCornerRadius(userDp: Int): AureoleDimens {
            val base = AureoleDimens()
            val scale = userDp / SettingsRepository.DEFAULT_CORNER_RADIUS_DP.toFloat()
            return base.copy(
                radiusMinimal = base.radiusMinimal * scale,
                radiusXSmall = base.radiusXSmall * scale,
                radiusSmallCompact = base.radiusSmallCompact * scale,
                radiusSmall = base.radiusSmall * scale,
                radiusMedium = base.radiusMedium * scale,
                radiusMediumLarge = base.radiusMediumLarge * scale,
                radiusAppIcon = base.radiusAppIcon * scale,
                radiusLarge = userDp.dp,
                radiusFull = if (userDp == 0) 0.dp else base.radiusFull
            )
        }
    }
}

val LocalAureoleDimens = staticCompositionLocalOf { AureoleDimens() }
