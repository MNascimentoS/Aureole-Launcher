/**
 * Home com temas.
 *
 * @en Home with themes
 * @area home
 * @paisagem
 */
package dev.mnascimentos.aureole.telas.hometemas

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.fixtures.ExampleHomeCase
import dev.mnascimentos.aureole.fixtures.NavyMonoTheme
import dev.mnascimentos.aureole.fixtures.NeonCityOrbitronTheme
import dev.mnascimentos.aureole.fixtures.TidepoolOutfitTheme

/**
 * Tidepool e Outfit.
 *
 * @en Tidepool and Outfit
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun PadraoScreenshotTest() = ExampleHomeCase(theme = TidepoolOutfitTheme)

/**
 * Navy e JetBrains Mono.
 *
 * @en Navy and JetBrains Mono
 */
@PreviewTest
@AureolePreview
@Composable
private fun NavyScreenshotTest() = ExampleHomeCase(theme = NavyMonoTheme)

/**
 * Neon City e Orbitron.
 *
 * @en Neon City and Orbitron
 */
@PreviewTest
@AureolePreview
@Composable
private fun NeonCityScreenshotTest() = ExampleHomeCase(theme = NeonCityOrbitronTheme)
