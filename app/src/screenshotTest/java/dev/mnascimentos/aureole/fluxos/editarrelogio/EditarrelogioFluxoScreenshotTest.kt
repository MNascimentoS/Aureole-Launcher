/**
 * Editar relógio.
 *
 * @en Edit clock
 * @area home
 * @ref P01SegurarRelogio telas/home/Padrao Segurar o relógio / Long-press the clock
 * @ref P03Estilo telas/relogio/Padrao Estilo / Style
 * @ref P04PaginaCor telas/relogio/PaginaCor Página de cor / Color page
 * @ref P05Desfazer telas/desfazer/Padrao Desfazer / Undo
 */
package dev.mnascimentos.aureole.fluxos.editarrelogio

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.core.data.model.ClockLayout
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.EditClockOverlay
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockTab
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockOverlayOptions
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.fixtures.HomeBehindCase
import dev.mnascimentos.aureole.fixtures.createSampleHomeData

/** 2026-11-11 17:29 UTC, o mesmo instante de `telas/relogio`, para os tiles de formato saírem iguais. */
private const val FIXED_NOW_MILLIS = 1_794_418_140_000L

/**
 * Aviso de salvar no onboarding.
 *
 * A sheet "Personalizar relógio" aberta durante o onboarding: mostra o aviso "arraste para fechar, já está salvo"
 * até o "Entendi". Fora do onboarding é `telas/relogio/Padrao`.
 *
 * @en Save notice during onboarding
 */
@PreviewTest
@AureolePreview
@Composable
private fun P02AvisoOnboardingScreenshotTest() {
    val sampleData = createSampleHomeData()
    val uiState = sampleData.uiState.copy(
        onboarding = OnboardingUiState(stage = OnboardingStage.CHECKLIST, isChecklistExpanded = false)
    )
    HomeBehindCase(uiState, areas = sampleData.areas) {
        EditClockOverlay(
            uiState = uiState,
            clockState = ClockUiState(),
            actions = sampleData.actions,
            onDismissRequest = {},
            options = EditClockOverlayOptions(
                overlayState = AureoleEditOverlayState(initialExpanded = false),
                nowMillis = FIXED_NOW_MILLIS
            )
        )
    }
}

/** A sheet expandida na aba [tab], com o layout "Só hora": sem mensagem e sem data. */
@Composable
private fun TimeOnlyLayoutCase(tab: ClockTab) {
    val sampleData = createSampleHomeData()
    val uiState = sampleData.uiState
    HomeBehindCase(uiState, areas = sampleData.areas) {
        EditClockOverlay(
            uiState = uiState,
            clockState = ClockUiState(clockStyle = ClockLayout.TIME_ONLY.key),
            actions = sampleData.actions,
            onDismissRequest = {},
            options = EditClockOverlayOptions(
                overlayState = AureoleEditOverlayState(initialExpanded = true),
                initialTab = tab,
                nowMillis = FIXED_NOW_MILLIS
            )
        )
    }
}

/**
 * Layout sem mensagem.
 *
 * Com um layout que não mostra a mensagem, a seção "Mensagem" fica apagada: o aviso no topo e o campo desabilitado
 * embaixo.
 *
 * @en Layout without message
 */
@PreviewTest
@AureolePreview
@Composable
private fun P06LayoutSemMensagemScreenshotTest() = TimeOnlyLayoutCase(ClockTab.STYLE)

/**
 * Layout sem data.
 *
 * Com um layout que não mostra a data, Formato › Data fica apagado: o aviso no topo e as opções desabilitadas
 * embaixo.
 *
 * @en Layout without date
 */
@PreviewTest
@AureolePreview
@Composable
private fun P07LayoutSemDataScreenshotTest() = TimeOnlyLayoutCase(ClockTab.FORMAT)
