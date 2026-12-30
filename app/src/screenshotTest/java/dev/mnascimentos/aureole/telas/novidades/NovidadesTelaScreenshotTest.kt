/**
 * Novidades.
 *
 * @en Release notes
 * @area home
 * @paisagem
 */
package dev.mnascimentos.aureole.telas.novidades

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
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
    ReleaseNotesBottomSheet(installedVersionName = "0.9.87", onDismissRequest = {})
}

/** Novidades em português, onde "(Atual)" e as notas são mais longas. */
@Preview(
    name = "Dark Mode pt-BR",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    backgroundColor = 0xFF12181D,
    locale = "pt-rBR"
)
private annotation class PortuguesPreview

/**
 * Em português.
 *
 * Novidades com os textos em português do Brasil.
 *
 * @en In Portuguese
 */
@PreviewTest
@PortuguesPreview
@Composable
private fun EmPortuguesScreenshotTest() = HomeBehindCase(MainUiState()) {
    ReleaseNotesBottomSheet(installedVersionName = "0.9.87", onDismissRequest = {})
}
