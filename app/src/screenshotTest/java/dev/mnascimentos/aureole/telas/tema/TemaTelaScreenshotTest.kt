/**
 * Paleta e fonte.
 *
 * @en Palette and font
 * @area ajustes
 * @paisagem
 * @grupo Tema / Theme
 */
package dev.mnascimentos.aureole.telas.tema

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import dev.mnascimentos.aureole.feature.settings.model.SettingsInnerKind
import dev.mnascimentos.aureole.feature.settings.model.SettingsSheet
import dev.mnascimentos.aureole.fixtures.SettingsSheetCase

/**
 * Paleta.
 *
 * Paleta dentro da sheet Aparência, sobre a raiz dos ajustes borrada: a prévia da home em cima e a grade no lugar da
 * lista.
 *
 * @en Palette
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun PadraoScreenshotTest() = SettingsSheetCase(
    sheet = SettingsSheet.Area(SettingsArea.APPEARANCE, inner = SettingsInnerKind.PALETTE)
)

/**
 * Fonte.
 *
 * Fonte dentro da sheet Aparência, sobre a raiz dos ajustes borrada.
 *
 * @en Font
 */
@PreviewTest
@AureolePreview
@Composable
private fun FonteScreenshotTest() = SettingsSheetCase(
    sheet = SettingsSheet.Area(SettingsArea.APPEARANCE, inner = SettingsInnerKind.FONT)
)
