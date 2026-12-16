package dev.mnascimentos.aureole.feature.settings.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemedIconsPreviewTest {

    private val delta = 0.0001f

    private fun app(packageName: String, label: String = packageName) = PreviewAppRef(packageName, label)

    private val device = listOf(
        app("z.notes", "Notes"),
        app("dialer", "Phone"),
        app("contacts", "Contacts"),
        app("calendar", "Calendar"),
        app("camera", "Camera"),
        app("sms", "Messages"),
        app("a.maps", "Maps")
    )

    @Test
    fun `when the device has the four system apps, should show them in order`() {
        val resolved = listOf(listOf("dialer"), listOf("contacts"), listOf("calendar"), listOf("camera"), listOf("sms"))

        assertEquals(listOf("dialer", "contacts", "calendar", "camera"), themedIconsPreviewPackages(resolved, device))
    }

    @Test
    fun `when one of the four is missing, should fill in with the next shortcut in order`() {
        val resolved = listOf(listOf("dialer"), emptyList(), listOf("calendar"), listOf("camera"), listOf("sms"))

        assertEquals(listOf("dialer", "calendar", "camera", "sms"), themedIconsPreviewPackages(resolved, device))
    }

    @Test
    fun `when the default answer is not an installed app, should take the next app that answers`() {
        val resolved = listOf(listOf("android", "dialer"), listOf("not.in.the.list"))

        assertEquals("dialer", themedIconsPreviewPackages(resolved, device).first())
    }

    @Test
    fun `when the shortcuts are not enough, should complete from A to Z without repeating an app`() {
        val resolved = listOf(listOf("dialer"), listOf("dialer"), listOf("camera"))

        assertEquals(listOf("dialer", "camera", "calendar", "contacts"), themedIconsPreviewPackages(resolved, device))
    }

    @Test
    fun `when the device has fewer than four apps, should show the ones there are`() {
        val two = listOf(app("b", "Beta"), app("a", "alpha"))

        assertEquals(listOf("a", "b"), themedIconsPreviewPackages(emptyList(), two))
        assertEquals(emptyList<String>(), themedIconsPreviewPackages(listOf(listOf("dialer")), emptyList()))
    }

    @Test
    fun `when the switch is tapped, should show the preview and count the tap`() {
        val tapped = ThemedIconsPreviewState().tapped()

        assertTrue(tapped.isShown)
        assertEquals(1, tapped.taps)
    }

    @Test
    fun `when the stay of the last tap is over, should hide the preview`() {
        assertFalse(ThemedIconsPreviewState().tapped().stayOver(tap = 1).isShown)
    }

    @Test
    fun `when a newer tap restarted the stay, should keep the preview through the older wait`() {
        val twice = ThemedIconsPreviewState().tapped().tapped()

        assertTrue(twice.stayOver(tap = 1).isShown)
        assertFalse(twice.stayOver(tap = 2).isShown)
    }

    @Test
    fun `when a picker is open, should show its preview whatever the switch did`() {
        val shown = ThemedIconsPreviewState().tapped()

        assertEquals(
            AppearancePreviewKind.PICKER,
            appearancePreviewKind(SettingsInnerKind.PALETTE, shown, isLandscape = false)
        )
        assertEquals(
            AppearancePreviewKind.PICKER,
            appearancePreviewKind(SettingsInnerKind.BACKGROUND, ThemedIconsPreviewState(), isLandscape = true)
        )
    }

    @Test
    fun `when on the list, should show the themed icons only while their preview is up`() {
        assertNull(appearancePreviewKind(null, ThemedIconsPreviewState(), isLandscape = false))
        assertEquals(
            AppearancePreviewKind.THEMED_ICONS,
            appearancePreviewKind(null, ThemedIconsPreviewState().tapped(), isLandscape = false)
        )
    }

    @Test
    fun `when in landscape, should keep the list with nothing beside it`() {
        assertNull(appearancePreviewKind(null, ThemedIconsPreviewState().tapped(), isLandscape = true))
    }

    @Test
    fun `when on the list in portrait, should keep the room of the themed icons so the sheet does not move`() {
        val tall = THEMED_ICONS_ROOM_MIN_SCREEN_DP
        assertEquals(true, keepsThemedIconsRoom(inner = null, isLandscape = false, screenHeightDp = tall))
        assertEquals(false, keepsThemedIconsRoom(inner = null, isLandscape = true, screenHeightDp = tall))
        assertEquals(false, keepsThemedIconsRoom(SettingsInnerKind.PALETTE, isLandscape = false, screenHeightDp = tall))
        // A short screen has no room to spare: the sheet keeps the height it has in the Customize (D-53).
        assertEquals(false, keepsThemedIconsRoom(inner = null, isLandscape = false, screenHeightDp = tall - 1))
    }

    @Test
    fun `when the pulse runs, should shrink, come back over its size and settle`() {
        val m = ThemedIconsPreviewMetrics

        assertEquals(1f, themedPulseScale(0f), delta)
        assertEquals(m.SHRINK_SCALE, themedPulseScale(m.SHRINK_AT), delta)
        assertEquals(m.BOUNCE_SCALE, themedPulseScale(m.BOUNCE_AT), delta)
        assertEquals(1f, themedPulseScale(1f), delta)
        assertTrue(themedPulseScale(m.SHRINK_AT / 2) in m.SHRINK_SCALE..1f)
        assertTrue(themedPulseScale((m.SHRINK_AT + m.BOUNCE_AT) / 2) in m.SHRINK_SCALE..m.BOUNCE_SCALE)
        assertTrue(themedPulseScale((m.BOUNCE_AT + 1f) / 2) in 1f..m.BOUNCE_SCALE)
    }

    @Test
    fun `when the pulse runs, should swap the icons in a fade while it is small`() {
        val m = ThemedIconsPreviewMetrics

        assertEquals(0f, themedPulseFade(0f), delta)
        assertEquals(0f, themedPulseFade(m.FADE_START), delta)
        assertEquals(0.5f, themedPulseFade((m.FADE_START + m.FADE_END) / 2), delta)
        assertEquals(1f, themedPulseFade(m.FADE_END), delta)
        assertEquals(1f, themedPulseFade(1f), delta)
    }

    @Test
    fun `when a tap comes in the middle, should only take the time of what is left`() {
        assertEquals(ThemedIconsPreviewMetrics.PULSE_MS, themedPulseDurationMs(from = 0f, to = 1f))
        assertEquals(ThemedIconsPreviewMetrics.PULSE_MS / 2, themedPulseDurationMs(from = 0.5f, to = 0f))
        assertEquals(0, themedPulseDurationMs(from = 1f, to = 1f))
    }
}
