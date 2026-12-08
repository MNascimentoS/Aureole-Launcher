package dev.mnascimentos.aureole.feature.home.components.widgets.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** The size of a widget inside its card by fit, within what its provider allows (widgets-refactor RF-07). */
class WidgetFitTest {

    private val provider = WidgetProviderSize(minWidth = 100f, minHeight = 50f)

    private fun assertSize(expected: WidgetSizeDp, actual: WidgetSizeDp) {
        assertEquals(expected.width, actual.width, TOLERANCE)
        assertEquals(expected.height, actual.height, TOLERANCE)
    }

    @Test
    fun `stretch fills the card`() {
        assertEquals(WidgetSizeDp(240f, 200f), widgetContentSize(240f, 200f, WidgetFit.STRETCH, provider))
    }

    @Test
    fun `fit keeps the provider's proportion, as big as the card allows`() {
        assertSize(WidgetSizeDp(240f, 120f), widgetContentSize(240f, 200f, WidgetFit.FIT, provider))
        assertSize(WidgetSizeDp(200f, 100f), widgetContentSize(200f, 240f, WidgetFit.FIT, provider))
    }

    @Test
    fun `original keeps the provider's size, never bigger than the card`() {
        assertEquals(WidgetSizeDp(100f, 50f), widgetContentSize(240f, 200f, WidgetFit.ORIGINAL, provider))
        assertEquals(WidgetSizeDp(80f, 40f), widgetContentSize(80f, 40f, WidgetFit.ORIGINAL, provider))
    }

    @Test
    fun `an axis the provider does not resize keeps its own size in every fit`() {
        val fixedHeight = provider.copy(resizesVertically = false)

        assertEquals(WidgetSizeDp(240f, 50f), widgetContentSize(240f, 200f, WidgetFit.STRETCH, fixedHeight))
        assertEquals(WidgetSizeDp(240f, 50f), widgetContentSize(240f, 200f, WidgetFit.FIT, fixedHeight))
    }

    @Test
    fun `a resized axis never goes under the provider's minResize size, unless the card is smaller`() {
        val tallMinimum = provider.copy(minResizeHeight = 80f)

        assertEquals(WidgetSizeDp(100f, 80f), widgetContentSize(240f, 200f, WidgetFit.ORIGINAL, tallMinimum))
        assertEquals(WidgetSizeDp(100f, 60f), widgetContentSize(240f, 60f, WidgetFit.ORIGINAL, tallMinimum))
    }

    @Test
    fun `a provider with no size stretches to the card`() {
        val unknown = WidgetProviderSize(minWidth = 0f, minHeight = 0f)

        assertEquals(WidgetSizeDp(240f, 200f), widgetContentSize(240f, 200f, WidgetFit.FIT, unknown))
    }

    @Test
    fun `a saved fit reads back, and none or an unknown one is stretch, the look widgets always had`() {
        WidgetFit.entries.forEach { assertEquals(it, WidgetFit.fromKey(it.key)) }
        assertEquals(WidgetFit.STRETCH, WidgetFit.fromKey(null))
        assertEquals(WidgetFit.STRETCH, WidgetFit.fromKey("zoom"))
    }

    private companion object {
        const val TOLERANCE = 0.001f
    }
}
