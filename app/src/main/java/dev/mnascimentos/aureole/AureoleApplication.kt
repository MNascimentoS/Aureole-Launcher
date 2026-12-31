package dev.mnascimentos.aureole

import android.app.Application
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.mnascimentos.aureole.core.data.backup.finishInterruptedRestore
import dev.mnascimentos.aureole.core.data.repository.SettingsAreaMigration
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.designsystem.utils.AppMotion
import dev.mnascimentos.aureole.di.appModule
import dev.mnascimentos.aureole.util.WarnLogTree
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import timber.log.Timber

class AureoleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching {
            FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = !BuildConfig.DEBUG
        }
        Timber.plant(if (BuildConfig.DEBUG) Timber.DebugTree() else WarnLogTree())
        // First of all, as it changes the settings and the grid everything else reads.
        runCatching { finishInterruptedRestore(this) }
            .onFailure { Timber.w(it, "Error ending the restore of the home") }
        // Before anything reads a setting: a run cut short keeps the old values and tries again on the next start.
        runCatching { SettingsAreaMigration.migrate(this) }
            .onFailure { Timber.w(it, "Error moving the settings to their area files") }
        if (GlobalContext.getOrNull() == null) {
            startKoin {
                if (BuildConfig.DEBUG) {
                    androidLogger()
                }
                androidContext(this@AureoleApplication)
                modules(appModule)
            }
        }
        AppMotion.isDisabled = get<SettingsRepository>().appearance.isAnimationsDisabled
    }
}
