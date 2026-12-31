package dev.mnascimentos.aureole.di

import android.appwidget.AppWidgetHost
import androidx.room.withTransaction
import dev.mnascimentos.aureole.core.data.LocalDataWiper
import dev.mnascimentos.aureole.core.data.backup.AppDatabaseRecovery
import dev.mnascimentos.aureole.core.data.backup.BackupWidgetIds
import dev.mnascimentos.aureole.core.data.backup.DatabaseRecovery
import dev.mnascimentos.aureole.core.data.backup.HomeBackups
import dev.mnascimentos.aureole.core.data.backup.StoredBackupWidgetIds
import dev.mnascimentos.aureole.core.data.cache.IconCache
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.db.AppInfoDao
import dev.mnascimentos.aureole.core.data.db.ContainerDao
import dev.mnascimentos.aureole.core.data.db.FavoriteContainerDao
import dev.mnascimentos.aureole.core.data.db.FolderDao
import dev.mnascimentos.aureole.core.data.db.HomeLayoutDao
import dev.mnascimentos.aureole.core.data.repository.AppRepository
import dev.mnascimentos.aureole.core.data.repository.ClockConfigRepository
import dev.mnascimentos.aureole.core.data.repository.ContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FavoriteContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FolderRepository
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.core.data.repository.GroupSettings
import dev.mnascimentos.aureole.core.data.repository.HomeBackupRepository
import dev.mnascimentos.aureole.core.data.repository.HomeStateRepository
import dev.mnascimentos.aureole.core.data.repository.HomeTables
import dev.mnascimentos.aureole.core.data.repository.HomeTransaction
import dev.mnascimentos.aureole.core.data.repository.HomeWriteQueue
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.core.launch.AndroidLaunchSystem
import dev.mnascimentos.aureole.core.launch.AppLauncher
import dev.mnascimentos.aureole.core.network.ApiClient
import dev.mnascimentos.aureole.core.network.SpkiPinValidator
import dev.mnascimentos.aureole.core.telemetry.DefaultTelemetryLogger
import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger
import dev.mnascimentos.aureole.core.undo.UndoController
import dev.mnascimentos.aureole.feature.backup.BackupViewModel
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.widgets.WidgetPickerViewModel
import dev.mnascimentos.aureole.feature.home.model.HomeRepositories
import dev.mnascimentos.aureole.feature.recovery.RecoveryViewModel
import dev.mnascimentos.aureole.feature.settings.SettingsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import timber.log.Timber

val appModule = module {
    single { AppDatabase.getInstance(androidContext()) }
    single { get<AppDatabase>().appInfoDao() }
    single { get<AppDatabase>().containerDao() }
    single { get<AppDatabase>().favoriteContainerDao() }
    single { get<AppDatabase>().folderDao() }
    single { get<AppDatabase>().homeLayoutDao() }
    single { HomeWriteQueue() }

    single { IconCache(androidContext()) }
    single { AppLauncher(AndroidLaunchSystem(androidContext()), get<TelemetryLogger>()) }
    single { AppRepository(androidContext(), get<AppInfoDao>(), get<IconCache>(), get<AppLauncher>()) }
    singleOf(::WidgetRepository)
    single { LocalDataWiper(androidContext(), { get<AppDatabase>() }) }
    single { SettingsRepository(androidContext(), get<LocalDataWiper>()) }
    single { get<SettingsRepository>().clock }
    single { get<SettingsRepository>().groups }
    single { get<SettingsRepository>().widgets }
    single { get<SettingsRepository>().appearance }
    single { get<SettingsRepository>().wallpaper }
    single { get<SettingsRepository>().drawer }
    single { get<SettingsRepository>().system }
    single { get<SettingsRepository>().secretGame }
    single<FolderRepository> { FolderRepository(get(), androidContext()) }
    single<FavoriteContainerRepository> {
        FavoriteContainerRepository(
            get<FavoriteContainerDao>(),
            get<SettingsRepository>()
        )
    }
    single<ContainerRepository> { ContainerRepository(get<ContainerDao>(), get<FolderDao>()) }
    single { GridRepository(androidContext(), get<TelemetryLogger>(), get<HomeLayoutDao>(), get<HomeWriteQueue>()) }
    single { ClockConfigRepository(androidContext(), get<GridRepository>(), get<SettingsRepository>()) }
    single {
        val database = get<AppDatabase>()
        HomeStateRepository(
            grid = get<GridRepository>(),
            tables = HomeTables(
                groups = get<ContainerRepository>(),
                favorites = get<FavoriteContainerRepository>(),
                transaction = HomeTransaction { block -> database.withTransaction { block() } }
            ),
            settings = get<GroupSettings>(),
            backups = get<BackupWidgetIds>(),
            telemetry = get<TelemetryLogger>()
        )
    }
    factory {
        HomeRepositories(
            appRepository = get(),
            widgetRepository = get(),
            settingsRepository = get(),
            folderRepository = get(),
            favoriteContainerRepository = get(),
            containerRepository = get(),
            gridRepository = get(),
            clockConfigRepository = get(),
            homeStateRepository = get(),
            clockSettings = get(),
            groupSettings = get(),
            widgetSettings = get(),
            appearanceSettings = get(),
            wallpaperSettings = get(),
            drawerSettings = get(),
            systemSettings = get(),
            backupWidgetIds = get<BackupWidgetIds>()
        )
    }
    factoryOf(::UndoController)

    singleOf(::DefaultTelemetryLogger) { bind<TelemetryLogger>() }
    singleOf(::SpkiPinValidator)
    singleOf(::ApiClient)

    viewModel {
        val context = androidContext()
        HomeViewModel(
            get<HomeRepositories>(),
            get<UndoController>(),
            telemetry = get<TelemetryLogger>(),
            // No ids when the system cannot answer: the sweep then lets nothing go.
            hostWidgetIds = {
                runCatching { AppWidgetHost(context, LocalDataWiper.APPWIDGET_HOST_ID).appWidgetIds.toList() }
                    .getOrDefault(emptyList())
            }
        )
    }
    single<DatabaseRecovery> { AppDatabaseRecovery(androidContext()) }
    single {
        val clocks = get<ClockConfigRepository>()
        val grid = get<GridRepository>()
        HomeBackupRepository(androidContext(), get<AppDatabase>(), onRestored = {
            // A grid that cannot be read now stays out of memory and is read again when the home comes back.
            runCatching { grid.reload() }.onFailure { Timber.w(it, "Could not read the restored grid") }
            clocks.reload()
            AppDatabase.markRestored()
        })
    }
    single<HomeBackups> { get<HomeBackupRepository>() }
    single<BackupWidgetIds> { StoredBackupWidgetIds(androidContext()) }
    viewModel { RecoveryViewModel(get<DatabaseRecovery>()) }
    viewModel { BackupViewModel(get<HomeBackups>()) }
    viewModelOf(::SettingsViewModel)
    viewModelOf(::WidgetPickerViewModel)
}
