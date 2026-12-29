package dev.mnascimentos.aureole.fixtures

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.mnascimentos.aureole.core.designsystem.components.AureoleOverlayBackdrop
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.previewBlurSource
import dev.mnascimentos.aureole.feature.backup.model.BackupSheetParams
import dev.mnascimentos.aureole.feature.settings.components.SettingsSheetHost
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import dev.mnascimentos.aureole.feature.settings.model.SettingsScreenActions
import dev.mnascimentos.aureole.feature.settings.model.SettingsSheet
import dev.mnascimentos.aureole.feature.settings.model.SettingsSheetHostParams
import dev.mnascimentos.aureole.feature.settings.model.SettingsUiState
import dev.mnascimentos.aureole.feature.settings.screens.SettingsRootScreen

/** A raiz dos ajustes sozinha, com [uiState]. */
@Composable
internal fun SettingsRootCase(uiState: SettingsUiState = SettingsUiState()) = OrientedCase {
    AureoleLauncherTheme {
        SettingsRootScreen(
            uiState = uiState,
            onNavigateToBehavior = {},
            onNavigateToAppearance = {},
            onNavigateToAdvanced = {}
        )
    }
}

/**
 * A raiz dos ajustes com [sheet] aberta por cima, como o usuário vê (sem `@PreviewTest`). Com [themedIconsPreview] a
 * prévia de "Ícones temáticos" já está acima da lista da Aparência.
 */
@Composable
internal fun SettingsSheetCase(
    sheet: SettingsSheet,
    uiState: SettingsUiState = SettingsUiState(),
    scroll: Int = 0,
    themedIconsPreview: Boolean = false,
    backup: BackupSheetParams = BackupSheetParams()
) = OrientedCase { SettingsSheetContent(sheet, uiState, scroll, themedIconsPreview, backup) }

/** O mesmo que [SettingsSheetCase], sem o [OrientedCase], para quem já está dentro de um. */
@Composable
internal fun SettingsSheetContent(
    sheet: SettingsSheet,
    uiState: SettingsUiState = SettingsUiState(),
    scroll: Int = 0,
    themedIconsPreview: Boolean = false,
    backup: BackupSheetParams = BackupSheetParams()
) {
    AureoleLauncherTheme {
        SettingsSheetHost(
            params = SettingsSheetHostParams(
                uiState = uiState,
                actions = SettingsScreenActions(),
                onNavigateToLicenses = {},
                initialSheet = sheet,
                initialScroll = scroll,
                initialThemedIconsPreview = themedIconsPreview,
                backup = backup
            )
        ) { onOpenArea ->
            SettingsRootScreen(
                uiState = uiState,
                onNavigateToBehavior = { onOpenArea(SettingsArea.BEHAVIOR) },
                onNavigateToAppearance = { onOpenArea(SettingsArea.APPEARANCE) },
                onNavigateToAdvanced = { onOpenArea(SettingsArea.ADVANCED) }
            )
        }
    }
}

/**
 * [content] por cima de [behind] borrado, com um só scrim entre os dois, como o `Sobre`:
 * a tela de onde [content] é aberto aparece atrás dele. [content] não desenha scrim próprio.
 */
@Composable
internal fun BlurredBehindCase(behind: @Composable () -> Unit, content: @Composable () -> Unit) = OrientedCase {
    AureoleLauncherTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize().previewBlurSource()) { behind() }
            AureoleOverlayBackdrop(hazeState = null, modifier = Modifier.fillMaxSize(), scrimsPreview = true)
            content()
        }
    }
}
