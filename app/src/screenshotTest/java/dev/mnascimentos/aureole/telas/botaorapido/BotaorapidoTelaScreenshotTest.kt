/**
 * Botão rápido.
 *
 * @en Quick button
 * @area home
 * @paisagem
 */
package dev.mnascimentos.aureole.telas.botaorapido

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.core.data.model.QuickButtonModel
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.quickbutton.QuickButtonSettingsBottomSheet
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import dev.mnascimentos.aureole.fixtures.HomeBehindCase
import dev.mnascimentos.aureole.fixtures.HomeFixtureAreas
import dev.mnascimentos.aureole.fixtures.withLeftHanded

/** Menu do botão rápido: seção com atalho e aparência, Remover por último. */
@Composable
private fun QuickButtonSettingsCase(isLeftHanded: Boolean) {
    val uiState = MainUiState(activeQuickButtonModel = QuickButtonModel())
    HomeBehindCase(uiState, areas = HomeFixtureAreas().withLeftHanded(isLeftHanded)) {
        QuickButtonSettingsBottomSheet(uiState = uiState, actions = createDefaultHomeScreenActions(), onDismissRequest = {})
    }
}

/**
 * Padrão.
 *
 * @en Default
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun PadraoScreenshotTest() = QuickButtonSettingsCase(isLeftHanded = false)

/**
 * Canhoto.
 *
 * @en Left-handed
 */
@PreviewTest
@AureolePreview
@Composable
private fun CanhotoScreenshotTest() = QuickButtonSettingsCase(isLeftHanded = true)
