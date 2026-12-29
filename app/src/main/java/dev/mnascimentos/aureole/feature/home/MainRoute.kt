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
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.ProvideHomeAreaStates
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.onWidgetIdsReleased
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.refreshDefaultLauncherStatus
import dev.mnascimentos.aureole.feature.home.components.widgets.WidgetHostManager
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.cancelAddingWidgetGroup
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.setPendingWidgetId
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.extensions.handleBackNavigation
import dev.mnascimentos.aureole.feature.home.model.HomeAreaStates
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.areasWith
import dev.mnascimentos.aureole.feature.home.model.isOverlayActive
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
    val areaStates = collectHomeAreaStates(viewModel)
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

    ReleaseWidgetIds(widgetsState = areaStates.widgets, appWidgetHost = appWidgetHost, viewModel = viewModel)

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
        LocalHomeActions provides homeActions
    ) {
        ProvideHomeAreaStates(areaStates) {
            MainScaffold(
                appWidgetHost = appWidgetHost,
                onWidgetSelected = { widgetHostManager.handleWidgetSelected(it) }
            )
        }
    }
}

/** Every area flow of [viewModel] as a state, read here as states, not values: one area does not redraw the home. */
@Composable
private fun collectHomeAreaStates(viewModel: HomeViewModel): HomeAreaStates {
    val clock = viewModel.clockState.collectAsState()
    val widgets = viewModel.widgetsState.collectAsState()
    val groups = viewModel.groupsState.collectAsState()
    val appearance = viewModel.appearanceState.collectAsState()
    val wallpaper = viewModel.wallpaperState.collectAsState()
    val drawer = viewModel.drawerState.collectAsState()
    val system = viewModel.systemState.collectAsState()
    return remember(clock, widgets, groups, appearance, wallpaper, drawer, system) {
        HomeAreaStates(clock, widgets, groups, appearance, wallpaper, drawer, system)
    }
}

/** Folders let go of widgets in the view model; the host, which lives here, deletes their ids. */
@Composable
private fun ReleaseWidgetIds(
    widgetsState: State<WidgetsUiState>,
    appWidgetHost: AppWidgetHost,
    viewModel: HomeViewModel
) {
    val ids = widgetsState.value.widgetIdsToRelease
    LaunchedEffect(ids) {
        if (ids.isEmpty()) return@LaunchedEffect
        ids.forEach { appWidgetHost.deleteAppWidgetId(it) }
        viewModel.onWidgetIdsReleased(ids)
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

    return remember(context, viewModel, appUpdateManager, updateLauncher, cachedAppUpdateInfo, defaultHomeLauncher) {
        HomeActionsFactory(
            context = context,
            viewModel = viewModel,
            appUpdateManager = appUpdateManager,
            updateActivityResultLauncher = updateLauncher,
            cachedAppUpdateInfo = cachedAppUpdateInfo,
            launchDefaultHomeRequest = { intent -> defaultHomeLauncher.launch(intent) }
        ).createHomeActions()
    }
}
