/**
 * Personalizar.
 *
 * @en Customize
 * @area home
 * @paisagem
 * @excecao customize-screen-refactor D-26
 */
package dev.mnascimentos.aureole.telas.personalizar

import dev.mnascimentos.aureole.core.designsystem.utils.LocalHazeState
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.core.designsystem.components.AureoleOverlayBackdrop
import dev.mnascimentos.aureole.core.designsystem.model.rememberAureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.overlays.CustomizeBottomSheet
import dev.mnascimentos.aureole.feature.home.components.overlays.CustomizeOverlay
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeOverlayParams
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizePage
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeSheetOptions
import dev.mnascimentos.aureole.feature.settings.components.SettingsAreaOverlay
import dev.mnascimentos.aureole.feature.settings.model.AreaSheetFrame
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import dev.mnascimentos.aureole.feature.settings.model.SettingsAreaRequest
import dev.mnascimentos.aureole.feature.settings.model.SettingsScreenActions
import dev.mnascimentos.aureole.feature.settings.model.SettingsUiState
import dev.mnascimentos.aureole.fixtures.HomeBehindCase
import dev.mnascimentos.aureole.fixtures.createSampleHomeData

/** O Customize aberto em [page]: as linhas ou "Adicionar widgets". */
@Composable
private fun CustomizeCase(
    isLeftHanded: Boolean,
    page: CustomizePage = CustomizePage.MAIN,
    addItem: CustomizeAddItem? = null
) {
    val sampleData = createSampleHomeData()
    val uiState = sampleData.uiState.copy(isLeftHandedMode = isLeftHanded)
    HomeBehindCase(uiState) {
        CustomizeBottomSheet(
            uiState = uiState,
            actions = sampleData.actions,
            onDismissRequest = {},
            options = CustomizeSheetOptions(initialPage = page, initialAddItem = addItem)
        )
    }
}

/**
 * Uma área das Configurações como página da folha do Customize (D-50). O print é de uma composição só: a área vem antes
 * da folha, para a página já estar nela.
 */
@Composable
private fun CustomizeAreaCase(area: SettingsArea) {
    val sampleData = createSampleHomeData()
    val state = rememberAureoleEditOverlayState()
    val frame = remember(state) { AreaSheetFrame(state = state, onDismissed = {}) }
    HomeBehindCase(sampleData.uiState) {
        AureoleOverlayBackdrop(hazeState = LocalHazeState.current, modifier = Modifier.fillMaxSize())
        SettingsAreaOverlay(
            request = SettingsAreaRequest(area = area, onClosed = {}, frame = frame),
            uiState = SettingsUiState(
                selectedThemeName = sampleData.uiState.selectedThemeName,
                selectedFontName = sampleData.uiState.selectedFontName
            ),
            actions = SettingsScreenActions()
        )
        CustomizeOverlay(
            uiState = sampleData.uiState,
            actions = sampleData.actions,
            params = CustomizeOverlayParams(isVisible = true, onHide = {}, onOpenPage = {}, frame = frame),
            state = state
        )
    }
}

/**
 * Padrão.
 *
 * As cinco linhas: Layout, Aparência, Comportamento, Adicionar widgets à home e Configurações.
 *
 * @en Default
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun PadraoScreenshotTest() = CustomizeCase(isLeftHanded = false)

/**
 * Canhoto.
 *
 * As linhas espelhadas: ícone à direita, chevron à esquerda.
 *
 * @en Left-handed
 */
@PreviewTest
@AureolePreview
@Composable
private fun CanhotoScreenshotTest() = CustomizeCase(isLeftHanded = true)

/**
 * Aparência.
 *
 * A lista de Configurações › Aparência aberta pela linha, na mesma folha.
 *
 * @en Appearance
 */
@PreviewTest
@AureolePreview
@Composable
private fun AppearanceScreenshotTest() = CustomizeAreaCase(SettingsArea.APPEARANCE)

/**
 * Comportamento.
 *
 * A lista de Configurações › Comportamento aberta pela linha, na mesma folha.
 *
 * @en Behavior
 */
@PreviewTest
@AureolePreview
@Composable
private fun BehaviorScreenshotTest() = CustomizeAreaCase(SettingsArea.BEHAVIOR)

/**
 * Adicionar widgets.
 *
 * A tela "Add widgets" com "Relógios e sistema" e "Apps e pastas".
 *
 * @en Add widgets
 */
@PreviewTest
@AureolePreview
@Composable
private fun AddWidgetsScreenshotTest() = CustomizeCase(isLeftHanded = false, page = CustomizePage.ADD_WIDGETS)

/**
 * Adicionar.
 *
 * A action sheet do Relógio aberta sobre a tela "Add widgets" desfocada, com a prévia e "Adicionar à tela".
 *
 * @en Add
 */
@PreviewTest
@AureolePreview
@Composable
private fun AdicionarScreenshotTest() = CustomizeCase(
    isLeftHanded = false,
    page = CustomizePage.ADD_WIDGETS,
    addItem = CustomizeAddItem.CLOCK
)
