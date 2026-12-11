/**
 * Personalizar.
 *
 * @en Customize
 * @area home
 * @paisagem
 * @excecao customize-screen-refactor D-26
 */
package dev.mnascimentos.aureole.telas.personalizar

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.overlays.CustomizeBottomSheet
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizePage
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeSheetOptions
import dev.mnascimentos.aureole.feature.settings.components.SettingsAppearanceOverlay
import dev.mnascimentos.aureole.feature.settings.model.SettingsScreenActions
import dev.mnascimentos.aureole.feature.settings.model.SettingsUiState
import dev.mnascimentos.aureole.fixtures.HomeBehindCase
import dev.mnascimentos.aureole.fixtures.createSampleHomeData

/** O Customize com a página [page] na frente; a Appearance é a das Configurações, com o estado de exemplo (D-25). */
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
            options = CustomizeSheetOptions(
                initialPage = page,
                initialAddItem = addItem,
                appearance = { request ->
                    SettingsAppearanceOverlay(
                        isOpen = request.isOpen,
                        uiState = SettingsUiState(
                            selectedThemeName = uiState.selectedThemeName,
                            selectedFontName = uiState.selectedFontName,
                            isLeftHandedMode = isLeftHanded
                        ),
                        actions = SettingsScreenActions(),
                        onClosed = request.onClosed
                    )
                }
            )
        )
    }
}

/**
 * Padrão.
 *
 * "Ajustar" com as quatro linhas: Layout, Aparência, Adicionar widgets à home e Configurações.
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
 * A lista de Configurações › Aparência aberta pela linha, com a mini-home acima.
 *
 * @en Appearance
 */
@PreviewTest
@AureolePreview
@Composable
private fun AppearanceScreenshotTest() = CustomizeCase(isLeftHanded = false, page = CustomizePage.APPEARANCE)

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
