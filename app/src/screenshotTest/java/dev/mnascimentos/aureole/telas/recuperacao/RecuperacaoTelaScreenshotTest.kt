/**
 * Erro ao atualizar a home.
 *
 * @en Home update error
 * @area home
 * @paisagem
 */
package dev.mnascimentos.aureole.telas.recuperacao

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.recovery.model.RecoveryActions
import dev.mnascimentos.aureole.feature.recovery.model.RecoveryUiState
import dev.mnascimentos.aureole.feature.recovery.screens.RecoveryErrorScreen
import dev.mnascimentos.aureole.fixtures.OrientedCase

/**
 * Padrão.
 *
 * Tela cheia "Your home couldn't be updated" com "Try again" e "Start fresh".
 *
 * @en Default
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun PadraoScreenshotTest() = OrientedCase {
    AureoleLauncherTheme {
        RecoveryErrorScreen(
            state = RecoveryUiState(),
            actions = RecoveryActions(onTryAgain = {}, onStartFresh = {})
        )
    }
}
