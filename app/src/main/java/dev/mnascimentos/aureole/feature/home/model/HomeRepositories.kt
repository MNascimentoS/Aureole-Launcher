package dev.mnascimentos.aureole.feature.home.model

import dev.mnascimentos.aureole.core.data.backup.BackupWidgetIds
import dev.mnascimentos.aureole.core.data.repository.AppRepository
import dev.mnascimentos.aureole.core.data.repository.AppearanceSettings
import dev.mnascimentos.aureole.core.data.repository.ClockConfigRepository
import dev.mnascimentos.aureole.core.data.repository.ClockSettings
import dev.mnascimentos.aureole.core.data.repository.ContainerRepository
import dev.mnascimentos.aureole.core.data.repository.DrawerSettings
import dev.mnascimentos.aureole.core.data.repository.FavoriteContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FolderRepository
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.core.data.repository.GroupSettings
import dev.mnascimentos.aureole.core.data.repository.HomeStateRepository
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.data.repository.SystemSettings
import dev.mnascimentos.aureole.core.data.repository.WallpaperSettings
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.core.data.repository.WidgetSettings

data class HomeRepositories(
    val appRepository: AppRepository,
    val widgetRepository: WidgetRepository,
    val settingsRepository: SettingsRepository,
    val folderRepository: FolderRepository,
    val favoriteContainerRepository: FavoriteContainerRepository,
    val containerRepository: ContainerRepository,
    val gridRepository: GridRepository,
    val clockConfigRepository: ClockConfigRepository,
    val homeStateRepository: HomeStateRepository,
    val clockSettings: ClockSettings = settingsRepository.clock,
    val groupSettings: GroupSettings = settingsRepository.groups,
    val widgetSettings: WidgetSettings = settingsRepository.widgets,
    val appearanceSettings: AppearanceSettings = settingsRepository.appearance,
    val wallpaperSettings: WallpaperSettings = settingsRepository.wallpaper,
    val drawerSettings: DrawerSettings = settingsRepository.drawer,
    val systemSettings: SystemSettings = settingsRepository.system,
    /** The widgets the copies of the home still hold, which are not let go when they leave the home. */
    val backupWidgetIds: BackupWidgetIds = BackupWidgetIds.None,
)
