/**
 * Backup e restauração.
 *
 * @en Backup & restore
 * @area ajustes
 * @paisagem
 */
package dev.mnascimentos.aureole.telas.backup

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.mnascimentos.aureole.core.designsystem.utils.AureoleLandscapePreview
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.backup.model.BackupNotice
import dev.mnascimentos.aureole.feature.backup.model.BackupStatus
import dev.mnascimentos.aureole.feature.backup.model.BackupUiState
import dev.mnascimentos.aureole.fixtures.BackupSheetCase
import dev.mnascimentos.aureole.fixtures.SampleBackup

/**
 * Padrão.
 *
 * "Neste aparelho" com a última cópia, "Fazer backup agora" e "Importar de arquivo".
 *
 * @en Default
 */
@PreviewTest
@AureolePreview
@AureoleLandscapePreview
@Composable
private fun PadraoScreenshotTest() = BackupSheetCase(BackupUiState(isLoading = false, latest = SampleBackup))

/**
 * Sem cópias.
 *
 * "Nenhum backup ainda" e só os dois botões.
 *
 * @en No backups yet
 */
@PreviewTest
@AureolePreview
@Composable
private fun VazioScreenshotTest() = BackupSheetCase(BackupUiState(isLoading = false))

/**
 * Arquivo que não é backup.
 *
 * O aviso de erro no topo da sheet, enquanto um novo backup está sendo feito.
 *
 * @en Not a backup file
 */
@PreviewTest
@AureolePreview
@Composable
private fun ErroScreenshotTest() = BackupSheetCase(
    BackupUiState(
        isLoading = false,
        latest = SampleBackup,
        status = BackupStatus.BACKING_UP,
        notice = BackupNotice.NOT_AUREOLE_BACKUP
    )
)
