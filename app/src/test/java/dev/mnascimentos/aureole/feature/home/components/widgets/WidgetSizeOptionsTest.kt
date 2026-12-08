package dev.mnascimentos.aureole.feature.home.components.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.os.Build
import android.util.SizeF
import androidx.core.os.BundleCompat
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetProviderSize
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetSizeDp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The provider gets the size its widget is shown at (widgets-refactor RF-07). */
@RunWith(RobolectricTestRunner::class)
class WidgetSizeOptionsTest {

    @Test
    fun `the size goes as min and max, and as the exact size on Android 12 and later`() {
        val options = widgetSizeOptions(WidgetSizeDp(243.6f, 120.2f), sdkInt = Build.VERSION_CODES.S)

        assertEquals(244, options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH))
        assertEquals(244, options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH))
        assertEquals(120, options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT))
        assertEquals(120, options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT))
        val sizes =
            BundleCompat.getParcelableArrayList(options, AppWidgetManager.OPTION_APPWIDGET_SIZES, SizeF::class.java)
        assertEquals(listOf(SizeF(243.6f, 120.2f)), sizes)
    }

    @Test
    fun `before Android 12 there is no list of sizes`() {
        val options = widgetSizeOptions(WidgetSizeDp(200f, 100f), sdkInt = Build.VERSION_CODES.R)

        assertFalse(options.containsKey(AppWidgetManager.OPTION_APPWIDGET_SIZES))
    }

    @Test
    fun `the provider's pixels read as dp, with its resize mode and limits`() {
        // At 2x: 220 x 80 px is a widget of 110 x 40 dp.
        val info = AppWidgetProviderInfo().apply {
            minWidth = 220
            minHeight = 80
            minResizeWidth = 120
            resizeMode = AppWidgetProviderInfo.RESIZE_HORIZONTAL
        }

        assertEquals(
            WidgetProviderSize(110f, 40f, resizesHorizontally = true, resizesVertically = false, minResizeWidth = 60f),
            info.providerSize(density = 2f)
        )
    }
}
