package dev.mnascimentos.aureole.feature.home.components.widgets.model

import android.appwidget.AppWidgetProviderInfo
import android.os.Build
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** "Reconfigure" only for a widget its provider lets configure again (widgets-refactor RF-08, D-09). */
class WidgetReconfigureTest {

    private val reconfigurable = AppWidgetProviderInfo.WIDGET_FEATURE_RECONFIGURABLE

    private fun can(hasConfigure: Boolean, features: Int, sdk: Int) = canReconfigureWidget(hasConfigure, features, sdk)

    @Test
    fun `no configuration screen, no Reconfigure`() {
        assertFalse(can(false, reconfigurable, Build.VERSION_CODES.S))
        assertFalse(can(false, 0, Build.VERSION_CODES.P))
    }

    @Test
    fun `before Android 12 a configuration screen is enough`() {
        assertTrue(can(true, 0, Build.VERSION_CODES.R))
    }

    @Test
    fun `on Android 12 and later the provider must say it can be configured again`() {
        assertTrue(can(true, reconfigurable, Build.VERSION_CODES.S))
        assertFalse(can(true, 0, Build.VERSION_CODES.TIRAMISU))
    }
}
