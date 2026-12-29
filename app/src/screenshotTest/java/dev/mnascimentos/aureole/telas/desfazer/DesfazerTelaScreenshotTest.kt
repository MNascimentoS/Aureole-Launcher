/**
 * Desfazer.
 *
 * @en Undo
 * @area home
 * @paisagem
 */
package dev.mnascimentos.aureole.telas.desfazer

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.composable.undo.AureoleUndoSnackbar
import dev.mnascimentos.aureole.composable.undo.model.UndoSnackbarState
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.fixtures.OrientedCase

/**
 * Padrão.
 *
 * Snackbar de desfazer (4 s) depois de uma remoção.
 *
 * @en Default
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun PadraoScreenshotTest() = OrientedCase {
    AureoleLauncherTheme {
        AureoleUndoSnackbar(
            state = UndoSnackbarState(1, TextResource.fromString("Navegador saiu dos favoritos")),
            isLeftHanded = false,
            onUndo = {},
            onTimeout = {},
        )
    }
}

/**
 * Aviso sem botão.
 *
 * Aviso de que a home foi restaurada de uma cópia: 52 dp, sem "Desfazer".
 *
 * @en Notice without button
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun AvisoScreenshotTest() = OrientedCase {
    AureoleLauncherTheme {
        AureoleUndoSnackbar(
            state = UndoSnackbarState(
                id = 1,
                message = TextResource.fromString("Your home was restored from a backup."),
                hasAction = false
            ),
            isLeftHanded = false,
            onUndo = {},
            onTimeout = {},
        )
    }
}
