package dev.mnascimentos.aureole.gestures

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.mnascimentos.aureole.core.data.cache.IconCache
import dev.mnascimentos.aureole.core.data.repository.AppRepository
import dev.mnascimentos.aureole.core.launch.AppLauncher
import dev.mnascimentos.aureole.di.appModule
import dev.mnascimentos.aureole.util.NotificationShade
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.resetMain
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
 * home of [GestureScenario] (then [prepare], for what a test class changes on it) and starts Koin again with the
 * made-up apps in place of the installed ones and [shade] in place of the system notification shade; after the
 * test, erases what it wrote and stops Koin, so no repository keeps the data of one test into the next.
 */
class GestureScenarioRule(private val prepare: (Context) -> Unit = {}) : TestRule {

    /** What the swipe down asked of the notification shade: a test never pulls the real one over the screen. */
    val shade = RecordingNotificationShade()

    val context: Context
        get() = ApplicationProvider.getApplicationContext()

    override fun apply(base: Statement, description: Description): Statement = object : Statement() {
        override fun evaluate() {
            // A class that set the Main dispatcher and left it would keep the home's coroutines from ever running.
            Dispatchers.resetMain()
            GestureScenario.seed(context, prepare)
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
            single<NotificationShade> { shade }
        }
        val app = context
        startKoin {
            androidContext(app)
            modules(appModule, fixedApps)
        }
    }
}
