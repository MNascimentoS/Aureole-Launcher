package dev.mnascimentos.aureole.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.composable.color.model.RecommendedColors
import dev.mnascimentos.aureole.core.data.backup.BackupWidgetIds
import dev.mnascimentos.aureole.core.data.repository.AppRepository
import dev.mnascimentos.aureole.core.data.repository.AppRepositoryLaunchStorage
import dev.mnascimentos.aureole.core.data.repository.AppearanceSettings
import dev.mnascimentos.aureole.core.data.repository.ClockConfigRepository
import dev.mnascimentos.aureole.core.data.repository.ClockSettings
import dev.mnascimentos.aureole.core.data.repository.ContainerRepository
import dev.mnascimentos.aureole.core.data.repository.ContainerRepositoryStorage
import dev.mnascimentos.aureole.core.data.repository.DrawerSettings
import dev.mnascimentos.aureole.core.data.repository.FavoriteContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FavoritesRepositoryStorage
import dev.mnascimentos.aureole.core.data.repository.FolderRepository
import dev.mnascimentos.aureole.core.data.repository.FolderRepositoryStorage
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.core.data.repository.GridRepositoryStorage
import dev.mnascimentos.aureole.core.data.repository.GroupSettings
import dev.mnascimentos.aureole.core.data.repository.GroupSettingsPrefs
import dev.mnascimentos.aureole.core.data.repository.HomeSettingsTogglePrefs
import dev.mnascimentos.aureole.core.data.repository.HomeStateRepositoryStorage
import dev.mnascimentos.aureole.core.data.repository.OnboardingSettingsStorage
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.data.repository.SystemSettings
import dev.mnascimentos.aureole.core.data.repository.WallpaperSettings
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.core.data.repository.WidgetRepositoryStackStorage
import dev.mnascimentos.aureole.core.data.repository.WidgetSettings
import dev.mnascimentos.aureole.core.telemetry.DefaultTelemetryLogger
import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger
import dev.mnascimentos.aureole.core.undo.UndoController
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.DrawerAreaLogic
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.extensions.updateAppsState
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.clock.ClockAreaLogic
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.withClockSettings
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.containers.area.GroupsArea
import dev.mnascimentos.aureole.feature.home.components.containers.area.GroupsAreaDeps
import dev.mnascimentos.aureole.feature.home.components.containers.extensions.loadContainers
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.area.OnboardingArea
import dev.mnascimentos.aureole.feature.home.components.onboarding.area.OnboardingAreaDeps
import dev.mnascimentos.aureole.feature.home.components.overlays.OverlaySheetLogic
import dev.mnascimentos.aureole.feature.home.components.overlays.SystemAreaLogic
import dev.mnascimentos.aureole.feature.home.components.widgets.area.WidgetArea
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.loadWidgetSettings
import dev.mnascimentos.aureole.feature.home.components.widgets.model.HomeReads
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.extensions.AppearanceAreaLogic
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.HomeFeedback
import dev.mnascimentos.aureole.feature.home.extensions.HomeGridLinks
import dev.mnascimentos.aureole.feature.home.extensions.HomeGroupsLinks
import dev.mnascimentos.aureole.feature.home.extensions.HomeLaunchLogic
import dev.mnascimentos.aureole.feature.home.extensions.HomeMenuLogic
import dev.mnascimentos.aureole.feature.home.extensions.HomeOnboardingGridLinks
import dev.mnascimentos.aureole.feature.home.extensions.HomeOnboardingLinks
import dev.mnascimentos.aureole.feature.home.extensions.HomeUndoOffers
import dev.mnascimentos.aureole.feature.home.extensions.HomeWidgetLinks
import dev.mnascimentos.aureole.feature.home.extensions.withAppearanceSettings
import dev.mnascimentos.aureole.feature.home.extensions.withDrawerSettings
import dev.mnascimentos.aureole.feature.home.extensions.withGroupSettings
import dev.mnascimentos.aureole.feature.home.extensions.withSystemSettings
import dev.mnascimentos.aureole.feature.home.extensions.withWallpaperSettings
import dev.mnascimentos.aureole.feature.home.grid.area.GridArea
import dev.mnascimentos.aureole.feature.home.grid.area.GridAreaDeps
import dev.mnascimentos.aureole.feature.home.grid.area.GridGate
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.HomeRepositories
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.WallpaperUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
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

    /** Which reads of the home are done on this launch, for the clean-up of widgets nothing uses. */
    internal val homeReads = MutableStateFlow(HomeReads())

    /** Every area of the home; a change runs the onboarding rules and effects of this view model. */
    internal val areasHolder = HomeAreasHolder(
        writeOnboardingProgress = { settingsRepository.onboarding.write(it) },
        afterUpdate = { previous -> onboarding.afterUpdate(previous) }
    )

    /** The snackbar: the undo offers of the areas (none during the onboarding), notices and "Try again". */
    internal val feedback = HomeFeedback(areasHolder, undoController, telemetry, viewModelScope)

    /** The undo offers of the areas: none during the onboarding (the change is final at once). */
    private val undoOffers: HomeUndoOffers = feedback

    /** The clock area: the look of each clock, the settings clock look and the clock editor. */
    internal val clock = ClockAreaLogic(
        holder = areasHolder,
        configs = clockConfigRepository,
        look = clockSettings,
        undo = undoOffers,
        scope = viewModelScope,
        ioDispatcher = Dispatchers.IO
    )

    /** The widget area: widget groups and row, dots, picker, popup and the widget ids let go. */
    internal val widgetArea = WidgetArea(
        holder = areasHolder,
        storage = WidgetRepositoryStackStorage(widgetRepository),
        flags = widgetSettings,
        links = HomeWidgetLinks(this),
        undo = undoOffers,
        scope = viewModelScope
    )

    /** The apps drawer area: the list of apps and its search. */
    internal val drawerArea = DrawerAreaLogic(areasHolder, viewModelScope)

    /** The sheets over the groups of the home. */
    internal val overlays = OverlaySheetLogic(areasHolder)

    /** The system area: release notes and the in-app update dialogs. */
    internal val system = SystemAreaLogic(areasHolder, systemSettings)

    /** The appearance area: the palette and the font picked on the home, with their undos. */
    internal val appearance = AppearanceAreaLogic(areasHolder, appearanceSettings, undoOffers)

    /** Opens once the saved layouts are on screen; what needs them waits for it. */
    internal val gridGate = GridGate()

    /** The groups the groups and grid areas save. */
    private val containerStorage = ContainerRepositoryStorage(containerRepository)

    /** The layouts the grid area and the other areas read and save. */
    internal val gridStorage = GridRepositoryStorage(gridRepository, systemSettings, feedback, gridGate)

    /** What the areas save together: layouts, groups and favorites. */
    private val homeStorage = HomeStateRepositoryStorage(repositories.homeStateRepository, feedback, gridGate)

    /** The groups area: app groups and their editor, folders and the favorites of the apps lists. */
    internal val groups = GroupsArea(
        GroupsAreaDeps(
            holder = areasHolder,
            home = homeStorage,
            containers = containerStorage,
            folders = FolderRepositoryStorage(folderRepository),
            favorites = FavoritesRepositoryStorage(favoriteContainerRepository, groupSettings),
            prefs = GroupSettingsPrefs(groupSettings),
            links = HomeGroupsLinks(this),
            undo = undoOffers,
            saves = feedback,
            scope = viewModelScope,
            gate = gridGate
        )
    )

    /** The grid area: layouts and their loads, edit mode, items, scrolling groups and quick buttons. */
    internal val grid = GridArea(
        GridAreaDeps(
            holder = areasHolder,
            grid = gridStorage,
            home = homeStorage,
            containers = containerStorage,
            links = HomeGridLinks(this),
            onboarding = { onboarding.items.completeLayoutOnOwnSave() },
            feedback = feedback,
            scope = viewModelScope,
            loadDispatcher = gridLoadDispatcher,
            reads = { isEveryLayoutRead ->
                homeReads.update {
                    it.copy(isGridRead = true, hasGridFailed = it.hasGridFailed || !isEveryLayoutRead)
                }
            },
            saves = { before -> widgetArea.release.releaseWidgetGroupsLeftOnSave(before) },
            gate = gridGate,
            opened = {
                loadContainers()
                loadWidgetSettings()
            }
        )
    )

    /** The onboarding: the welcome and its presets, the home app step, the gesture coach and the checklist. */
    internal val onboarding: OnboardingArea = OnboardingArea(
        OnboardingAreaDeps(
            holder = areasHolder,
            storage = OnboardingSettingsStorage(settingsRepository, systemSettings, drawerSettings, appearanceSettings),
            grid = gridStorage,
            home = homeStorage,
            groupPrefs = GroupSettingsPrefs(groupSettings),
            clockConfigs = clockConfigRepository,
            gridLinks = HomeOnboardingGridLinks(this),
            links = HomeOnboardingLinks(this),
            feedback = feedback,
            scope = viewModelScope,
            gate = gridGate
        )
    )

    /** The menus of the home: side panel toggles, settings, Customize and the apps list. */
    internal val menus = HomeMenuLogic(
        holder = areasHolder,
        prefs = HomeSettingsTogglePrefs(systemSettings, groupSettings, drawerSettings),
        drawer = drawerArea,
        closeFolder = { groups.folders.onFolderIntent(FolderViewIntent.CloseFolder) }
    )

    /** Opens apps, shortcuts and settings for the home. */
    internal val launcher = HomeLaunchLogic(AppRepositoryLaunchStorage(appRepository), feedback, viewModelScope)

    /** Apps, grid, quick button and onboarding. */
    val uiState: StateFlow<MainUiState> = areasHolder.mainState

    /** The clock area: clock looks and the clock editor. */
    val clockState: StateFlow<ClockUiState> = areasHolder.clockState

    /** The widget area: stacks, widget row, picker, popup and dots. */
    val widgetsState: StateFlow<WidgetsUiState> = areasHolder.widgetsState

    /** The groups area: app groups, favorites, folders and their dialogs and sheets. */
    val groupsState: StateFlow<GroupsUiState> = areasHolder.groupsState

    /** The appearance area: theme, font, colors, glass, icons, sheet handle, corners and header offset. */
    val appearanceState: StateFlow<AppearanceUiState> = areasHolder.appearanceState

    /** The wallpaper area: the background photo and its fit and adjustments. */
    val wallpaperState: StateFlow<WallpaperUiState> = areasHolder.wallpaperState

    /** The apps drawer area: open state, search, alphabet scrubber, list buttons and the gestures that open it. */
    val drawerState: StateFlow<DrawerUiState> = areasHolder.drawerState

    /** The system area: in-app update, release notes, hand mode and app version. */
    val systemState: StateFlow<SystemUiState> = areasHolder.systemState

    /** Every area as it is now. */
    internal val areas: HomeAreas
        get() = areasHolder.areas

    internal fun updateUiState(transform: (MainUiState) -> MainUiState) {
        updateAreas { it.copy(main = transform(it.main)) }
    }

    /** Changes several areas in one step: a view never sees one of them changed and the other not yet. */
    internal fun updateAreas(transform: (HomeAreas) -> HomeAreas) {
        areasHolder.updateAreas(transform)
    }

    /** Publishes the controller's current offer (or none) to [uiState]. */
    internal fun syncUndoState() = feedback.syncUndoState()

    val pendingWidgetId: Int
        get() = areasHolder.areas.widgets.pendingWidgetId

    var isUpdateInProgressOrDismissed: Boolean = false
        internal set

    init {
        clock.start()
        loadSettings()
        observeAppsFlow()
        // The groups and the widgets follow, once the saved layouts are on screen.
        grid.load.openHome()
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
            areasHolder.updateRaw { areas ->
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

    fun setShowUpdateAvailableDialog(visible: Boolean) = system.setShowUpdateAvailableDialog(visible)

    fun setShowUpdateDownloadedDialog(visible: Boolean) = system.setShowUpdateDownloadedDialog(visible)
}
