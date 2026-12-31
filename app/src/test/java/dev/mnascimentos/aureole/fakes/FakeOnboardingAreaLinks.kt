package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.feature.home.components.onboarding.area.OnboardingAreaLinks
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.LayoutPresetPlan

/** The other areas as the onboarding sees them: everything asked is recorded; [plans] is what the catalog gives. */
class FakeOnboardingAreaLinks(var plans: () -> List<LayoutPresetPlan> = { emptyList() }) : OnboardingAreaLinks {
    val favoritesSaved = mutableListOf<Pair<String, List<String>>>()
    val palettes = mutableListOf<String>()
    val fonts = mutableListOf<String>()
    var containerLoads = 0
        private set
    var drawerOpens = 0
        private set
    var customizeOpens = 0
        private set
    var widgetPreloads = 0
        private set

    override fun loadContainers() {
        containerLoads++
    }

    override fun updateContainerFavorites(containerId: String, favorites: List<String>) {
        favoritesSaved += containerId to favorites
    }

    override fun openAppsDrawer() {
        drawerOpens++
    }

    override fun openCustomize() {
        customizeOpens++
    }

    override fun selectPalette(themeName: String) {
        palettes += themeName
    }

    override fun selectFont(fontName: String) {
        fonts += fontName
    }

    override suspend fun readPresetPlans(): List<LayoutPresetPlan> = plans()

    override suspend fun preloadWidgets() {
        widgetPreloads++
    }
}
