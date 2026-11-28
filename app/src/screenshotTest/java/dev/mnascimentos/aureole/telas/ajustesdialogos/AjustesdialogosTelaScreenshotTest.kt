/**
 * Diálogos dos ajustes.
 *
 * @en Settings dialogs
 * @area ajustes
 * @paisagem
 */
package dev.mnascimentos.aureole.telas.ajustesdialogos

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import dev.mnascimentos.aureole.feature.settings.model.SettingsChildKind
import dev.mnascimentos.aureole.feature.settings.model.SettingsSheet
import dev.mnascimentos.aureole.fixtures.SettingsSheetCase

/**
 * Sobre.
 *
 * Sheet de colaboradores, aberta pela seção Sobre do Avançado, sobre a raiz borrada.
 *
 * @en About
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun PadraoScreenshotTest() = SettingsSheetCase(
    sheet = SettingsSheet.Child(SettingsChildKind.CONTRIBUTORS, returnTo = SettingsArea.ADVANCED)
)
