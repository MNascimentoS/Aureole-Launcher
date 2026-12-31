package dev.mnascimentos.aureole.gestures

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.mnascimentos.aureole.core.data.cache.IconCache
import dev.mnascimentos.aureole.core.data.repository.AppRepository
import dev.mnascimentos.aureole.core.launch.AppLauncher
import dev.mnascimentos.aureole.di.appModule
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

/**
 * Wraps the Activity rule (put it as the outer rule of a `RuleChain`): before the Activity opens, writes the fixed
 * home of [GestureScenario] and starts Koin again with the made-up apps in place of the installed ones; after the
 * test, erases what it wrote and stops Koin, so no repository keeps the data of one test into the next.
 */
class GestureScenarioRule : TestRule {

    val context: Context
        get() = ApplicationProvider.getApplicationContext()

    override fun apply(base: Statement, description: Description): Statement = object : Statement() {
        override fun evaluate() {
            GestureScenario.seed(context)
            startWithFixedApps()
            try {
                base.evaluate()
            } finally {
                stopKoin()
                GestureScenario.clear(context)
            }
        }
    }

    private fun startWithFixedApps() {
        if (GlobalContext.getOrNull() != null) stopKoin()
        val fixedApps = module {
            single {
                AppRepository(
                    context = androidContext(),
                    dao = FixedAppInfoDao(GestureScenario.apps),
                    iconCache = get<IconCache>(),
                    appLauncher = get<AppLauncher>()
                )
            }
        }
        val app = context
        startKoin {
            androidContext(app)
            modules(appModule, fixedApps)
        }
    }
}
