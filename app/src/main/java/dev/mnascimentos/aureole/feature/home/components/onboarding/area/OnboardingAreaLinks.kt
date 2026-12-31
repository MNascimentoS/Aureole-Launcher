package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.feature.home.components.onboarding.model.LayoutPresetPlan
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec

/** What the onboarding asks of the grid and the clock: read and edit the layouts, add an item, give a clock a look. */
interface OnboardingGridLinks {
    /** Reads both layouts on the calling thread and shows the one of [isLandscape]. */
    fun loadGridItemsNow(isLandscape: Boolean)

    /** Opens the grid edit mode. */
    fun enterGridEditMode()

    /** Adds an item of [spec] in the largest free slot and opens the edit mode; null when there was no room. */
    fun addGridItem(spec: GridItemSpec): String?

    /** Saves both layouts and leaves the edit mode, with no onboarding bookkeeping. */
    fun persistGridEditMode()

    /** A clock [id] was just added: it gets a config of its own. */
    fun giveNewClockItsConfig(id: String)
}

/**
 * What the onboarding asks of the other areas of the home: the groups and favorites, the apps list and Customize,
 * the palette and font, the presets of the installed apps and the widget providers.
 */
interface OnboardingAreaLinks {
    /** Reads every group again. */
    fun loadContainers()

    /** Shows [favorites], just saved, as the favorites of the apps list [containerId]. */
    fun showFavorites(containerId: String, favorites: List<String>)

    /** Opens the apps list. */
    fun openAppsDrawer()

    /** Opens the Customize sheet. */
    fun openCustomize()

    /** Applies and saves the palette [themeName]. */
    fun selectPalette(themeName: String)

    /** Applies and saves the font [fontName]. */
    fun selectFont(fontName: String)

    /** Works out every preset from the installed apps; may throw when the catalog cannot be read. */
    suspend fun readPresetPlans(): List<LayoutPresetPlan>

    /** Reads the widget providers when nothing is cached yet, so the picker opens on the list. */
    suspend fun preloadWidgets()
}
