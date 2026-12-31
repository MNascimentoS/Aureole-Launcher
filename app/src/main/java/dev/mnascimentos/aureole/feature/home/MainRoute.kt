package dev.mnascimentos.aureole.feature.home

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import dev.mnascimentos.aureole.HomeActionsFactory
import dev.mnascimentos.aureole.composable.LocalHomeAreaStates
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.ProvideHomeHandMode
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.onWidgetIdsReleased
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.refreshDefaultLauncherStatus
import dev.mnascimentos.aureole.feature.home.components.widgets.WidgetHostManager
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.cancelAddingWidgetGroup
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.releaseStrayWidgets
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.setPendingWidgetId
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.widgetIdsSafeToRelease
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.extensions.handleBackNavigation
import dev.mnascimentos.aureole.feature.home.model.HomeAreaStates
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.areasWith
import dev.mnascimentos.aureole.feature.home.model.isOverlayActive
import dev.mnascimentos.aureole.util.NotificationShade
import org.koin.compose.koinInject
import timber.log.Timber

@Composable
fun MainRoute(
    viewModel: HomeViewModel,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    appUpdateManager: AppUpdateManager,
    cachedAppUpdateInfo: AppUpdateInfo?
) {
    val context = LocalContext.current
    val mainState = viewModel.uiState.collectAsState()
    val uiState by mainState
    // Read as states, not values: one area does not redraw the home.
    val clock = viewModel.clockState.collectAsState()
    val widgets = viewModel.widgetsState.collectAsState()
    val groups = viewModel.groupsState.collectAsState()
    val appearance = viewModel.appearanceState.collectAsState()
    val wallpaper = viewModel.wallpaperState.collectAsState()
    val drawer = viewModel.drawerState.collectAsState()
    val system = viewModel.systemState.collectAsState()
    val areaStates = remember(clock, widgets, groups, appearance, wallpaper, drawer, system) {
        HomeAreaStates(clock, widgets, groups, appearance, wallpaper, drawer, system)
    }
    val isOverlayActive by remember(mainState, areaStates) {
        derivedStateOf { areaStates.areasWith(mainState.value).isOverlayActive }
    }

    BackHandler(enabled = isOverlayActive) {
        handleBackNavigation(viewModel.areas, viewModel)
    }

    val widgetHostManager = rememberWidgetHostManager(
        viewModel = viewModel,
        appWidgetHost = appWidgetHost,
        appWidgetManager = appWidgetManager
    )

    ReleaseWidgetIds(
        widgetsState = areaStates.widgets,
        appWidgetHost = appWidgetHost,
        safeToRelease = { ids -> viewModel.widgetIdsSafeToRelease(ids) },
        onReleased = viewModel::onWidgetIdsReleased
    )
    ReleaseStrayWidgetIds(
        release = { hostIds -> viewModel.releaseStrayWidgets { hostIds() } },
        appWidgetHost = appWidgetHost
    )

    val baseActions = rememberHomeActions(
        context = context,
        viewModel = viewModel,
        appUpdateManager = appUpdateManager,
        cachedAppUpdateInfo = cachedAppUpdateInfo
    )
    // Reconfiguring a widget needs the host and the activity, which live here.
    val homeActions = remember(baseActions, widgetHostManager, context) {
        baseActions.copy(
            onReconfigureWidget = { id -> (context as? Activity)?.let { widgetHostManager.reconfigureWidget(it, id) } }
        )
    }

    CompositionLocalProvider(
        LocalHomeUiState provides uiState,
        LocalHomeAreaStates provides areaStates,
        LocalHomeActions provides homeActions
    ) {
        ProvideHomeHandMode {
            MainScaffold(
                appWidgetHost = appWidgetHost,
                onWidgetSelected = { widgetHostManager.handleWidgetSelected(it) }
            )
        }
    }
}

/**
 * Groups and folders let go of widgets in the view model; the host, which lives here, deletes their ids. Only the
 * ones [safeToRelease] keeps (those no copy of the home holds) are deleted; the others just leave the queue.
 */
@Composable
private fun ReleaseWidgetIds(
    widgetsState: State<WidgetsUiState>,
    appWidgetHost: AppWidgetHost,
    safeToRelease: suspend (List<Int>) -> List<Int>,
    onReleased: (List<Int>) -> Unit
) {
    val ids = widgetsState.value.widgetIdsToRelease
    LaunchedEffect(ids) {
        if (ids.isEmpty()) return@LaunchedEffect
        safeToRelease(ids).forEach { appWidgetHost.deleteAppWidgetId(it) }
        onReleased(ids)
    }
}

/** Once per launch, after the home is read: the host deletes the ids nothing uses anymore. */
@Composable
private fun ReleaseStrayWidgetIds(
    release: suspend (() -> List<Int>) -> List<Int>,
    appWidgetHost: AppWidgetHost
) {
    LaunchedEffect(Unit) {
        release { appWidgetHost.appWidgetIds.toList() }.forEach { appWidgetHost.deleteAppWidgetId(it) }
    }
}

@Composable
private fun rememberWidgetHostManager(
    viewModel: HomeViewModel,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager
): WidgetHostManager {
    val initialManager = remember(viewModel, appWidgetHost, appWidgetManager) {
        WidgetHostManager(
            viewModel = viewModel,
            appWidgetHost = appWidgetHost,
            appWidgetManager = appWidgetManager
        )
    }

    val configureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        handleWidgetResult(result.resultCode, viewModel, appWidgetHost, appWidgetManager, initialManager)
    }

    val bindLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        handleWidgetResult(result.resultCode, viewModel, appWidgetHost, appWidgetManager, initialManager)
    }

    return remember(initialManager, configureLauncher, bindLauncher) {
        WidgetHostManager(
            viewModel = viewModel,
            appWidgetHost = appWidgetHost,
            appWidgetManager = appWidgetManager,
            launchWidgetConfigure = { intent -> configureLauncher.launch(intent) },
            launchWidgetBind = { intent -> bindLauncher.launch(intent) }
        )
    }
}

private fun handleWidgetResult(
    resultCode: Int,
    viewModel: HomeViewModel,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    manager: WidgetHostManager
) {
    val pendingWidgetId = viewModel.pendingWidgetId
    if (pendingWidgetId != -1) {
        if (resultCode == Activity.RESULT_OK) {
            val appWidgetInfo = appWidgetManager.getAppWidgetInfo(pendingWidgetId)
            manager.completeWidgetConfiguration(pendingWidgetId, appWidgetInfo)
        } else {
            appWidgetHost.deleteAppWidgetId(pendingWidgetId)
            viewModel.setPendingWidgetId(-1)
            viewModel.cancelAddingWidgetGroup()
        }
    }
}

@Composable
private fun rememberHomeActions(
    context: Context,
    viewModel: HomeViewModel,
    appUpdateManager: AppUpdateManager,
    cachedAppUpdateInfo: AppUpdateInfo?
): HomeScreenActions {
    val updateLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) {
            Timber.tag("MainRoute").w("In-app update flow failed or was cancelled by user: ${result.resultCode}")
        }
    }

    // Some vendors report RESULT_CANCELED even after the user accepts, so the role is re-checked instead.
    val defaultHomeLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { viewModel.refreshDefaultLauncherStatus() }
    val notificationShade = koinInject<NotificationShade>()

    return remember(
        context,
        viewModel,
        appUpdateManager,
        updateLauncher,
        cachedAppUpdateInfo,
        defaultHomeLauncher,
        notificationShade
    ) {
        HomeActionsFactory(
            context = context,
            viewModel = viewModel,
            appUpdateManager = appUpdateManager,
            updateActivityResultLauncher = updateLauncher,
            cachedAppUpdateInfo = cachedAppUpdateInfo,
            launchDefaultHomeRequest = { intent -> defaultHomeLauncher.launch(intent) }
        ).apply { this.notificationShade = notificationShade }.createHomeActions()
    }
}
