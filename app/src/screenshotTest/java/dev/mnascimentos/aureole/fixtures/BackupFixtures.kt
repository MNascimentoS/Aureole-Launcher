package dev.mnascimentos.aureole.fixtures

import androidx.compose.runtime.Composable
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackup
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupContents
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupManifest
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupOrigin
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupSource
import dev.mnascimentos.aureole.feature.backup.model.BackupDetail
import dev.mnascimentos.aureole.feature.backup.model.BackupSheetParams
import dev.mnascimentos.aureole.feature.backup.model.BackupUiState
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import dev.mnascimentos.aureole.feature.settings.model.SettingsChildKind
import dev.mnascimentos.aureole.feature.settings.model.SettingsSheet
import java.io.File
import java.time.ZoneOffset

/** 29 de dezembro de 2026, 15:42 UTC: a hora fica igual em qualquer máquina. */
private const val SAMPLE_BACKUP_TIME = 1_798_558_920_000L

/** Uma cópia manual de exemplo, com foto de fundo. */
internal val SampleBackup = HomeBackup(
    manifest = HomeBackupManifest(
        databaseVersion = 9,
        appVersionCode = 1,
        createdAt = SAMPLE_BACKUP_TIME,
        origin = HomeBackupOrigin.MANUAL,
        hasWallpaper = true
    ),
    source = HomeBackupSource.ON_PHONE,
    directory = File("sample-backup")
)

/** O que a cópia de exemplo tem dentro. */
internal val SampleBackupContents =
    HomeBackupContents(groups = 3, folders = 5, favorites = 6, widgets = 2, hasWallpaper = true)

/** A cópia de exemplo aberta no detalhe. */
internal val SampleBackupDetail = BackupDetail(SampleBackup, SampleBackupContents)

/** A sheet "Backup & restore" aberta sobre Avançado, com [state]. */
@Composable
internal fun BackupSheetCase(state: BackupUiState) = SettingsSheetCase(
    sheet = SettingsSheet.Child(SettingsChildKind.BACKUP, returnTo = SettingsArea.ADVANCED),
    backup = BackupSheetParams(state = state, zone = ZoneOffset.UTC)
)
