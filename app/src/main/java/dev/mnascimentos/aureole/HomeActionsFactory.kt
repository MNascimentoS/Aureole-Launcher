package dev.mnascimentos.aureole

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.extensions.onSearchQueryChanged
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.closeEditClockBottomSheet
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.dismissClockSaveHint
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.openEditClockBottomSheet
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.recordClockSize
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.resetClockSettings
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.updateClockAlignment
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.updateClockBackgroundColor
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.updateClockCardFill
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.updateClockCustomGreeting
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.updateClockDateFormat
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.updateClockFontBold
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.updateClockFontFamily
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.updateClockMessage
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.updateClockStyle
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.updateClockTextColor
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.updateClockTextSize
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.updateClockTimeFormat
import dev.mnascimentos.aureole.feature.home.components.containers.extensions.closeEditContainerDialog
import dev.mnascimentos.aureole.feature.home.components.containers.extensions.deleteContainerInstance
import dev.mnascimentos.aureole.feature.home.components.containers.extensions.markContainerTipsSeen
import dev.mnascimentos.aureole.feature.home.components.containers.extensions.openEditContainerDialog
import dev.mnascimentos.aureole.feature.home.components.containers.extensions.recordContainerSize
import dev.mnascimentos.aureole.feature.home.components.containers.extensions.removeAppFromContainer
import dev.mnascimentos.aureole.feature.home.components.containers.extensions.saveContainerModel
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.onFolderIntent
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.removeAppFromFolder
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.setAddAppToFolderDialogVisible
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.setRenameFolderDialogVisible
import dev.mnascimentos.aureole.feature.home.components.favorites.extensions.addAppsList
import dev.mnascimentos.aureole.feature.home.components.favorites.extensions.dismissFavoritePicker
import dev.mnascimentos.aureole.feature.home.components.favorites.extensions.setShowAllApps
import dev.mnascimentos.aureole.feature.home.components.favorites.extensions.setShowFavoritePicker
import dev.mnascimentos.aureole.feature.home.components.favorites.extensions.setShowLabels
import dev.mnascimentos.aureole.feature.home.components.favorites.extensions.toggleFavorite
import dev.mnascimentos.aureole.feature.home.components.favorites.extensions.updateContainerFavorites
import dev.mnascimentos.aureole.feature.home.components.favorites.extensions.updateFavoritePackages
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.onOnboardingSignal
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingSignal
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.closeContainerAppBottomSheet
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.closeContainerFolderBottomSheet
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.closeFolderAppBottomSheet
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.closeWidgetStackBottomSheet
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.dismissReleaseNotes
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.openContainerAppBottomSheet
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.openContainerFolderBottomSheet
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.openEditFolderForFolder
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.openFolderAppBottomSheet
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.openWidgetStackBottomSheet
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.toggleWidgetStackDots
import dev.mnascimentos.aureole.feature.home.components.quickbutton.extensions.onCloseQuickButtonAppearance
import dev.mnascimentos.aureole.feature.home.components.quickbutton.extensions.onCloseQuickButtonSettings
import dev.mnascimentos.aureole.feature.home.components.quickbutton.extensions.onCloseShortcutSelection
import dev.mnascimentos.aureole.feature.home.components.quickbutton.extensions.onOpenQuickButtonAppearance
import dev.mnascimentos.aureole.feature.home.components.quickbutton.extensions.onOpenQuickButtonSettings
import dev.mnascimentos.aureole.feature.home.components.quickbutton.extensions.onOpenShortcutSelection
import dev.mnascimentos.aureole.feature.home.components.quickbutton.extensions.onUpdateQuickButtonAppearance
import dev.mnascimentos.aureole.feature.home.components.quickbutton.extensions.onUpdateQuickButtonShortcuts
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.closeWidgetPopup
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.openWidgetPopup
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.removeWidgetWithUndo
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.reorderWidgetsWithUndo
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.setShowWidgetPicker
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.setShowWidgetResizeDialog
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.setTargetWidgetStackId
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.setWidgetRowHeight
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.startAddingWidgetGroup
import dev.mnascimentos.aureole.feature.home.extensions.changeFont
import dev.mnascimentos.aureole.feature.home.extensions.changePalette
import dev.mnascimentos.aureole.feature.home.extensions.launch
import dev.mnascimentos.aureole.feature.home.extensions.onUndo
import dev.mnascimentos.aureole.feature.home.extensions.onUndoExpired
import dev.mnascimentos.aureole.feature.home.extensions.setAllAppsDrawerOpen
import dev.mnascimentos.aureole.feature.home.extensions.setCustomizeLeaving
import dev.mnascimentos.aureole.feature.home.extensions.setShowCustomizeBottomSheet
import dev.mnascimentos.aureole.feature.home.grid.extensions.addClockAndEdit
import dev.mnascimentos.aureole.feature.home.grid.extensions.addGridItem
import dev.mnascimentos.aureole.feature.home.grid.extensions.addGridItemAndEdit
import dev.mnascimentos.aureole.feature.home.grid.extensions.cancelGridEditMode
import dev.mnascimentos.aureole.feature.home.grid.extensions.closeEditGridItem
import dev.mnascimentos.aureole.feature.home.grid.extensions.deleteGridItem
import dev.mnascimentos.aureole.feature.home.grid.extensions.dismissGridError
import dev.mnascimentos.aureole.feature.home.grid.extensions.enterGridEditMode
import dev.mnascimentos.aureole.feature.home.grid.extensions.moveChildInScrollView
import dev.mnascimentos.aureole.feature.home.grid.extensions.moveGridItem
import dev.mnascimentos.aureole.feature.home.grid.extensions.openAddContainerForParent
import dev.mnascimentos.aureole.feature.home.grid.extensions.removeChildFromScrollView
import dev.mnascimentos.aureole.feature.home.grid.extensions.removeGridItemWithUndo
import dev.mnascimentos.aureole.feature.home.grid.extensions.resetGridItems
import dev.mnascimentos.aureole.feature.home.grid.extensions.resizeChildInScrollView
import dev.mnascimentos.aureole.feature.home.grid.extensions.resizeGridItem
import dev.mnascimentos.aureole.feature.home.grid.extensions.saveGridEditMode
import dev.mnascimentos.aureole.feature.home.grid.extensions.setEditingGridItem
import dev.mnascimentos.aureole.feature.home.grid.extensions.setShowAddContainerDialog
import dev.mnascimentos.aureole.feature.home.grid.extensions.updateGridItemsOrientation
import dev.mnascimentos.aureole.feature.home.grid.extensions.updateScrollViewOrientation
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec
import dev.mnascimentos.aureole.feature.home.model.AllAppsOpenSource
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.homeAppLaunchRequest
import dev.mnascimentos.aureole.feature.settings.extensions.openAureoleSettings
import dev.mnascimentos.aureole.util.IntentUtils
import dev.mnascimentos.aureole.util.NotificationShade
import dev.mnascimentos.aureole.util.SystemNotificationShade

class HomeActionsFactory(
    private val context: Context,
    private val viewModel: HomeViewModel,
    private val appUpdateManager: AppUpdateManager,
    private val updateActivityResultLauncher: ActivityResultLauncher<IntentSenderRequest>,
    private val cachedAppUpdateInfo: AppUpdateInfo? = null,
    private val launchDefaultHomeRequest: (Intent) -> Unit = {},
) {
    /** Ponto de troca das notificações: os testes de gesto põem um registro no lugar da barra do sistema. */
    var notificationShade: NotificationShade = SystemNotificationShade

    fun createHomeActions(): HomeScreenActions {
        val baseActions = HomeScreenActions(
            onWidgetRowHeightChanged = { viewModel.setWidgetRowHeight(it) },
            onAddWidgetClick = { stackId ->
                viewModel.setTargetWidgetStackId(stackId)
                viewModel.setShowWidgetPicker(true)
            },
            onRemoveWidgetClick = { widgetId, stackId ->
                viewModel.removeWidgetWithUndo(widgetId, stackId)
            },
            onReorderWidgets = { newWidgets, stackId ->
                viewModel.reorderWidgetsWithUndo(newWidgets, stackId)
            },
            onAppClick = { appInfo -> viewModel.launch(homeAppLaunchRequest(appInfo)) },
            onLaunch = { viewModel.launch(it) },
            onExpandNotificationShade = { notificationShade.expand(context) },
            onFolderIntent = { viewModel.onFolderIntent(it) },
            onSetAddAppToFolderDialogVisible = { viewModel.setAddAppToFolderDialogVisible(it) },
            onSetRenameFolderDialogVisible = { viewModel.setRenameFolderDialogVisible(it) },
            onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
            onSettingsClick = { openSettings() },
            onAllAppsDrawerClose = { viewModel.setAllAppsDrawerOpen(false) },
            onAllAppsDrawerOpen = { viewModel.setAllAppsDrawerOpen(true) },
            onAllAppsDrawerOpenFromEdge = { viewModel.setAllAppsDrawerOpen(true, AllAppsOpenSource.EDGE) },
            onToggleFavorite = { pkg -> viewModel.toggleFavorite(pkg) },
            onToggleFavoriteWithContainer = { pkg, containerId -> viewModel.toggleFavorite(pkg, containerId) },
            onUpdateFavoritePackages = { containerId, pkgs -> handleUpdateFavoritePackages(containerId, pkgs) },
            onAppInfoClick = { app -> IntentUtils.openAppInfo(context, app.packageName) },
            onUninstallAppClick = { app -> IntentUtils.uninstallApp(context, app.packageName) },
            onOpenFavoritePicker = { containerId -> viewModel.setShowFavoritePicker(true, containerId) },
            onDismissFavoritePicker = { viewModel.dismissFavoritePicker() },
            onAddAppsList = { viewModel.addAppsList() },
            onAddClock = { viewModel.addClockAndEdit() },
            onSelectPalette = { name -> viewModel.changePalette(name) },
            onSelectFont = { name -> viewModel.changeFont(name) },
            onReloadSettings = { viewModel.loadSettings() },
            onDismissWidgetPicker = { viewModel.setShowWidgetPicker(false) },
            onDismissReleaseNotes = { viewModel.dismissReleaseNotes() },
            onOpenWidgetPopup = { id, y -> viewModel.openWidgetPopup(id, y) },
            onCloseWidgetPopup = { viewModel.closeWidgetPopup() },
            onOpenWidgetResizeDialog = { viewModel.setShowWidgetResizeDialog(true) },
            onCloseWidgetResizeDialog = { viewModel.closeWidgetPopup() },
            onResizeWidgetHeight = { viewModel.setWidgetRowHeight(it) },
            onStartInAppUpdate = createStartUpdateAction(),
            onCompleteInAppUpdate = { handleCompleteInAppUpdate() },
            onDismissUpdateDialog = { handleDismissUpdateDialog() }
        )

        val homeActions = attachGridActions(baseActions)
        val onboarding = OnboardingActionsFactory(context, viewModel, homeActions, launchDefaultHomeRequest)
        return homeActions.copy(onboarding = onboarding.createOnboardingActions())
    }

    private fun openSettings() {
        viewModel.onOnboardingSignal(OnboardingSignal.SETTINGS_OPENED)
        context.openAureoleSettings()
    }

    private fun attachGridActions(base: HomeScreenActions): HomeScreenActions {
        val gridBase = base.copy(
            onEnterGridEditMode = { viewModel.enterGridEditMode() },
            onCancelGridEditMode = { viewModel.cancelGridEditMode() },
            onSaveGridEditMode = { viewModel.saveGridEditMode() },
            onUpdateGridOrientation = { cols, rows -> viewModel.updateGridItemsOrientation(cols, rows) },
            onMoveGridItem = { id, col, row -> viewModel.moveGridItem(id, col, row) },
            onResizeGridItem = { id, colSpan, rowSpan -> viewModel.resizeGridItem(id, colSpan, rowSpan) },
            onResetGridItems = { viewModel.resetGridItems() },
            onOpenAddContainerDialog = { viewModel.setShowAddContainerDialog(true) },
            onCloseAddContainerDialog = { viewModel.setShowAddContainerDialog(false) },
            onAddGridItem = { type, widgetId, orientation ->
                viewModel.addGridItem(GridItemSpec(type = type, widgetId = widgetId, scrollOrientation = orientation))
            },
            onAddGridItemAndEdit = { type, orientation ->
                viewModel.addGridItemAndEdit(GridItemSpec(type = type, scrollOrientation = orientation))
            },
            onOpenEditGridItemDialog = { item -> viewModel.setEditingGridItem(item) },
            onCloseEditGridItemDialog = { viewModel.closeEditGridItem() },
            onDeleteGridItem = { id -> viewModel.deleteGridItem(id) },
            onRemoveGridItem = { id -> viewModel.removeGridItemWithUndo(id) },
            onDismissGridError = { viewModel.dismissGridError() },
            onAddWidgetGroup = { viewModel.startAddingWidgetGroup() },
            onUpdateScrollViewOrientation = { id, o -> viewModel.updateScrollViewOrientation(id, o) },
            onRemoveChildFromScrollView = { pId, cId -> viewModel.removeChildFromScrollView(pId, cId) },
            onMoveChildInScrollView = { pId, cId, moveUp -> viewModel.moveChildInScrollView(pId, cId, moveUp) },
            onResizeChildInScrollView = { pId, cId, cSpan, rSpan ->
                viewModel.resizeChildInScrollView(pId, cId, cSpan, rSpan)
            },
            onOpenAddContainerForParent = { pId -> viewModel.openAddContainerForParent(pId) },
            onOpenEditContainerDialog = { id -> viewModel.openEditContainerDialog(id) },
            onCloseEditContainerDialog = { panelId -> viewModel.closeEditContainerDialog(panelId) },
            onSaveContainerModel = { model -> viewModel.saveContainerModel(model) },
            onDeleteContainerInstance = { id -> viewModel.deleteContainerInstance(id) },
            onContainerTipsSeen = { viewModel.markContainerTipsSeen() },
            onContainerMeasured = { id, size -> viewModel.recordContainerSize(id, size) }
        )
        return attachContainerAndSheetActions(gridBase)
    }

    private fun attachContainerAndSheetActions(base: HomeScreenActions): HomeScreenActions {
        return base.copy(
            onOpenContainerAppBottomSheet = { app, panelId -> viewModel.openContainerAppBottomSheet(app, panelId) },
            onCloseContainerAppBottomSheet = { viewModel.closeContainerAppBottomSheet() },
            onOpenContainerFolderBottomSheet = { folder, panelId ->
                viewModel.openContainerFolderBottomSheet(folder, panelId)
            },
            onCloseContainerFolderBottomSheet = { viewModel.closeContainerFolderBottomSheet() },
            onOpenFolderAppBottomSheet = { app, folder -> viewModel.openFolderAppBottomSheet(app, folder) },
            onCloseFolderAppBottomSheet = { viewModel.closeFolderAppBottomSheet() },
            onOpenWidgetStackBottomSheet = { widgetId, stackId ->
                viewModel.openWidgetStackBottomSheet(widgetId, stackId)
            },
            onCloseWidgetStackBottomSheet = { viewModel.closeWidgetStackBottomSheet() },
            onToggleWidgetStackDots = { stackId -> viewModel.toggleWidgetStackDots(stackId) },
            onRemoveAppFromContainer = { panelId, pkg -> viewModel.removeAppFromContainer(panelId, pkg) },
            onRemoveAppFromFolder = { folderId, pkg -> viewModel.removeAppFromFolder(folderId, pkg) },
            onOpenEditFolderForFolder = { folder -> viewModel.openEditFolderForFolder(folder) },
            onChooseFavorites = { listId -> viewModel.setShowFavoritePicker(true, listId) },
            onSetShowAllApps = { listId, show -> viewModel.setShowAllApps(listId, show) },
            onSetShowLabels = { listId, show -> viewModel.setShowLabels(listId, show) },
            onOpenCustomizeBottomSheet = { viewModel.setShowCustomizeBottomSheet(true) },
            onCloseCustomizeBottomSheet = { viewModel.setShowCustomizeBottomSheet(false) },
            onCustomizeLeaving = { viewModel.setCustomizeLeaving(it) },
            onOpenEditClockBottomSheet = { clockId -> viewModel.openEditClockBottomSheet(clockId) },
            onCloseEditClockBottomSheet = { viewModel.closeEditClockBottomSheet() },
            onDismissClockSaveHint = { viewModel.dismissClockSaveHint() },
            onClockMeasured = { clockId, size -> viewModel.recordClockSize(clockId, size) },
            onUpdateClockStyle = { style -> viewModel.updateClockStyle(style) },
            onUpdateClockCustomGreeting = { greeting -> viewModel.updateClockCustomGreeting(greeting) },
            onUpdateClockMessage = { message -> viewModel.updateClockMessage(message) },
            onUpdateClockAlignment = { alignment -> viewModel.updateClockAlignment(alignment) },
            onUpdateClockFontFamily = { fontFamily -> viewModel.updateClockFontFamily(fontFamily) },
            onUpdateClockFontBold = { isBold -> viewModel.updateClockFontBold(isBold) },
            onUpdateClockTextSize = { size -> viewModel.updateClockTextSize(size) },
            onUpdateClockTimeFormat = { format -> viewModel.updateClockTimeFormat(format) },
            onUpdateClockDateFormat = { format -> viewModel.updateClockDateFormat(format) },
            onUpdateClockTextColor = { color -> viewModel.updateClockTextColor(color) },
            onUpdateClockBackgroundColor = { color -> viewModel.updateClockBackgroundColor(color) },
            onUpdateClockCardFill = { fill -> viewModel.updateClockCardFill(fill) },
            onResetClockSettings = { viewModel.resetClockSettings() },
            onOpenQuickButtonSettings = { id -> viewModel.onOpenQuickButtonSettings(id) },
            onCloseQuickButtonSettings = { viewModel.onCloseQuickButtonSettings() },
            onOpenQuickButtonAppearance = { viewModel.onOpenQuickButtonAppearance() },
            onCloseQuickButtonAppearance = { viewModel.onCloseQuickButtonAppearance() },
            onOpenShortcutSelection = { type -> viewModel.onOpenShortcutSelection(type) },
            onCloseShortcutSelection = { viewModel.onCloseShortcutSelection() },
            onUpdateQuickButtonAppearance = { app -> viewModel.onUpdateQuickButtonAppearance(app) },
            onUpdateQuickButtonShortcuts = { shortcuts -> viewModel.onUpdateQuickButtonShortcuts(shortcuts) },
            onUndo = { viewModel.onUndo() },
            onUndoExpired = { id -> viewModel.onUndoExpired(id) }
        )
    }

    private fun handleUpdateFavoritePackages(containerId: String?, pkgs: List<String>) {
        if (containerId != null) {
            viewModel.updateContainerFavorites(containerId, pkgs)
        } else {
            viewModel.updateFavoritePackages(pkgs)
        }
    }

    private fun handleCompleteInAppUpdate() {
        viewModel.setShowUpdateDownloadedDialog(visible = false)
        appUpdateManager.completeUpdate()
    }

    private fun handleDismissUpdateDialog() {
        viewModel.isUpdateInProgressOrDismissed = true
        viewModel.setShowUpdateAvailableDialog(visible = false)
        viewModel.setShowUpdateDownloadedDialog(visible = false)
    }

    private fun createStartUpdateAction(): () -> Unit = {
        viewModel.isUpdateInProgressOrDismissed = true
        viewModel.setShowUpdateAvailableDialog(visible = false)
        cachedAppUpdateInfo?.let { appUpdateInfo ->
            val updateType = if (appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) {
                AppUpdateType.FLEXIBLE
            } else {
                AppUpdateType.IMMEDIATE
            }
            val options = AppUpdateOptions.newBuilder(updateType).build()
            appUpdateManager.startUpdateFlowForResult(
                appUpdateInfo,
                updateActivityResultLauncher,
                options
            )
        }
    }
}
