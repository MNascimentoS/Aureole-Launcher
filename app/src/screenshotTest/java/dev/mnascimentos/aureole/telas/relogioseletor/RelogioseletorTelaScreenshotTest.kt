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
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.composable.sheets.ComponentColorSheet
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorOptions
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.EditClockOverlay
import dev.mnascimentos.aureole.feature.home.components.clock.EditClockPreviewCard
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.withClockSize
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockSheetPage
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockOverlayOptions
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.fixtures.HomeBehindCase
import dev.mnascimentos.aureole.fixtures.createSampleHomeData

/** O relógio sendo editado, nítido acima da sheet. */
@Composable
private fun ClockPreview(appearance: AppearanceUiState): @Composable BoxScope.() -> Unit = {
    EditClockPreviewCard(appearance = appearance, clockState = ClockUiState(), tempCustomGreeting = "")
}

/** Size of the list header clock on the home of the sample (a phone in portrait). */
private const val HOME_CLOCK_WIDTH = 380
private const val HOME_CLOCK_HEIGHT = 150

/** 2026-11-11 17:29 UTC, para as amostras de hora saírem iguais em toda execução. */
private const val FIXED_NOW_MILLIS = 1_794_418_140_000L

/**
 * Página "Fonte do relógio" dentro da sheet "Personalizar relógio", sobre a home borrada: título
 * sem seta e sem barra de abas; "Peso do relógio", "Tamanho do texto" e a grade rolam juntos.
 * Com [isLarge], uma fonte larga (Michroma, negrito) em "Grande": a prévia encolhe a hora até caber e o aviso "Sem
 * espaço para crescer" aparece, com o ícone na primeira linha.
 */
@Composable
private fun FontCase(isExpanded: Boolean, isLarge: Boolean = false) {
    val sampleData = createSampleHomeData()
    val uiState = sampleData.uiState
    val clockState = if (isLarge) {
        // Measured on the home, so the editor knows the room the time has (no measure, no notice).
        ClockUiState(clockTextSize = "LARGE", clockFontFamily = "Michroma", clockFontBold = true)
            .withClockSize(clockId = null, size = DpSize(HOME_CLOCK_WIDTH.dp, HOME_CLOCK_HEIGHT.dp))
    } else {
        ClockUiState()
    }
    HomeBehindCase(uiState, areas = sampleData.areas) {
        EditClockOverlay(
            uiState = uiState,
            clockState = clockState,
            actions = sampleData.actions,
            onDismissRequest = {},
            options = EditClockOverlayOptions(
                overlayState = AureoleEditOverlayState(initialExpanded = isExpanded),
                nowMillis = FIXED_NOW_MILLIS,
                initialPage = ClockSheetPage.Font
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
 * A página de fonte com a sheet expandida para 16 dp abaixo do relógio, preso no topo (teto ≤ 0,9); aqui com uma
 * fonte larga em "Grande" e o aviso "Sem espaço para crescer".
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
 * Seletor de cor do cartão solto, com o cartão "Nenhuma" escolhido; o de cor do texto tem o mesmo layout.
 *
 * @en Color
 */
@PreviewTest
@AureolePreview
@Composable
private fun CorScreenshotTest() {
    val sampleData = createSampleHomeData()
    val uiState = sampleData.uiState
    HomeBehindCase(uiState, areas = sampleData.areas) {
        ComponentColorSheet(
            options = ComponentColorOptions(
                role = ComponentColorRole.CARD,
                title = "Card color",
                subtitle = null,
                selected = null,
                themeColor = AureoleDS.colors.onSurfaceHigh,
                onSelect = {},
                preview = ClockPreview(sampleData.appearance),
                onSettingsClick = {}
            ),
            onDismissRequest = {}
        )
    }
}
