/**
 * Detalhe do backup.
 *
 * @en Backup detail
 * @area ajustes
 * @paisagem
 */
package dev.mnascimentos.aureole.telas.backupdetalhe

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.backup.model.BackupStatus
import dev.mnascimentos.aureole.feature.backup.model.BackupUiState
import dev.mnascimentos.aureole.fixtures.BackupSheetCase
import dev.mnascimentos.aureole.fixtures.SampleBackup
import dev.mnascimentos.aureole.fixtures.SampleBackupDetail

/**
 * Padrão.
 *
 * "O que tem dentro", "Exportar para arquivo" e "Restaurar" (segurar para confirmar).
 *
 * @en Default
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun PadraoScreenshotTest() = BackupSheetCase(
    BackupUiState(isLoading = false, latest = SampleBackup, detail = SampleBackupDetail)
)

/**
 * Restaurando.
 *
 * "Restaurando…" no lugar de "Segurar para confirmar"; nada responde até acabar.
 *
 * @en Restoring
 */
@PreviewTest
@AureolePreview
@Composable
private fun RestaurandoScreenshotTest() = BackupSheetCase(
    BackupUiState(
        isLoading = false,
        latest = SampleBackup,
        detail = SampleBackupDetail,
        status = BackupStatus.RESTORING
    )
)
