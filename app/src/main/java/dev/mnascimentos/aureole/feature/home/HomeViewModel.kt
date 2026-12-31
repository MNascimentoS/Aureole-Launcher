package dev.mnascimentos.aureole.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.composable.color.model.RecommendedColors
import dev.mnascimentos.aureole.core.coroutines.LatestJobRunner
import dev.mnascimentos.aureole.core.data.backup.BackupWidgetIds
import dev.mnascimentos.aureole.core.data.repository.AppRepository
import dev.mnascimentos.aureole.core.data.repository.AppearanceSettings
import dev.mnascimentos.aureole.core.data.repository.ClockConfigRepository
import dev.mnascimentos.aureole.core.data.repository.ClockSettings
import dev.mnascimentos.aureole.core.data.repository.ContainerRepository
import dev.mnascimentos.aureole.core.data.repository.DrawerSettings
import dev.mnascimentos.aureole.core.data.repository.FavoriteContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FolderRepository
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.core.data.repository.GroupSettings
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.data.repository.SystemSettings
import dev.mnascimentos.aureole.core.data.repository.WallpaperSettings
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.core.data.repository.WidgetSettings
import dev.mnascimentos.aureole.core.telemetry.DefaultTelemetryLogger
import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger
import dev.mnascimentos.aureole.core.undo.UndoController
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.extensions.updateAppsState
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.observeClockConfigs
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.withClockSettings
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.containers.extensions.loadContainers
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.OnboardingReducer
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.confirmPendingTask
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.enableSwipeUpForCoach
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.ensureAppsOnCompletion
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.isAreaTaskEditorOpen
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.preloadWidgetsOnChecklist
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.toProgress
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.loadWidgetSettings
import dev.mnascimentos.aureole.feature.home.components.widgets.model.HomeReads
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasStore
import dev.mnascimentos.aureole.feature.home.extensions.withAppearanceSettings
import dev.mnascimentos.aureole.feature.home.extensions.withDrawerSettings
import dev.mnascimentos.aureole.feature.home.extensions.withGroupSettings
import dev.mnascimentos.aureole.feature.home.extensions.withSystemSettings
import dev.mnascimentos.aureole.feature.home.extensions.withWallpaperSettings
import dev.mnascimentos.aureole.feature.home.grid.extensions.loadGridItemsNow
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.HomeRepositories
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.WallpaperUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    repositories: HomeRepositories,
    internal val undoController: UndoController = UndoController(),
    internal val gridLoadDispatcher: CoroutineDispatcher = Dispatchers.IO,
    internal val telemetry: TelemetryLogger = DefaultTelemetryLogger(),
    /** The widget ids the system holds for this launcher; the view model never touches the widget host. */
    internal val hostWidgetIds: () -> List<Int> = { emptyList() },
) : ViewModel() {
    internal val appRepository: AppRepository = repositories.appRepository
    internal val widgetRepository: WidgetRepository = repositories.widgetRepository
    internal val settingsRepository: SettingsRepository = repositories.settingsRepository
    internal val clockSettings: ClockSettings = repositories.clockSettings
    internal val groupSettings: GroupSettings = repositories.groupSettings
    internal val widgetSettings: WidgetSettings = repositories.widgetSettings
    internal val appearanceSettings: AppearanceSettings = repositories.appearanceSettings
    internal val wallpaperSettings: WallpaperSettings = repositories.wallpaperSettings
    internal val drawerSettings: DrawerSettings = repositories.drawerSettings
    internal val systemSettings: SystemSettings = repositories.systemSettings
    internal val folderRepository: FolderRepository = repositories.folderRepository
    internal val favoriteContainerRepository: FavoriteContainerRepository = repositories.favoriteContainerRepository
    internal val containerRepository: ContainerRepository = repositories.containerRepository
    internal val gridRepository: GridRepository = repositories.gridRepository
    internal val clockConfigRepository: ClockConfigRepository = repositories.clockConfigRepository
    internal val backupWidgetIds: BackupWidgetIds = repositories.backupWidgetIds

    /** Whether the notice about an unreadable layout was already shown in this launch. */
    internal var isLayoutNoticeShown = false

    /** Which reads of the home are done on this launch, for the clean-up of widgets nothing uses. */
    internal val homeReads = MutableStateFlow(HomeReads())

    private val store = HomeAreasStore { previous, next ->
        OnboardingReducer.reduce(
            previous = previous,
            next = next,
            isAreaEditorOpen = next.isAreaTaskEditorOpen
        )
    }

    /** Apps, grid, quick button and onboarding. */
    val uiState: StateFlow<MainUiState> = store.mainState

    /** The clock area: clock looks and the clock editor. */
    val clockState: StateFlow<ClockUiState> = store.clockState

    /** The widget area: stacks, widget row, picker, popup and dots. */
    val widgetsState: StateFlow<WidgetsUiState> = store.widgetsState

    /** The groups area: app groups, favorites, folders and their dialogs and sheets. */
    val groupsState: StateFlow<GroupsUiState> = store.groupsState

    /** The appearance area: theme, font, colors, glass, icons, sheet handle, corners and header offset. */
    val appearanceState: StateFlow<AppearanceUiState> = store.appearanceState

    /** The wallpaper area: the background photo and its fit and adjustments. */
    val wallpaperState: StateFlow<WallpaperUiState> = store.wallpaperState

    /** The apps drawer area: open state, search, alphabet scrubber, list buttons and the gestures that open it. */
    val drawerState: StateFlow<DrawerUiState> = store.drawerState

    /** The system area: in-app update, release notes, hand mode and app version. */
    val systemState: StateFlow<SystemUiState> = store.systemState

    /** Every area as it is now. */
    internal val areas: HomeAreas
        get() = store.value

    internal fun updateUiState(transform: (MainUiState) -> MainUiState) {
        updateAreas { it.copy(main = transform(it.main)) }
    }

    /** Changes several areas in one step: a view never sees one of them changed and the other not yet. */
    internal fun updateAreas(transform: (HomeAreas) -> HomeAreas) {
        val previous = store.update(transform)
        val before = previous.main.onboarding.toProgress()
        val after = store.value.main.onboarding.toProgress()
        // Persisted outside the update, which holds a lock.
        if (after != before) settingsRepository.onboarding.write(after)
        confirmPendingTask(previous)
        enableSwipeUpForCoach(previous.main)
        ensureAppsOnCompletion(previous.main)
        preloadWidgetsOnChecklist(previous.main)
    }

    /** Publishes the controller's current offer (or none) to [uiState]. */
    internal fun syncUndoState() {
        store.updateRaw { it.copy(main = it.main.copy(undoSnackbar = undoController.state.value)) }
    }

    val pendingWidgetId: Int
        get() = store.value.widgets.pendingWidgetId

    internal var activeVersionCode: Int = 0
    internal var searchJob: Job? = null

    /** Grid loads: a new one cancels the previous, so a late portrait read never overwrites landscape. */
    internal val gridLoads = LatestJobRunner(viewModelScope)

    var isUpdateInProgressOrDismissed: Boolean = false
        internal set

    init {
        // Gives each clock already on the grid the clock look of the settings, once, off the main thread.
        viewModelScope.launch(Dispatchers.IO) { clockConfigRepository.ensureMigrated() }
        observeClockConfigs()
        loadSettings()
        observeAppsFlow()
        // Once, at creation: the first state must hold the saved layout before anything reads it.
        loadGridItemsNow()
        loadContainers()
        loadWidgetSettings()
        syncApps()
    }

    private fun observeAppsFlow() {
        viewModelScope.launch {
            appRepository.appsFlow.collect { appsList ->
                updateAppsState(appsList)
            }
        }
    }

    fun loadApps() {
        syncApps()
    }

    fun syncApps() {
        viewModelScope.launch {
            appRepository.syncApps()
        }
    }

    fun loadSettings() {
        appearanceSettings.migrateVividBackground(RecommendedColors)
        viewModelScope.launch {
            favoriteContainerRepository.migrateLegacyShowAllApps()
            val containerFavsMap = favoriteContainerRepository.getAllContainerFavorites()
            val savedFolders = folderRepository.getFolders()
            homeReads.update { it.copy(isFoldersRead = true) }
            store.updateRaw { areas ->
                areas.copy(
                    wallpaper = areas.wallpaper.withWallpaperSettings(wallpaperSettings),
                    drawer = areas.drawer.withDrawerSettings(drawerSettings),
                    system = areas.system.withSystemSettings(systemSettings),
                    groups = areas.groups.withGroupSettings(groupSettings, containerFavsMap, savedFolders),
                    appearance = areas.appearance.withAppearanceSettings(appearanceSettings),
                    clock = areas.clock.withClockSettings(clockSettings),
                    widgets = areas.widgets.copy(isWidgetRowEnabled = widgetSettings.isWidgetRowEnabled)
                )
            }
        }
    }

    fun setShowUpdateAvailableDialog(visible: Boolean) {
        store.updateRaw { it.copy(system = it.system.copy(showUpdateAvailableDialog = visible)) }
    }

    fun setShowUpdateDownloadedDialog(visible: Boolean) {
        store.updateRaw { it.copy(system = it.system.copy(showUpdateDownloadedDialog = visible)) }
    }
}
