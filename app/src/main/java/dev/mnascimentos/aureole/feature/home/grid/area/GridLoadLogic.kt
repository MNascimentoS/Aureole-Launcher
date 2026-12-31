package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.core.coroutines.LatestJobRunner
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.repository.GridSource
import dev.mnascimentos.aureole.core.data.repository.HomeChange
import dev.mnascimentos.aureole.feature.home.grid.GridEngineUtils
import dev.mnascimentos.aureole.feature.home.grid.extensions.containerIds
import dev.mnascimentos.aureole.feature.home.grid.extensions.landscapeFromPortrait
import dev.mnascimentos.aureole.feature.home.grid.extensions.missingContainerIds
import dev.mnascimentos.aureole.feature.home.grid.model.GridLimits
import dev.mnascimentos.aureole.feature.home.grid.model.LoadedGrid
import dev.mnascimentos.aureole.feature.home.grid.model.isMeasureChange
import dev.mnascimentos.aureole.feature.home.grid.model.withLoadedGrid
import dev.mnascimentos.aureole.feature.home.grid.model.withMeasuredLimits
import dev.mnascimentos.aureole.feature.home.model.gridNoticeFor
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext

/** The layouts read from disk, the measured grid they are fitted to and the reset to the default layouts. */
class GridLoadLogic(private val deps: GridAreaDeps) {
    private val holder get() = deps.holder
    private val grid get() = deps.grid

    /** Grid loads: a new one cancels the previous, so a late portrait read never overwrites landscape. */
    private val loads = LatestJobRunner(deps.scope)

    /** Whether the notice about an unreadable layout was already shown in this launch. */
    var isLayoutNoticeShown = false
        private set

    private var opening: Job? = null

    /**
     * Reads the saved layouts for the first time and shows them; what was waiting for them runs next. Until then the
     * home shows only the background and saves nothing. A failed read offers "Try again", and coming back to the
     * home tries again too.
     */
    fun openHome() {
        if (deps.gate.isOpen || opening?.isActive == true) return
        opening = deps.feedback.saveOrOfferRetry(
            place = "grid_load",
            onSaved = {
                deps.gate.open {
                    // An edit started over the home not read yet has nothing of the saved layout in it.
                    leaveEditMode()
                    loadGridItemsNow()
                    deps.opened.readWhatTheGridHolds()
                }
            },
            write = { grid.load() }
        )
    }

    /** Reads both layouts off the main thread; only the latest call applies its result. */
    fun loadGridItems(isLandscape: Boolean = false) {
        if (!deps.gate.isOpen) {
            deps.gate.whenOpen { loadGridItems(isLandscape) }
            openHome()
            return
        }
        if (holder.mainState.value.isGridEditMode) return
        loads.launch {
            val loaded = withContext(deps.loadDispatcher) {
                // Already in memory, except when reading them again after a restore failed.
                val isRead = runCatching { grid.load() }.isSuccess
                if (isRead) readGridLayouts(isLandscape) else null
            }
            loaded?.let { applyLoadedGrid(it, isLandscape) }
        }
    }

    /**
     * Same as [loadGridItems] but on the calling thread and done when it returns, for flows that read the state right
     * after loading (the onboarding dismiss). It also drops any load still in flight, whose result would be older.
     */
    fun loadGridItemsNow(isLandscape: Boolean = false) {
        if (!deps.gate.isOpen || holder.mainState.value.isGridEditMode) return
        loads.cancel()
        applyLoadedGrid(readGridLayouts(isLandscape), isLandscape)
    }

    /** Fits the layouts to the grid measured as [maxCols] by [maxRows]; only a layout not in memory is read. */
    fun updateGridItemsOrientation(maxCols: Int, maxRows: Int) =
        deps.gate.whenOpen { fitToMeasuredGrid(maxCols, maxRows) }

    private fun fitToMeasuredGrid(maxCols: Int, maxRows: Int) {
        val limits = GridLimits(maxCols, maxRows)
        val measuredLandscape = (maxCols == GridEngineUtils.LANDSCAPE_MAX_COLS)
        val current = holder.mainState.value
        if (!current.isMeasureChange(limits, measuredLandscape)) return

        // The saved layout is read here, outside the state lambda, and only for a layout that is not in memory yet.
        val isLeftHanded = holder.systemState.value.isLeftHandedMode
        val portraitFallback = if (current.portraitGridItems.isEmpty()) {
            grid.readGridItems(isLandscape = false, isLeftHanded = isLeftHanded).items
        } else {
            emptyList()
        }
        val landscapeFallback = if (current.landscapeGridItems.isEmpty()) {
            grid.readGridItems(isLandscape = true, isLeftHanded = isLeftHanded).items
        } else {
            emptyList()
        }
        var itemsToSave: List<LauncherItemState>? = null
        holder.updateAreas { areas ->
            val loaded = LoadedGrid(portraitFallback, landscapeFallback)
            val result = areas.main.withMeasuredLimits(loaded, limits, measuredLandscape)
            itemsToSave = result.itemsToSave
            areas.copy(main = result.state)
        }
        itemsToSave?.let { grid.saveGridItems(it, holder.mainState.value.isLandscape) }
    }

    /**
     * Leaves the edit mode and starts the home over: the layouts are erased with every group, folder and favorite, and
     * the default ones are loaded once that is saved. Refused, the home stays as it is.
     */
    fun resetGridItems() {
        leaveEditMode()
        deps.home.save(
            place = "grid",
            change = HomeChange(erasesHome = true),
            onSaved = {
                deps.links.refreshGroups()
                deps.links.showFavorites(holder.groupsState.value.containerFavorites.mapValues { null })
                loadGridItems(holder.mainState.value.isLandscape)
            }
        )
    }

    private fun leaveEditMode() {
        holder.updateAreas {
            it.copy(
                main = it.main.copy(
                    isGridEditMode = false,
                    cachedPortraitGridItems = null,
                    cachedLandscapeGridItems = null,
                    cachedGridItems = null
                )
            )
        }
    }

    private fun readGridLayouts(isLandscape: Boolean): LoadedGrid {
        val isLeftHanded = grid.isLeftHandedSaved()
        val portrait = grid.readGridItems(isLandscape = false, isLeftHanded = isLeftHanded)
        val landscape = grid.readGridItems(isLandscape = true, isLeftHanded = isLeftHanded)
        val landscapeItems = landscape.items.let { saved ->
            if (isLandscape) orFirstLandscapeLayout(saved, portrait.items, isLeftHanded) else saved
        }
        return LoadedGrid(
            portrait = portrait.items,
            landscape = landscapeItems,
            source = if (isLandscape) landscape.source else portrait.source,
            isEveryLayoutRead = portrait.source == GridSource.Read && landscape.source == GridSource.Read
        )
    }

    private fun applyLoadedGrid(loaded: LoadedGrid, isLandscape: Boolean) {
        holder.updateAreas { it.copy(main = it.main.withLoadedGrid(loaded, isLandscape)) }
        deps.reads.markGridRead(loaded.isEveryLayoutRead)
        // Said once per launch, even when the same unreadable layout is read again.
        gridNoticeFor(loaded.source)?.takeIf { !isLayoutNoticeShown }?.let { notice ->
            isLayoutNoticeShown = true
            deps.feedback.showNotice(notice)
        }
        // A reset or the default layout can bring a container that has no entity yet.
        val hasMissingContainer = (loaded.portrait + loaded.landscape)
            .missingContainerIds(holder.groupsState.value.containers.keys)
            .isNotEmpty()
        if (hasMissingContainer) deps.links.loadContainers()
    }

    /**
     * The first time the landscape opens after the onboarding (its layout is empty or was never saved) while
     * the portrait home has items, the landscape is built from them and saved. A layout saved with items is
     * never touched. Only once the onboarding is done: while it runs the user is still building the home.
     */
    private fun orFirstLandscapeLayout(
        saved: List<LauncherItemState>,
        portrait: List<LauncherItemState>,
        isLeftHanded: Boolean
    ): List<LauncherItemState> {
        val isFirstOpen = saved.isEmpty() || !grid.hasSavedLandscapeLayout()
        val isOnboardingDone = holder.mainState.value.onboarding.stage == OnboardingStage.COMPLETED
        if (!isFirstOpen || portrait.isEmpty() || !isOnboardingDone) return saved
        return landscapeFromPortrait(portrait, isLeftHanded).also {
            // The groups of a portrait never saved are the default ones, which may not exist yet.
            val newGroups = if (grid.hasSavedLayout()) emptyList() else it.containerIds()
            deps.home.save(place = "grid", change = HomeChange(landscape = it, newGroups = newGroups))
        }
    }
}
