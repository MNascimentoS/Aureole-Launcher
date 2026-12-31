package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.repository.HomeChange
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.hasFavorites
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.onboardingLandscapeLayout
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import dev.mnascimentos.aureole.feature.home.grid.GridEngineUtils
import dev.mnascimentos.aureole.feature.home.grid.area.updateMain
import dev.mnascimentos.aureole.feature.home.grid.extensions.containerIds
import dev.mnascimentos.aureole.feature.home.grid.extensions.withNewGridItemInEditMode
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec
import dev.mnascimentos.aureole.feature.home.grid.model.GridLimits
import dev.mnascimentos.aureole.feature.home.grid.model.SlotSearchRequest
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import java.util.UUID

/** The layouts of the onboarding: the empty home it starts with, the one it ends with and the items it places. */
class OnboardingLayoutLogic(private val deps: OnboardingAreaDeps) {
    private val holder = deps.holder

    /**
     * A fresh install starts with an empty home that the checklist fills step by step. Guarded by the
     * saved layout so an install that already has one (an old version without a version code) keeps it.
     */
    fun startWithEmptyHome() {
        if (deps.grid.hasSavedLayout()) return
        deps.grid.saveGridItems(emptyList(), isLandscape = false)
        deps.grid.saveGridItems(emptyList(), isLandscape = true)
        deps.gridLinks.loadGridItemsNow(holder.mainState.value.isLandscape)
    }

    /**
     * Leaving the checklist with nothing built must not leave the home empty: portrait gets the default layout and
     * landscape the onboarding one (the default, with the portrait widgets and settings). A layout that already has
     * items is never touched. The default group is created in the same save.
     */
    fun applyDefaultLayoutWhereEmpty() {
        val state = holder.mainState.value
        val isLeftHanded = deps.grid.isLeftHandedSaved()
        val newPortrait = if (state.portraitGridItems.isEmpty()) {
            GridDefaults.getDefaultGridItems(isLandscape = false, isLeftHanded = isLeftHanded)
        } else {
            null
        }
        val newLandscape = if (state.landscapeGridItems.isEmpty()) {
            onboardingLandscapeLayout(newPortrait ?: state.portraitGridItems, isLeftHanded)
        } else {
            null
        }
        deps.home.save(
            place = "grid",
            change = HomeChange(
                portrait = newPortrait,
                landscape = newLandscape,
                newGroups = (newPortrait.orEmpty() + newLandscape.orEmpty()).containerIds().distinct()
            )
        )
        deps.gridLinks.loadGridItemsNow(state.isLandscape)
    }

    /**
     * Always adds a new item of [type], even when the home already has one: at the layout's default spot if it is
     * free, else in the largest free slot. With [alwaysNewId] the id is a fresh UUID, never the layout's stable one,
     * so the item cannot pick up data that an earlier item with that stable id left behind. A new clock gets its own
     * config. Null means the grid is full.
     */
    fun placeNewGridItem(type: LauncherItemType, alwaysNewId: Boolean = false): String? =
        (placeAtDefaultPosition(type, alwaysNewId) ?: placeInLargestSlot(type))?.also { id ->
            if (type == LauncherItemType.CLOCK) deps.gridLinks.giveNewClockItsConfig(id)
        }

    /** Runs after every state update: the onboarding never ends with a home that has no way to the apps. */
    fun ensureAppsOnCompletion(previous: MainUiState) {
        val isCompletedNow = previous.onboarding.stage != OnboardingStage.COMPLETED &&
            holder.mainState.value.onboarding.stage == OnboardingStage.COMPLETED
        if (!isCompletedNow) return
        // Before the apps list is added: that would make an empty landscape look built.
        applyDefaultLayoutWhereEmpty()
        ensureAppsComponent()
    }

    /**
     * In both orientations: keeps an apps list that shows all apps or has favorites; turns "Show all apps" on in
     * the first apps list that shows only favorites but has none, keeping its id and favorites; otherwise adds an
     * apps list that shows all apps at the default apps spot, or in the largest free slot. A full grid gets nothing
     * and no warning.
     */
    fun ensureAppsComponent() {
        val state = holder.mainState.value
        val isLeftHanded = deps.grid.isLeftHandedSaved()
        val groups = holder.groupsState.value
        val portrait = groups.withAppsComponent(state.portraitGridItems, isLandscape = false, isLeftHanded)
        val landscape = groups.withAppsComponent(state.landscapeGridItems, isLandscape = true, isLeftHanded)
        if (portrait == state.portraitGridItems && landscape == state.landscapeGridItems) return
        deps.grid.saveGridItems(portrait, isLandscape = false)
        deps.grid.saveGridItems(landscape, isLandscape = true)
        holder.updateMain {
            it.copy(
                portraitGridItems = portrait,
                landscapeGridItems = landscape,
                gridItems = if (it.isLandscape) landscape else portrait
            )
        }
    }

    private fun placeAtDefaultPosition(type: LauncherItemType, alwaysNewId: Boolean): String? {
        val state = holder.mainState.value
        val default = GridDefaults.getDefaultItem(type, state.isLandscape, deps.grid.isLeftHandedSaved())
        // The stable id can already be in use, for example by an item of another type after a reset.
        val item = default?.let { candidate ->
            val isIdTaken = alwaysNewId || state.gridItems.any { it.id == candidate.id }
            if (isIdTaken) candidate.copy(id = UUID.randomUUID().toString()) else candidate
        }
        if (item == null || !item.fitsIn(state)) return null
        holder.updateMain { withNewGridItemInEditMode(it, item) }
        return item.id
    }

    private fun placeInLargestSlot(type: LauncherItemType): String? {
        val before = holder.mainState.value.gridItems.map { it.id }.toSet()
        deps.gridLinks.addGridItem(GridItemSpec(type = type))
        return holder.mainState.value.gridItems.firstOrNull { it.id !in before }?.id
    }
}

private fun LauncherItemState.fitsIn(state: MainUiState): Boolean =
    GridEngineUtils.isWithinBounds(col, row, colSpan, rowSpan, state.gridLimits) &&
        !GridEngineUtils.checkCollisionWithOthers(this, state.gridItems)

private fun GroupsUiState.withAppsComponent(
    items: List<LauncherItemState>,
    isLandscape: Boolean,
    isLeftHanded: Boolean
): List<LauncherItemState> {
    val hasApps = items.any {
        it.safeType == LauncherItemType.APPS_LIST && (it.isShowingAllApps || hasFavorites(it))
    }
    val emptyFavorites = items.firstOrNull { it.safeType == LauncherItemType.APPS_LIST }
    return when {
        hasApps -> items
        emptyFavorites != null -> items.map { item ->
            if (item.id == emptyFavorites.id) item.copy(showAllApps = true) else item
        }
        else -> items + listOfNotNull(placeAllApps(items, isLandscape, isLeftHanded))
    }
}

private fun placeAllApps(
    items: List<LauncherItemState>,
    isLandscape: Boolean,
    isLeftHanded: Boolean
): LauncherItemState? {
    // A fresh id: the layout's stable one may belong to a list removed earlier, whose favorites are still saved.
    val default = GridDefaults.getDefaultItem(LauncherItemType.APPS_LIST, isLandscape, isLeftHanded)
        ?.copy(id = UUID.randomUUID().toString(), showAllApps = true) ?: return null
    val limits = if (isLandscape) {
        GridLimits(GridEngineUtils.LANDSCAPE_MAX_COLS, GridEngineUtils.LANDSCAPE_MAX_ROWS)
    } else {
        GridLimits(GridEngineUtils.PORTRAIT_MAX_COLS, GridEngineUtils.PORTRAIT_MAX_ROWS)
    }
    if (!GridEngineUtils.checkCollisionWithOthers(default, items)) return default
    val request = SlotSearchRequest(targetColSpan = default.colSpan, targetRowSpan = default.rowSpan, limits = limits)
    return GridEngineUtils.findLargestAvailableSlot(request, items)?.let { (colSpan, rowSpan, slot) ->
        default.copy(col = slot.first, row = slot.second, colSpan = colSpan, rowSpan = rowSpan)
    }
}
