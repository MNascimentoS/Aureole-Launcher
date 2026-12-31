package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.onboarding.area.OnboardingAreaLinks
import dev.mnascimentos.aureole.feature.home.components.onboarding.area.OnboardingGridLinks
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.LayoutPresetPlan
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.planAll
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec

/** The grid and the clock, as the onboarding of [viewModel] sees them. */
internal class HomeOnboardingGridLinks(private val viewModel: HomeViewModel) : OnboardingGridLinks {
    override fun loadGridItemsNow(isLandscape: Boolean) = viewModel.grid.load.loadGridItemsNow(isLandscape)

    override fun enterGridEditMode() = viewModel.grid.edit.enterGridEditMode()

    override fun addGridItem(spec: GridItemSpec): String? = viewModel.grid.items.addGridItem(spec)

    override fun persistGridEditMode() = viewModel.grid.edit.persistGridEditMode()

    override fun giveNewClockItsConfig(id: String) = viewModel.clock.giveNewClockItsConfig(id)
}

/** The other areas of the home, as the onboarding of [viewModel] sees them. */
internal class HomeOnboardingLinks(private val viewModel: HomeViewModel) : OnboardingAreaLinks {
    override fun loadContainers() = viewModel.groups.state.loadContainers()

    override fun updateContainerFavorites(containerId: String, favorites: List<String>) =
        viewModel.groups.favorites.updateContainerFavorites(containerId, favorites)

    override fun openAppsDrawer() = viewModel.menus.setAllAppsDrawerOpen(true)

    override fun openCustomize() = viewModel.menus.setShowCustomizeBottomSheet(true)

    override fun selectPalette(themeName: String) = viewModel.appearance.selectPalette(themeName)

    override fun selectFont(fontName: String) = viewModel.appearance.selectFont(fontName)

    override suspend fun readPresetPlans(): List<LayoutPresetPlan> =
        viewModel.appRepository.readPresetCatalog().planAll()

    override suspend fun preloadWidgets() {
        val widgets = viewModel.widgetRepository
        if (widgets.cachedAvailableWidgets == null) widgets.getAvailableWidgets()
    }
}
