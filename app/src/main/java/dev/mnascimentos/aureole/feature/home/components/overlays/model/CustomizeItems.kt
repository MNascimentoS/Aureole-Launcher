package dev.mnascimentos.aureole.feature.home.components.overlays.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.feature.home.model.HomeHoldRing
import dev.mnascimentos.aureole.feature.settings.model.AreaSheetFrame
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import dev.mnascimentos.aureole.feature.settings.model.SettingsAreaRequest

/** Columns of the grid on the "Add widgets" screen (RF-03). */
const val CUSTOMIZE_ADD_COLUMNS = 2

/** The groups of the "Add widgets" screen, in order, each with its sublabel (RF-03, D-16 B). */
enum class CustomizeAddGroup(@StringRes val labelRes: Int) {
    CLOCKS_AND_SYSTEM(R.string.home_customize_group_clocks_system),
    APPS_AND_FOLDERS(R.string.home_customize_group_apps_folders)
}

/**
 * What the "Add widgets" screen can put on the home, in the order of the grid (RF-03, D-16 B: today's items and
 * names, no new type).
 *
 * @property labelRes Name on the card.
 * @property descriptionRes Short description under the name.
 * @property type Grid item type this entry adds. "App widgets" opens the widget picker first and adds its group with
 * the widget picked (widgets-refactor RF-01, RF-02).
 * @property group The group of the screen the card is in.
 * @property sheetTextRes The sentence of its action sheet: what it does and what can change later (RF-18).
 */
enum class CustomizeAddItem(
    @StringRes val labelRes: Int,
    @StringRes val descriptionRes: Int,
    val type: LauncherItemType,
    val group: CustomizeAddGroup,
    @StringRes val sheetTextRes: Int
) {
    CLOCK(
        R.string.home_customize_item_clock,
        R.string.home_customize_item_clock_description,
        LauncherItemType.CLOCK,
        CustomizeAddGroup.CLOCKS_AND_SYSTEM,
        R.string.home_customize_item_clock_sheet
    ),
    QUICK_BUTTON(
        R.string.home_customize_item_quick_button,
        R.string.home_customize_item_quick_button_description,
        LauncherItemType.QUICK_BUTTON,
        CustomizeAddGroup.CLOCKS_AND_SYSTEM,
        R.string.home_customize_item_quick_button_sheet
    ),
    CONTAINER(
        R.string.home_customize_item_container,
        R.string.home_customize_item_container_description,
        LauncherItemType.SHORTCUTS_CONTAINER,
        CustomizeAddGroup.APPS_AND_FOLDERS,
        R.string.home_customize_item_container_sheet
    ),
    APPS_LIST(
        R.string.home_customize_item_apps_list,
        R.string.home_customize_item_apps_list_description,
        LauncherItemType.APPS_LIST,
        CustomizeAddGroup.APPS_AND_FOLDERS,
        R.string.home_customize_item_apps_list_sheet
    ),
    SCROLL_GROUP(
        R.string.home_customize_item_scrollview,
        R.string.home_customize_item_scrollview_description,
        LauncherItemType.SCROLL_VIEW,
        CustomizeAddGroup.APPS_AND_FOLDERS,
        R.string.home_customize_item_scrollview_sheet
    ),
    WIDGETS(
        R.string.home_customize_item_widgets,
        R.string.home_customize_item_widgets_description,
        LauncherItemType.WIDGET_LIST,
        CustomizeAddGroup.APPS_AND_FOLDERS,
        R.string.home_customize_item_widgets_sheet
    );

    /**
     * Whether the item flies from the Widget hub to its cell on the home: only the one that opens no editor of its own
     * over the home as it enters (hub-widgets RF-19 to RF-25); the others arrive under the editor that opens.
     */
    val takesOff: Boolean get() = this == APPS_LIST

    companion object {
        /** The items of [group], split into grid rows of [CUSTOMIZE_ADD_COLUMNS]. */
        fun rowsOf(group: CustomizeAddGroup): List<List<CustomizeAddItem>> =
            entries.filter { it.group == group }.chunked(CUSTOMIZE_ADD_COLUMNS)
    }
}

/**
 * The rows of the Customize sheet, in order (RF-01, print 32).
 *
 * @property labelRes Name of the row.
 * @property descriptionRes One-line description under the name.
 */
enum class CustomizeAdjustItem(@StringRes val labelRes: Int, @StringRes val descriptionRes: Int) {
    LAYOUT(R.string.home_customize_adjust_layout, R.string.home_customize_adjust_layout_description),
    APPEARANCE(R.string.settings_appearance_title, R.string.home_customize_adjust_appearance_description),
    BEHAVIOR(R.string.settings_behavior_title, R.string.settings_root_behavior_subtitle),
    ADD_WIDGETS(R.string.home_customize_adjust_add_widgets, R.string.home_customize_adjust_add_widgets_description),
    SETTINGS(R.string.home_customize_adjust_settings, R.string.home_customize_adjust_settings_description)
}

/** Which page of the Customize flow is in front: the sheet, an area of the settings or "Add widgets". */
enum class CustomizePage {
    MAIN,
    APPEARANCE,
    BEHAVIOR,
    ADD_WIDGETS;

    /** The area of the settings this page shows (D-25, D-43); null for the pages of the Customize itself. */
    val settingsArea: SettingsArea?
        get() = when (this) {
            APPEARANCE -> SettingsArea.APPEARANCE
            BEHAVIOR -> SettingsArea.BEHAVIOR
            MAIN, ADD_WIDGETS -> null
        }
}

/**
 * What the Customize sheet needs from its host: visibility, how to hide it and the pages it can open.
 *
 * @property showcaseProgress The showcase countdown (0 to 1) when the sheet is only shown (RF-01); null otherwise.
 * @property ring The home's hold, whose waves become the sheet (D-36); null with no home behind.
 * @property isFlooding The sheet is opening from those waves.
 * @property frame Where an area of the settings puts its page, which slides in inside this sheet (D-50).
 * @property onOpenSettings Opens the Aureole settings, which grow out of this sheet (D-54).
 */
data class CustomizeOverlayParams(
    val isVisible: Boolean,
    val onHide: () -> Unit,
    val onOpenPage: (CustomizePage) -> Unit,
    val frame: AreaSheetFrame,
    val onOpenSettings: () -> Unit = {},
    val showcaseProgress: FloatState? = null,
    val ring: HomeHoldRing? = null,
    val isFlooding: Boolean = false
)

/**
 * What an area of the settings in the Customize gets from the sheet (RF-02, D-25, D-43).
 *
 * @property area The area to show.
 * @property isOpen It is in front (the row was tapped and it was not closed yet).
 * @property frame The Customize sheet, which shows the area as one of its pages (D-50).
 * @property onClosed The area was left: back to the rows of the Customize.
 * @property onKeepAlive True while an Undo is offered, so the area stays composed after it closes.
 */
data class CustomizeSettingsRequest(
    val area: SettingsArea,
    val isOpen: Boolean,
    val frame: AreaSheetFrame,
    val onClosed: () -> Unit,
    val onKeepAlive: (Boolean) -> Unit
) {
    /** What the settings draw for it: nothing but an Undo once it closed. */
    fun toAreaRequest() = SettingsAreaRequest(area = area.takeIf { isOpen }, onClosed = onClosed, frame = frame)
}

/**
 * How the Customize opens (RF-09, RF-11).
 *
 * @property isShowcase The onboarding's showcase: shown only, nothing responds, and it closes itself.
 * @property initialPage The page in front when it opens (screenshot tests).
 * @property initialAddItem The action sheet open on the "Add widgets" screen when it opens (screenshot tests).
 * @property addWidgets The widget hub as given, in place of the one made from the home's state (screenshot tests).
 * @property settings Draws the area of the settings in their place (tests and screenshot tests); null for the real
 * one, on the settings view model (D-25).
 */
data class CustomizeSheetOptions(
    val isShowcase: Boolean = false,
    val initialPage: CustomizePage = CustomizePage.MAIN,
    val initialAddItem: CustomizeAddItem? = null,
    val addWidgets: AddWidgetsOptions? = null,
    val settings: (@Composable (CustomizeSettingsRequest) -> Unit)? = null
)
