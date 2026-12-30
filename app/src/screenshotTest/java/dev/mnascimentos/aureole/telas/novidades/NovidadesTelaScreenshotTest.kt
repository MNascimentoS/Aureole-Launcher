/**
 * Novidades.
 *
 * @en Release notes
 * @area home
 * @paisagem
 */
package dev.mnascimentos.aureole.telas.novidades

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.composable.sheets.ReleaseNotesBottomSheet
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.fixtures.HomeBehindCase

/**
 * Padrão.
 *
 * Novidades: a versão atual aberta, com as notas reais e as versões anteriores nos chips.
 *
 * @en Default
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun PadraoScreenshotTest() = HomeBehindCase(MainUiState()) {
    ReleaseNotesBottomSheet(installedVersionName = "0.9.38.1", onDismissRequest = {})
}
