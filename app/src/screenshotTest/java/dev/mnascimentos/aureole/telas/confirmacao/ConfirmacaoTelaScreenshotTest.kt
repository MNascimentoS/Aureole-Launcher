/**
 * Confirmação.
 *
 * @en Confirmation
 * @area ajustes
 * @paisagem
 */
package dev.mnascimentos.aureole.telas.confirmacao

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.sheets.AureoleConfirmDialog
import dev.mnascimentos.aureole.composable.sheets.model.ConfirmDialogParams
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.fixtures.HomeBehindCase

/**
 * Tela de bloqueio.
 *
 * Confirmação real de usar o fundo também na tela de bloqueio ("Use on lock screen?").
 *
 * @en Lock screen
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun PadraoScreenshotTest() = HomeBehindCase(MainUiState()) {
    AureoleConfirmDialog(
        params = ConfirmDialogParams(
            title = stringResource(R.string.settings_lock_screen_notice_title),
            message = stringResource(R.string.settings_lock_screen_notice_message),
            confirmLabel = stringResource(R.string.settings_lock_screen_notice_confirm),
            onConfirm = {},
            onDismiss = {},
            cancelLabel = stringResource(R.string.settings_lock_screen_notice_cancel)
        )
    )
}
