/**
 * Fonte e cor do relógio.
 *
 * @en Clock font and color
 * @area home
 * @paisagem
 */
package dev.mnascimentos.aureole.telas.relogioseletor

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.composable.sheets.ComponentColorSheet
import dev.mnascimentos.aureole.composable.sheets.ComponentFontSheet
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorOptions
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.composable.sheets.model.ComponentFontOptions
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.model.FONT_KEY_LAUNCHER
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.EditClockPreviewCard
import dev.mnascimentos.aureole.feature.home.components.clock.EditClockTextSizeSection
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.fixtures.HomeBehindCase
import dev.mnascimentos.aureole.fixtures.createSampleHomeData

/** O relógio sendo editado, nítido acima da sheet (RF-03). */
@Composable
private fun ClockPreview(uiState: MainUiState): @Composable BoxScope.() -> Unit = {
    EditClockPreviewCard(uiState = uiState, tempCustomGreeting = "")
}

/**
 * Seletor de fonte do relógio sobre a home borrada, com a prévia e o logo dos ajustes (chock-refactor RF-02 a RF-04);
 * negrito ligado ou desligado é o mesmo layout (D-18). "Tamanho do texto" entre o peso e o divider
 * (clock-round-10-2 RF-06, RF-12); com [isLarge], "Grande" sem espaço para crescer mostra o aviso (RF-10).
 */
@Composable
private fun FontCase(isExpanded: Boolean, isLarge: Boolean = false) {
    val uiState = createSampleHomeData().uiState
    HomeBehindCase(uiState) {
        ComponentFontSheet(
            selectedFontName = FONT_KEY_LAUNCHER,
            onFontSelected = {},
            onDismissRequest = {},
            options = ComponentFontOptions(
                title = "Clock font",
                subtitle = null,
                sectionLabel = "Clock font",
                sample = "16:16",
                isBold = false,
                onBoldChange = {},
                preview = ClockPreview(uiState),
                onSettingsClick = {},
                startsExpanded = isExpanded,
                boldLabel = "Clock weight",
                extraSection = {
                    EditClockTextSizeSection(
                        selectedKey = if (isLarge) "LARGE" else "MEDIUM",
                        onSelect = {},
                        showsNoRoom = isLarge
                    )
                }
            )
        )
    }
}

/**
 * Fonte.
 *
 * @en Font
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun PadraoScreenshotTest() = FontCase(isExpanded = false)

/**
 * Fonte expandida.
 *
 * RF-F2: o seletor de fonte expandido chega ao teto de 0,9 da tela; aqui com "Grande" escolhido e o aviso "Sem
 * espaço para crescer" (clock-round-10-2 RF-10).
 *
 * @en Font expanded
 */
@PreviewTest
@AureolePreview
@Composable
private fun ExpandidoScreenshotTest() = FontCase(isExpanded = true, isLarge = true)

/**
 * Cor.
 *
 * Seletor de cor do cartão solto, com o cartão "Nenhuma" escolhido; o de cor do texto tem o mesmo layout (D-18).
 *
 * @en Color
 */
@PreviewTest
@AureolePreview
@Composable
private fun CorScreenshotTest() {
    val uiState = createSampleHomeData().uiState
    HomeBehindCase(uiState) {
        ComponentColorSheet(
            options = ComponentColorOptions(
                role = ComponentColorRole.CARD,
                title = "Card color",
                subtitle = null,
                selected = null,
                themeColor = AureoleDS.colors.onSurfaceHigh,
                onSelect = {},
                preview = ClockPreview(uiState),
                onSettingsClick = {}
            ),
            onDismissRequest = {}
        )
    }
}
