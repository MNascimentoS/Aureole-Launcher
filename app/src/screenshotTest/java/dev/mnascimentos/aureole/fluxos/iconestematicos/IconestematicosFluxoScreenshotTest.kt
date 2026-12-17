/**
 * Ligar ícones temáticos.
 *
 * @en Turn on themed icons
 * @area ajustes
 * @ref P01Lista telas/ajustes/Aparencia Lista da Aparência / Appearance list
 */
package dev.mnascimentos.aureole.fluxos.iconestematicos

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import dev.mnascimentos.aureole.feature.settings.model.SettingsSheet
import dev.mnascimentos.aureole.feature.settings.model.SettingsUiState
import dev.mnascimentos.aureole.fixtures.SettingsSheetCase
import dev.mnascimentos.aureole.fixtures.createSampleHomeData

/**
 * Prévia com o switch ligado.
 *
 * Acima da lista, a fileira de apps do aparelho já temáticos, no fim da animação (general-changes-home RF-05).
 *
 * @en Preview with the switch on
 */
@PreviewTest
@AureolePreview
@Composable
private fun P02LigadoScreenshotTest() = ThemedIconsPreviewCase(isThemed = true)

/**
 * Prévia com o switch desligado.
 *
 * A mesma fileira de volta aos ícones originais.
 *
 * @en Preview with the switch off
 */
@PreviewTest
@AureolePreview
@Composable
private fun P03DesligadoScreenshotTest() = ThemedIconsPreviewCase(isThemed = false)

/** A lista da Aparência com a prévia de "Ícones temáticos" parada no estado [isThemed]. */
@Composable
private fun ThemedIconsPreviewCase(isThemed: Boolean) = SettingsSheetCase(
    sheet = SettingsSheet.Area(SettingsArea.APPEARANCE),
    uiState = SettingsUiState(allApps = createSampleHomeData().apps, isThemedAppIconsEnabled = isThemed),
    themedIconsPreview = true
)
