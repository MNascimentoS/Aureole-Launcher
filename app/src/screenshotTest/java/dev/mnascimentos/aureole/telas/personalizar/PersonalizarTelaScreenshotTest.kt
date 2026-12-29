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
import android.content.res.Configuration
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDimens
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
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddWidgetsOptions
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.HubGlass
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

/** O Customize aberto em [page]: as linhas ou o Hub de widgets. */
@Composable
private fun CustomizeCase(
    isLeftHanded: Boolean,
    page: CustomizePage = CustomizePage.MAIN,
    addItem: CustomizeAddItem? = null
) {
    val sampleData = createSampleHomeData()
    val uiState = sampleData.uiState.copy(isLeftHandedMode = isLeftHanded)
    HomeBehindCase(uiState, areas = sampleData.areas) {
        CustomizeBottomSheet(
            uiState = uiState,
            actions = sampleData.actions,
            onDismissRequest = {},
            options = CustomizeSheetOptions(initialPage = page, initialAddItem = addItem)
        )
    }
}

/** O Hub de widgets aberto como [hub] pede; [dimens] troca o "Border" do usuário. */
@Composable
private fun HubCase(
    hub: AddWidgetsOptions = AddWidgetsOptions(),
    isLeftHanded: Boolean = false,
    dimens: AureoleDimens? = null
) {
    val sampleData = createSampleHomeData()
    val uiState = sampleData.uiState.copy(isLeftHandedMode = isLeftHanded)
    HomeBehindCase(uiState, dimens = dimens, areas = sampleData.areas) {
        CustomizeBottomSheet(
            uiState = uiState,
            actions = sampleData.actions,
            onDismissRequest = {},
            options = CustomizeSheetOptions(initialPage = CustomizePage.ADD_WIDGETS, addWidgets = hub)
        )
    }
}

/** Celular estreito (384 dp, o Galaxy Ultra) em português, onde os nomes e as frases são mais longos. */
@Preview(
    name = "Dark Mode 384 pt-BR",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    backgroundColor = 0xFF12181D,
    widthDp = NARROW_WIDTH_DP,
    heightDp = NARROW_HEIGHT_DP,
    locale = "pt-rBR"
)
private annotation class NarrowPtPreview

/** O mesmo celular estreito em inglês. */
@Preview(
    name = "Dark Mode 384 EN",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    backgroundColor = 0xFF12181D,
    widthDp = NARROW_WIDTH_DP,
    heightDp = NARROW_HEIGHT_DP
)
private annotation class NarrowEnPreview

/** Celular baixo, onde os seis cards não cabem e a lista rola de verdade. */
@Preview(
    name = "Dark Mode Short",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    backgroundColor = 0xFF12181D,
    widthDp = SHORT_WIDTH_DP,
    heightDp = SHORT_HEIGHT_DP
)
private annotation class ShortPreview

private const val SHORT_WIDTH_DP = 411
private const val SHORT_HEIGHT_DP = 560
private const val NARROW_WIDTH_DP = 384
private const val NARROW_HEIGHT_DP = 824
private const val HUB_HALF_WAY = 0.5f
private const val PREVIEW_SEED = 7
private val HUB_SCROLLED = 400.dp

/**
 * Uma área das Configurações como página da folha do Customize. O print é de uma composição só: a área vem antes
 * da folha, para a página já estar nela.
 */
@Composable
private fun CustomizeAreaCase(area: SettingsArea) {
    val sampleData = createSampleHomeData()
    val state = rememberAureoleEditOverlayState()
    val frame = remember(state) { AreaSheetFrame(state = state, onDismissed = {}) }
    HomeBehindCase(sampleData.uiState, areas = sampleData.areas) {
        AureoleOverlayBackdrop(hazeState = LocalHazeState.current, modifier = Modifier.fillMaxSize())
        SettingsAreaOverlay(
            request = SettingsAreaRequest(area = area, onClosed = {}, frame = frame),
            uiState = SettingsUiState(
                selectedThemeName = sampleData.appearance.selectedThemeName,
                selectedFontName = sampleData.appearance.selectedFontName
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
 * As cinco linhas: Layout, Aparência, Comportamento, Hub de widgets e Configurações.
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
 * Hub de widgets.
 *
 * O Hub no topo: o título abaixo do header offset, "Relógios e sistema" e "Apps e pastas", cada card com o "+" e o
 * link "Ver detalhes".
 *
 * @en Widget hub
 */
@PreviewTest
@AureolePreview
@Composable
private fun AddWidgetsScreenshotTest() = CustomizeCase(isLeftHanded = false, page = CustomizePage.ADD_WIDGETS)

/**
 * Prévia do item.
 *
 * O popup do Relógio sobre o Hub desfocado: a prévia em cima e o card preso embaixo, com a alça, o nome, a frase e
 * o "+".
 *
 * @en Item preview
 */
@PreviewTest
@AureolePreview
@Composable
private fun AdicionarScreenshotTest() = CustomizeCase(
    isLeftHanded = false,
    page = CustomizePage.ADD_WIDGETS,
    addItem = CustomizeAddItem.CLOCK
)

/**
 * Hub rolado.
 *
 * A lista rolada até o fim num celular baixo: o título preso no topo, com a faixa atrás dele.
 *
 * @en Widget hub scrolled
 */
@PreviewTest
@ShortPreview
@Composable
private fun HubRoladoScreenshotTest() = HubCase(AddWidgetsOptions(initialScroll = HUB_SCROLLED))

/**
 * Hub subindo.
 *
 * Um quadro do meio da subida: o Hub a meio caminho do seu lugar.
 *
 * @en Widget hub rising
 */
@PreviewTest
@AureolePreview
@Composable
private fun HubSubidaScreenshotTest() = HubCase(AddWidgetsOptions(frozenProgress = HUB_HALF_WAY))

/**
 * Hub em 384 dp.
 *
 * O celular estreito, em português e em inglês: nome com o selo de tamanho e frase de cada card.
 *
 * @en Widget hub at 384 dp
 */
@PreviewTest
@NarrowPtPreview
@NarrowEnPreview
@Composable
private fun HubEstreitoScreenshotTest() = HubCase()

/**
 * Hub canhoto.
 *
 * Os cards espelhados: o "+" e o selo de tamanho à esquerda, "See details" à direita e o chevron na ponta esquerda.
 *
 * @en Widget hub left-handed
 */
@PreviewTest
@AureolePreview
@Composable
private fun HubCanhotoScreenshotTest() = HubCase(isLeftHanded = true)

/**
 * Hub com raio 0.
 *
 * Os cards e a faixa do título com cantos retos.
 *
 * @en Widget hub with zero radius
 */
@PreviewTest
@AureolePreview
@Composable
private fun HubRaioZeroScreenshotTest() = HubCase(dimens = AureoleDimens.forCornerRadius(0))

/**
 * Hub sem vidro.
 *
 * "Cards and glass" desligado: os cards lisos, iguais aos de com vidro.
 *
 * @en Widget hub without glass
 */
@PreviewTest
@AureolePreview
@Composable
private fun HubSolidoScreenshotTest() = HubCase(AddWidgetsOptions(glass = HubGlass(isEnabled = false)))

/**
 * Prévia sem vidro.
 *
 * O popup do Relógio com "Cards and glass" desligado: o card sólido.
 *
 * @en Item preview without glass
 */
@PreviewTest
@AureolePreview
@Composable
private fun HubPreviaSolidaScreenshotTest() = HubCase(
    AddWidgetsOptions(glass = HubGlass(isEnabled = false), initialSelected = CustomizeAddItem.CLOCK)
)

/**
 * Prévia com apps sorteados.
 *
 * O popup do Grupo de apps: três apps sorteados dos instalados e a pasta com um ícone sorteado, com semente fixa.
 *
 * @en Item preview with drawn apps
 */
@PreviewTest
@AureolePreview
@Composable
private fun HubPreviaAppsScreenshotTest() = HubCase(
    AddWidgetsOptions(initialSelected = CustomizeAddItem.CONTAINER, previewSeed = PREVIEW_SEED)
)
