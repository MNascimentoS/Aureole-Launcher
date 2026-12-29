package dev.mnascimentos.aureole.feature.backup.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.sheets.SheetPageSwitch
import dev.mnascimentos.aureole.composable.sheets.asSheetPage
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackup
import dev.mnascimentos.aureole.core.designsystem.components.AureoleEditOverlay
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.model.OverlayHostSpec
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.reportsSheetScroll
import dev.mnascimentos.aureole.feature.backup.model.BACKUP_SHEET_HEIGHT_FRACTION
import dev.mnascimentos.aureole.feature.backup.model.BackupDetail
import dev.mnascimentos.aureole.feature.backup.model.BackupSheetParams
import dev.mnascimentos.aureole.feature.backup.model.backupDateLabel
import dev.mnascimentos.aureole.feature.backup.model.backupOriginLabel

/**
 * "Backup & restore", at 90% of the screen: "On this phone" with the last copy, "Back up now" and "Import from file".
 * Tapping the copy (or importing a valid file) slides in its detail, with what it holds, "Export to file" and
 * "Restore" (hold to confirm); back returns to the list. While restoring nothing can be touched, not even closing.
 */
@Composable
fun BackupRestoreBottomSheet(
    params: BackupSheetParams,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    host: OverlayHostSpec = OverlayHostSpec()
) {
    val state = params.state
    val actions = params.actions
    val currentOnOpened by rememberUpdatedState(actions.onOpened)
    LaunchedEffect(Unit) { currentOnOpened() }
    val onClose = {
        actions.onClosed()
        onDismissRequest()
    }
    val detail = state.detail
    val base = AureoleEditOverlayConfig(
        title = stringResource(R.string.settings_backup_title),
        isLeftHanded = LocalLeftHanded.current,
        restHeightFraction = BACKUP_SHEET_HEIGHT_FRACTION,
        expandedHeightFraction = BACKUP_SHEET_HEIGHT_FRACTION,
        host = host,
        showHeaderAction = false,
        isLocked = state.isLocked,
        dismissOnTapOutside = !state.isLocked,
        onDismiss = onClose,
        contentKey = detail?.backup
    )
    val config = if (detail == null) {
        base
    } else {
        base.asSheetPage(
            title = backupDateLabel(detail.backup.createdAt, LocalConfiguration.current.locales[0], params.zone),
            subtitle = stringResource(backupOriginLabel(detail.backup)),
            onBack = actions.onCloseDetail,
            onClose = onClose
        )
    }
    AureoleEditOverlay(
        onDismissRequest = onClose,
        modifier = modifier,
        params = AureoleEditOverlayParams(
            config = config,
            sheetContent = {
                // The pages fill the sheet, so it stays at 90% whatever they show.
                SheetPageSwitch(
                    page = detail?.backup,
                    isOnTabs = { it == null },
                    modifier = Modifier.fillMaxHeight()
                ) { shown ->
                    BackupPage(shown = shown, params = params)
                }
            }
        )
    )
}

/** The list or, for [shown], its detail; a detail sliding out keeps what it showed. */
@Composable
private fun BackupPage(shown: HomeBackup?, params: BackupSheetParams) {
    val scrollState = key(shown) { rememberScrollState() }
    Column(modifier = Modifier.fillMaxHeight().reportsSheetScroll(scrollState).verticalScroll(scrollState)) {
        if (shown == null) {
            BackupListPage(params = params)
        } else {
            val detail = params.state.detail?.takeIf { it.backup == shown } ?: BackupDetail(shown)
            BackupDetailPage(detail = detail, state = params.state, actions = params.actions)
        }
        Spacer(modifier = Modifier.height(AureoleDS.dimens.large))
    }
}

@AureolePreview
@Composable
private fun BackupRestoreBottomSheetPreview() {
    AureoleLauncherTheme {
        BackupRestoreBottomSheet(params = BackupSheetParams(), onDismissRequest = {})
    }
}
