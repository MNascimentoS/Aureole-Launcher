package dev.mnascimentos.aureole.feature.home.components.clock.model

import androidx.annotation.StringRes
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.clock.model.clockColorRefOf
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef

/** The clock's saved color for [role] (null follows the theme), old ARGB values read as fixed colors. */
fun clockColorRefFor(clockState: ClockUiState, role: ComponentColorRole): ThemeColorRef? = when (role) {
    ComponentColorRole.TEXT -> clockColorRefOf(clockState.clockTextColor, clockState.clockTextColorRef)
    ComponentColorRole.CARD -> clockColorRefOf(clockState.clockBackgroundColor, clockState.clockBackgroundColorRef)
}

/** Section label of the color page for [role] ("Clock text color", "Clock card color"; shown in capitals). */
@StringRes
fun clockColorLabelRes(role: ComponentColorRole): Int = when (role) {
    ComponentColorRole.TEXT -> R.string.home_clock_color_text_label
    ComponentColorRole.CARD -> R.string.home_clock_color_card_label
}

/** Title of the Colors row and of the color picker for [role] ("Text color", "Card color"). */
@StringRes
fun clockColorTitleRes(role: ComponentColorRole): Int = when (role) {
    ComponentColorRole.TEXT -> R.string.home_clock_color_text_title
    ComponentColorRole.CARD -> R.string.home_clock_color_card_title
}
