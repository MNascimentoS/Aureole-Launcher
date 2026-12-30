package dev.mnascimentos.aureole

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import dev.chrisbanes.haze.rememberHazeState
import dev.mnascimentos.aureole.core.data.LocalDataWiper
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryState
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.designsystem.palette.getPaletteByName
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDimens
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleThemeConfig
import dev.mnascimentos.aureole.core.designsystem.utils.LocalGlassLevel
import dev.mnascimentos.aureole.core.designsystem.utils.LocalHazeState
import dev.mnascimentos.aureole.core.designsystem.utils.motionCompositionContext
import dev.mnascimentos.aureole.core.lifecycle.MainLifecycleObserver
import dev.mnascimentos.aureole.core.lifecycle.MotionLifecycleObserver
import dev.mnascimentos.aureole.core.lifecycle.UpdateLifecycleObserver
import dev.mnascimentos.aureole.core.lifecycle.WidgetLifecycleObserver
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.MainRoute
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.isBlocking
import dev.mnascimentos.aureole.feature.home.extensions.setAllAppsDrawerOpen
import dev.mnascimentos.aureole.feature.home.extensions.showNotice
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.GestureExclusion
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.gestureExclusion
import dev.mnascimentos.aureole.feature.home.model.gestureExclusionRects
import dev.mnascimentos.aureole.feature.recovery.RecoveryViewModel
import dev.mnascimentos.aureole.feature.recovery.model.RecoveryActions
import dev.mnascimentos.aureole.feature.recovery.screens.RecoveryErrorScreen
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    internal val viewModel: HomeViewModel by viewModel()
    private val recoveryViewModel: RecoveryViewModel by viewModel()

    internal lateinit var appWidgetManager: AppWidgetManager
    internal lateinit var appWidgetHost: AppWidgetHost

    internal lateinit var appUpdateManager: AppUpdateManager
    internal var cachedAppUpdateInfo: AppUpdateInfo? = null
    private lateinit var mainObserver: MainLifecycleObserver

    /** The manifest handles rotation here (no recreation); the UI follows LocalConfiguration. */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (::mainObserver.isInitialized) mainObserver.onConfigurationChanged(newConfig)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        appWidgetManager = AppWidgetManager.getInstance(this)
        appWidgetHost = AppWidgetHost(this, APPWIDGET_HOST_ID)

        appUpdateManager = AppUpdateManagerFactory.create(this)

        lifecycle.addObserver(UpdateLifecycleObserver(appUpdateManager, viewModel) { cachedAppUpdateInfo = it })
        lifecycle.addObserver(WidgetLifecycleObserver(appWidgetHost) { wasInBackground = it })
        mainObserver = MainLifecycleObserver(this, viewModel) { wasInBackground = false }
        lifecycle.addObserver(mainObserver)
        lifecycle.addObserver(MotionLifecycleObserver(this))

        setupWindowAndBackHandling()
        setupContent()
    }

    private fun setupWindowAndBackHandling() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
            window.decorView.addOnLayoutChangeListener { view, _, _, _, _, _, _, _, _ ->
                applyGestureExclusion(view, viewModel.areas.gestureExclusion())
            }
        }
    }

    private fun updateGestureExclusion(exclusion: GestureExclusion) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        applyGestureExclusion(window.decorView, exclusion)
    }

    private fun applyGestureExclusion(view: View, exclusion: GestureExclusion) {
        if (view.width <= 0 || view.height <= 0) return
        val gestures = ViewCompat.getRootWindowInsets(view)?.getInsets(WindowInsetsCompat.Type.systemGestures())
        val edgeInset = (if (exclusion == GestureExclusion.LEFT_EDGE) gestures?.left else gestures?.right) ?: 0
        val rects = gestureExclusionRects(exclusion, view.width, view.height, edgeInset)
            .map { Rect(it.left, it.top, it.right, it.bottom) }
        ViewCompat.setSystemGestureExclusionRects(view, rects)
    }

    private fun setupContent() {
        setContent(parent = motionCompositionContext()) {
            val mainState = viewModel.uiState.collectAsState()
            // The main, clock, widget, groups, drawer and system areas are read only through the exclusion: a change
            // of them alone does not compose the root again; the appearance makes the theme.
            val clockState = viewModel.clockState.collectAsState()
            val widgetsState = viewModel.widgetsState.collectAsState()
            val groupsState = viewModel.groupsState.collectAsState()
            val drawerState = viewModel.drawerState.collectAsState()
            val systemState = viewModel.systemState.collectAsState()
            val appearance by viewModel.appearanceState.collectAsState()
            val exclusion by remember(mainState, clockState, widgetsState, groupsState, drawerState, systemState) {
                derivedStateOf {
                    HomeAreas(
                        main = mainState.value,
                        clock = clockState.value,
                        widgets = widgetsState.value,
                        groups = groupsState.value,
                        drawer = drawerState.value,
                        system = systemState.value
                    ).gestureExclusion()
                }
            }

            LaunchedEffect(exclusion) {
                updateGestureExclusion(exclusion)
            }

            MainActivityRootContent(appearance = appearance)
        }
    }

    @Composable
    private fun MainActivityRootContent(appearance: AppearanceUiState) {
        val hazeState = rememberHazeState()
        val isDarkTheme = isSystemInDarkTheme()
        val palette = getPaletteByName(appearance.selectedThemeName, isDarkTheme, appearance.manualSeedColor)

        CompositionLocalProvider(
            LocalHazeState provides hazeState,
            LocalGlassLevel provides appearance.glassLevel
        ) {
            AureoleLauncherTheme(
                config = AureoleThemeConfig(
                    darkTheme = isDarkTheme,
                    isDynamicWallpaperEnabled = appearance.isDynamicWallpaperEnabled,
                    aureoleColors = palette.colors,
                    aureoleFontName = appearance.selectedFontName,
                    aureoleDimens = AureoleDimens.forCornerRadius(appearance.cornerRadiusDp)
                        .withSheetHandleHidden(appearance.isSheetHandleHidden)
                )
            ) {
                RecoveryGate()
            }
        }
    }

    /** The error screen while the home could not be restored; the home otherwise, with the notice after a restore. */
    @Composable
    private fun RecoveryGate() {
        val recovery by recoveryViewModel.recoveryState.collectAsState()
        val recoveryUi by recoveryViewModel.uiState.collectAsState()
        if (recovery == DatabaseRecoveryState.Failed) {
            RecoveryErrorScreen(
                state = recoveryUi,
                actions = RecoveryActions(
                    onTryAgain = recoveryViewModel::onTryAgain,
                    onStartFresh = recoveryViewModel::onStartFresh
                )
            )
            return
        }
        LaunchedEffect(recovery) {
            if (recovery == DatabaseRecoveryState.Restored) {
                viewModel.showNotice(TextResource.fromResId(R.string.home_restored_notice))
                recoveryViewModel.onRestoredNoticeShown()
            }
        }
        MainRoute(
            viewModel = viewModel,
            appWidgetHost = appWidgetHost,
            appWidgetManager = appWidgetManager,
            appUpdateManager = appUpdateManager,
            cachedAppUpdateInfo = cachedAppUpdateInfo
        )
    }

    private var wasInBackground = false

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            val state = viewModel.uiState.value
            val drawer = viewModel.drawerState.value
            if (wasInBackground) {
                viewModel.setAllAppsDrawerOpen(false)
                wasInBackground = false
            } else if (state.onboarding.isBlocking) {
                return
            } else if (drawer.homeButtonOpensAllApps) {
                viewModel.setAllAppsDrawerOpen(!drawer.isAllAppsDrawerOpen)
            } else {
                viewModel.setAllAppsDrawerOpen(false)
            }
        }
    }

    companion object {
        private const val APPWIDGET_HOST_ID = LocalDataWiper.APPWIDGET_HOST_ID
    }
}
