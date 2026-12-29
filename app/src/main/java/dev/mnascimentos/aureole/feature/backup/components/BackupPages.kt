package dev.mnascimentos.aureole.feature.backup.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.menu.AureoleMenuRow
import dev.mnascimentos.aureole.composable.menu.MenuIconColumn
import dev.mnascimentos.aureole.composable.menu.model.MenuRowParams
import dev.mnascimentos.aureole.composable.mirror.LeftHandMirror
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.ArrowDown
import dev.mnascimentos.aureole.core.designsystem.icons.ArrowUp
import dev.mnascimentos.aureole.core.designsystem.icons.Clock
import dev.mnascimentos.aureole.core.designsystem.icons.Favorite
import dev.mnascimentos.aureole.core.designsystem.icons.Folder
import dev.mnascimentos.aureole.core.designsystem.icons.HorizontalContainer
import dev.mnascimentos.aureole.core.designsystem.icons.Image
import dev.mnascimentos.aureole.core.designsystem.icons.Info
import dev.mnascimentos.aureole.core.designsystem.icons.Layout
import dev.mnascimentos.aureole.core.designsystem.icons.MultipleView
import dev.mnascimentos.aureole.core.designsystem.icons.Plus
import dev.mnascimentos.aureole.core.designsystem.icons.Settings
import dev.mnascimentos.aureole.core.designsystem.icons.Undo
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.backup.model.BackupActions
import dev.mnascimentos.aureole.feature.backup.model.BackupDetail
import dev.mnascimentos.aureole.feature.backup.model.BackupInsideKind
import dev.mnascimentos.aureole.feature.backup.model.BackupInsideLine
import dev.mnascimentos.aureole.feature.backup.model.BackupNotice
import dev.mnascimentos.aureole.feature.backup.model.BackupSheetParams
import dev.mnascimentos.aureole.feature.backup.model.BackupStatus
import dev.mnascimentos.aureole.feature.backup.model.BackupUiState
import dev.mnascimentos.aureole.feature.backup.model.backupDateLabel
import dev.mnascimentos.aureole.feature.backup.model.backupInsideLines
import dev.mnascimentos.aureole.feature.backup.model.backupOriginLabel
import dev.mnascimentos.aureole.feature.settings.sections.SettingsSectionGroup

private const val NOTICE_FILL_ALPHA = 0.45f

/**
 * The list: the notice of the last action, then "On this phone" with the copy (or "No backups yet") and the actions.
 */
@Composable
internal fun BackupListPage(params: BackupSheetParams) {
    val state = params.state
    val actions = params.actions
    state.notice?.let { BackupNoticeLine(notice = it) }
    SettingsSectionGroup(
        label = stringResource(R.string.settings_backup_section_on_phone),
        isFirst = state.notice == null
    ) {
        val latest = state.latest
        if (latest != null) {
            AureoleMenuRow(
                MenuRowParams(
                    title = backupDateLabel(latest.createdAt, LocalConfiguration.current.locales[0], params.zone),
                    subtitle = stringResource(backupOriginLabel(latest)),
                    icon = { m, c -> AureoleDS.icons.Clock(modifier = m, tint = c) },
                    showChevron = true,
                    onClick = { if (!state.isBusy) actions.onOpenDetail(latest) }
                )
            )
        } else if (!state.isLoading) {
            BackupInfoLine(text = stringResource(R.string.settings_backup_empty), color = AureoleDS.colors.onSurfaceLow)
        }
        AureoleMenuRow(
            MenuRowParams(
                title = stringResource(R.string.settings_backup_back_up_now),
                subtitle = statusLine(state, BackupStatus.BACKING_UP, R.string.settings_backup_backing_up),
                icon = { m, c -> AureoleDS.icons.Plus(modifier = m, tint = c) },
                onClick = { if (!state.isBusy) actions.onBackUpNow() }
            )
        )
        AureoleMenuRow(
            MenuRowParams(
                title = stringResource(R.string.settings_backup_import),
                subtitle = statusLine(state, BackupStatus.IMPORTING, R.string.settings_backup_importing),
                icon = { m, c -> AureoleDS.icons.ArrowDown(modifier = m, tint = c) },
                onClick = { if (!state.isBusy) actions.onPickImportFile() }
            )
        )
    }
}

/** The detail of a copy: "What's inside", then "Export to file" and, at the end, "Restore" (hold to confirm). */
@Composable
internal fun BackupDetailPage(detail: BackupDetail, state: BackupUiState, actions: BackupActions) {
    state.notice?.let { BackupNoticeLine(notice = it) }
    SettingsSectionGroup(
        label = stringResource(R.string.settings_backup_section_inside),
        isFirst = state.notice == null
    ) {
        backupInsideLines(detail.contents).forEach { InsideLine(line = it) }
    }
    SettingsSectionGroup(label = null) {
        AureoleMenuRow(
            MenuRowParams(
                title = stringResource(R.string.settings_backup_export),
                subtitle = statusLine(state, BackupStatus.EXPORTING, R.string.settings_backup_exporting),
                icon = { m, c -> AureoleDS.icons.ArrowUp(modifier = m, tint = c) },
                onClick = { if (!state.isBusy) actions.onPickExportFile() }
            )
        )
        AureoleMenuRow(
            MenuRowParams(
                title = stringResource(R.string.settings_backup_restore),
                subtitle = statusLine(state, BackupStatus.RESTORING, R.string.settings_backup_restoring)
                    ?: stringResource(R.string.home_app_menu_hold_to_confirm),
                icon = { m, c -> AureoleDS.icons.Undo(modifier = m, tint = c) },
                isDestructive = true,
                requiresHold = !state.isBusy,
                onClick = { if (!state.isBusy) actions.onRestore() }
            )
        )
    }
}

@Composable
@ReadOnlyComposable
private fun statusLine(state: BackupUiState, status: BackupStatus, @StringRes text: Int): String? =
    if (state.status == status) stringResource(text) else null

/** The line at the top after an action: an error, or that the file was written. Read out when it appears. */
@Composable
private fun BackupNoticeLine(notice: BackupNotice) {
    val color = if (notice.isError) AureoleDS.colors.error else AureoleDS.colors.onSurfaceMedium
    LeftHandMirror {
        Row(
            modifier = Modifier
                .padding(top = AureoleDS.dimens.small)
                .fillMaxWidth()
                .clip(RoundedCornerShape(AureoleDS.dimens.radiusMedium))
                .background(AureoleDS.colors.surfaceVariant.copy(alpha = NOTICE_FILL_ALPHA))
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
                .padding(AureoleDS.dimens.small),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.xSmall)
        ) {
            AureoleDS.icons.Info(modifier = Modifier.size(AureoleDS.dimens.iconSmall), tint = color)
            AureoleText(
                text = stringResource(notice.textRes),
                color = color,
                format = AureoleTextFormatParams(style = AureoleDS.typography.bodyMedium)
            )
        }
    }
}

/** A read-only line of "What's inside", laid out as a menu row. */
@Composable
private fun InsideLine(line: BackupInsideLine) {
    val count = line.count ?: 0
    val text = when (line.kind) {
        BackupInsideKind.GROUPS -> pluralStringResource(R.plurals.settings_backup_inside_groups, count, count)
        BackupInsideKind.FOLDERS -> pluralStringResource(R.plurals.settings_backup_inside_folders, count, count)
        BackupInsideKind.FAVORITES -> pluralStringResource(R.plurals.settings_backup_inside_favorites, count, count)
        BackupInsideKind.WIDGETS -> pluralStringResource(R.plurals.settings_backup_inside_widgets, count, count)
        BackupInsideKind.GRID -> stringResource(R.string.settings_backup_inside_grid)
        BackupInsideKind.CLOCK -> stringResource(R.string.settings_backup_inside_clock)
        BackupInsideKind.SETTINGS -> stringResource(R.string.settings_backup_inside_settings)
        BackupInsideKind.WALLPAPER -> stringResource(R.string.settings_backup_inside_wallpaper)
    }
    BackupInfoLine(text = text, color = AureoleDS.colors.onSurfaceMedium) { m, c -> InsideIcon(line.kind, m, c) }
}

@Composable
private fun InsideIcon(
    kind: BackupInsideKind,
    modifier: Modifier = Modifier,
    tint: Color = AureoleDS.colors.onSurfaceMedium
) {
    val icons = AureoleDS.icons
    when (kind) {
        BackupInsideKind.GROUPS -> icons.HorizontalContainer(modifier = modifier, tint = tint)
        BackupInsideKind.FOLDERS -> icons.Folder(modifier = modifier, tint = tint)
        BackupInsideKind.FAVORITES -> icons.Favorite(modifier = modifier, tint = tint)
        BackupInsideKind.GRID -> icons.Layout(modifier = modifier, tint = tint)
        BackupInsideKind.WIDGETS -> icons.MultipleView(modifier = modifier, tint = tint)
        BackupInsideKind.CLOCK -> icons.Clock(modifier = modifier, tint = tint)
        BackupInsideKind.SETTINGS -> icons.Settings(modifier = modifier, tint = tint)
        BackupInsideKind.WALLPAPER -> icons.Image(modifier = modifier, tint = tint)
    }
}

/** A 56 dp line with no action: an optional icon and a text, aligned with the menu rows around it. */
@Composable
private fun BackupInfoLine(
    text: String,
    color: Color,
    icon: (@Composable (Modifier, Color) -> Unit)? = null
) {
    LeftHandMirror {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AureoleDS.dimens.menuRowHeight)
                .semantics(mergeDescendants = true) {}
                .padding(horizontal = AureoleDS.dimens.xxSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.small)
        ) {
            icon?.let { MenuIconColumn(icon = it) }
            AureoleText(
                text = text,
                color = color,
                format = AureoleTextFormatParams(style = AureoleDS.typography.bodyLarge),
                modifier = Modifier.padding(
                    start = if (icon == null) AureoleDS.dimens.xSmall else AureoleDS.dimens.zero
                )
            )
        }
    }
}

@AureolePreview
@Composable
private fun BackupListPagePreview() {
    AureoleLauncherTheme {
        Column { BackupListPage(params = BackupSheetParams()) }
    }
}
