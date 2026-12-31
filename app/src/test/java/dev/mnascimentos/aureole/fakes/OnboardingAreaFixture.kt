package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.undo.UndoController
import dev.mnascimentos.aureole.feature.home.components.onboarding.area.OnboardingArea
import dev.mnascimentos.aureole.feature.home.components.onboarding.area.OnboardingAreaDeps
import dev.mnascimentos.aureole.feature.home.components.onboarding.area.OnboardingGridLinks
import dev.mnascimentos.aureole.feature.home.components.onboarding.area.OnboardingWaits
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.HomeFeedback
import dev.mnascimentos.aureole.feature.home.grid.area.GridArea
import dev.mnascimentos.aureole.feature.home.grid.area.GridAreaDeps
import dev.mnascimentos.aureole.feature.home.grid.area.GridGate
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec
import dev.mnascimentos.aureole.feature.home.grid.model.gridLimitsFor
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope

/**
 * The onboarding over fakes, for a plain JVM test, wired as the view model wires it: every change goes through
 * the onboarding rules and its after-update effects, and the onboarding works on the real grid area (over the same
 * fakes), so a task or a preset that changes several areas is checked end to end. The work runs in [scope].
 */
class OnboardingAreaFixture(
    scope: CoroutineScope,
    loadDispatcher: CoroutineDispatcher,
    val gate: GridGate = GridGate(isOpen = true),
) {
    val storage = FakeOnboardingStorage()
    val grid = FakeGridStorage()
    val folders = FakeFolderStorage()
    val containers = FakeContainerStorage(folders)
    val favorites = FakeFavoritesStorage()
    val clockConfigs = FakeClockConfigStorage()
    val links = FakeOnboardingAreaLinks()
    val gridAreaLinks = FakeGridAreaLinks()
    val controller = UndoController()

    /** Every state a view could see, one per change, after its effects ran. */
    val seen = mutableListOf<HomeAreas>()

    /** The clocks the onboarding asked to give a look of their own, in order. */
    val newClocks = mutableListOf<String>()

    private lateinit var onboarding: OnboardingArea

    val holder = HomeAreasHolder(
        writeOnboardingProgress = { storage.writeProgress(it) },
        afterUpdate = { previous ->
            onboarding.afterUpdate(previous)
            recordSeen()
        }
    )
    val feedback = HomeFeedback(holder, controller, FakeTelemetry(), scope)
    val home = FakeHomeState(grid, containers, favorites, feedback)

    val gridArea = GridArea(
        GridAreaDeps(
            holder = holder,
            grid = grid,
            home = home,
            containers = containers,
            links = gridAreaLinks,
            onboarding = { onboarding.items.completeLayoutOnOwnSave() },
            feedback = feedback,
            scope = scope,
            loadDispatcher = loadDispatcher,
            gate = gate
        )
    )

    private val gridLinks = object : OnboardingGridLinks {
        override fun loadGridItemsNow(isLandscape: Boolean) = gridArea.load.loadGridItemsNow(isLandscape)

        override fun enterGridEditMode() = gridArea.edit.enterGridEditMode()

        override fun addGridItem(spec: GridItemSpec): String? = gridArea.items.addGridItem(spec)

        override fun persistGridEditMode() = gridArea.edit.persistGridEditMode()

        override fun giveNewClockItsConfig(id: String) {
            newClocks += id
        }
    }

    val area: OnboardingArea = OnboardingArea(
        OnboardingAreaDeps(
            holder = holder,
            storage = storage,
            grid = grid,
            home = home,
            groupPrefs = FakeGroupPrefs(),
            clockConfigs = clockConfigs,
            gridLinks = gridLinks,
            links = links,
            feedback = feedback,
            scope = scope,
            waits = OnboardingWaits(homePeekMillis = { HOME_PEEK_MILLIS }, homeReturnSettleMillis = { RETURN_MILLIS }),
            gate = gate
        )
    ).also { onboarding = it }

    init {
        // The portrait grid as the home measures it.
        holder.updateRaw { it.copy(main = it.main.copy(gridLimits = gridLimitsFor(isLandscape = false))) }
    }

    private fun recordSeen() {
        seen += holder.areas
    }

    /** The main area as it is now. */
    val main get() = holder.mainState.value

    /** The onboarding as it is now. */
    val state get() = main.onboarding

    /** Every area as it is now. */
    val areas: HomeAreas get() = holder.areas

    /** Puts the onboarding at [onboarding], without the rules, as a resume from a saved progress would. */
    fun at(onboarding: OnboardingUiState) {
        holder.updateRaw { it.copy(main = it.main.copy(onboarding = onboarding)) }
    }

    /** The checklist on screen, expanded. */
    fun atChecklist(onboarding: OnboardingUiState = OnboardingUiState()) =
        at(onboarding.copy(stage = OnboardingStage.CHECKLIST, isChecklistExpanded = true))

    /** Puts [items] on screen and on disk as the portrait layout, outside the edit mode (no save recorded). */
    fun withLayout(vararg items: LauncherItemState) {
        val list = items.toList()
        grid.portrait = list
        grid.hasLayout = true
        holder.updateRaw { it.copy(main = it.main.copy(gridItems = list, portraitGridItems = list)) }
    }

    /** Puts [items] on screen and on disk as the landscape layout. */
    fun withLandscapeLayout(vararg items: LauncherItemState) {
        val list = items.toList()
        grid.landscape = list
        holder.updateRaw { it.copy(main = it.main.copy(landscapeGridItems = list)) }
    }
}

/** The waits of the onboarding with the system animations on (the plain JVM cannot read them). */
const val HOME_PEEK_MILLIS = 2_000L
const val RETURN_MILLIS = 400L
