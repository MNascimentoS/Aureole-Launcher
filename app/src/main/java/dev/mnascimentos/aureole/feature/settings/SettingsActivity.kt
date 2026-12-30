package dev.mnascimentos.aureole.feature.settings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.mnascimentos.aureole.composable.sheets.SheetReveal
import dev.mnascimentos.aureole.core.designsystem.palette.getPaletteByName
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDimens
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleThemeConfig
import dev.mnascimentos.aureole.core.designsystem.utils.motionCompositionContext
import dev.mnascimentos.aureole.core.lifecycle.MotionLifecycleObserver
import dev.mnascimentos.aureole.core.lifecycle.SettingsLifecycleObserver
import dev.mnascimentos.aureole.feature.backup.BackupViewModel
import dev.mnascimentos.aureole.feature.backup.rememberBackupSheetParams
import dev.mnascimentos.aureole.feature.settings.extensions.applySettingsCloseTransition
import dev.mnascimentos.aureole.feature.settings.extensions.canRevealSettings
import dev.mnascimentos.aureole.feature.settings.extensions.stopShowingWhatIsUnder
import dev.mnascimentos.aureole.feature.settings.screens.SettingsRoute
import org.koin.androidx.viewmodel.ext.android.viewModel

class SettingsActivity : ComponentActivity() {

    private val viewModel: SettingsViewModel by viewModel()
    private val backupViewModel: BackupViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        lifecycle.addObserver(SettingsLifecycleObserver(viewModel))
        lifecycle.addObserver(MotionLifecycleObserver(this))

        applySettingsCloseTransition()
        // Grows in only when it opens: recreated (a rotation), it is already there.
        val growsIn = savedInstanceState == null && canRevealSettings

        setContent(parent = motionCompositionContext()) {
            val uiState by viewModel.uiState.collectAsState()

            val isDarkTheme = isSystemInDarkTheme()
            val palette = getPaletteByName(uiState.selectedThemeName, isDarkTheme, uiState.manualSeedColor)
            AureoleLauncherTheme(
                config = AureoleThemeConfig(
                    darkTheme = isDarkTheme,
                    isDynamicWallpaperEnabled = uiState.isDynamicWallpaperEnabled,
                    aureoleColors = palette.colors,
                    aureoleFontName = uiState.selectedFontName,
                    aureoleDimens = AureoleDimens.forCornerRadius(uiState.cornerRadiusDp)
                        .withSheetHandleHidden(uiState.isSheetHandleHidden)
                )
            ) {
                LaunchedEffect(uiState.shouldFinishActivity) {
                    if (uiState.shouldFinishActivity) {
                        viewModel.onActivityFinishedHandled()
                        finish()
                    }
                }

                SheetReveal(isVisible = true, startsHidden = growsIn, onShown = ::stopShowingWhatIsUnder) {
                    SettingsRoute(
                        uiState = uiState,
                        viewModel = viewModel,
                        onFinish = { finish() },
                        // A restore that worked goes back to the home, which shows the "restored" notice.
                        backup = rememberBackupSheetParams(backupViewModel, onRestored = { finish() })
                    )
                }
            }
        }
    }

    override fun finish() {
        super.finish()
        applySettingsCloseTransition()
    }
}
