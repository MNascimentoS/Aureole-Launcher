package dev.mnascimentos.aureole.feature.home.components.overlays.model

import androidx.annotation.StringRes
import androidx.compose.runtime.FloatState
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.AppearancePicker

/** Columns of the "Add to home" grid. */
const val CUSTOMIZE_ADD_COLUMNS = 4

/**
 * What the Customize sheet can put on the home, in the order of the grid.
 *
 * @property labelRes Label under the icon.
 * @property type Grid item type this entry adds; null for the Aureole settings, which adds none. "Widgets" opens the
 * widget picker first and adds its group with the widget picked (widgets-refactor RF-01, RF-02).
 */
enum class CustomizeAddItem(
    @StringRes val labelRes: Int,
    val type: LauncherItemType?
) {
    CLOCK(R.string.home_customize_item_clock, LauncherItemType.CLOCK),
    APPS_LIST(R.string.home_customize_item_apps_list, LauncherItemType.APPS_LIST),
    CONTAINER(R.string.home_customize_item_container, LauncherItemType.SHORTCUTS_CONTAINER),
    WIDGETS(R.string.home_customize_item_widgets, LauncherItemType.WIDGET_LIST),
    SCROLL_GROUP(R.string.home_customize_item_scrollview, LauncherItemType.SCROLL_VIEW),
    QUICK_BUTTON(R.string.home_customize_item_quick_button, LauncherItemType.QUICK_BUTTON),
    SETTINGS(R.string.home_customize_item_settings, null);

    companion object {
        /** The items split into grid rows of [CUSTOMIZE_ADD_COLUMNS]. */
        val rows: List<List<CustomizeAddItem>> = entries.chunked(CUSTOMIZE_ADD_COLUMNS)
    }
}

/** The "Adjust" buttons of the sheet, in order. */
enum class CustomizeAdjustItem(@StringRes val labelRes: Int) {
    LAYOUT(R.string.home_customize_adjust_layout),
    PALETTE(R.string.home_customize_adjust_palette),
    FONT(R.string.home_customize_adjust_font)
}

/**
 * What the Customize sheet needs from its host: visibility, how to hide it and the pickers it can open.
 *
 * @property showcaseProgress The showcase countdown (0 to 1) when the sheet is only shown (RF-01); null otherwise.
 */
data class CustomizeOverlayParams(
    val isVisible: Boolean,
    val onHide: () -> Unit,
    val onPick: (AppearancePicker) -> Unit,
    val showcaseProgress: FloatState? = null
)
