package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsRepositoryMethodsTest {

    @Test
    fun testSettingsRepositoryGettersAndSetters() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = SettingsRepository(context)

        repository.clock.resetClockSettings()
        repository.wallpaper.clearCustomWallpaper()
        repository.wallpaper.restoreDefaultWallpaper()

        assertNotNull(repository.clock.clockStyle)
        assertNotNull(repository.clock.clockAlignment)
        assertNotNull(repository.clock.clockFontFamily)
        assertNotNull(repository.clock.clockTimeFormat)
        assertNotNull(repository.clock.clockDateFormat)
        assertNotNull(repository.groups.containerPosition)
        assertNotNull(repository.appearance.selectedThemeName)
        assertNotNull(repository.appearance.selectedFontName)
        assertNotNull(repository.drawer.settingsButtonPosition)
        assertNotNull(repository.drawer.searchIconPosition)
        assertNotNull(repository.wallpaper.wallpaperScaleType)

        repository.checkDefaultLauncher()
    }

    @Test
    fun `swipe down for notifications should be off by default and keep what is saved`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = SettingsRepository(context)
        repository.drawer.prefs.edit().remove("swipe_down_notifications").commit()

        assertFalse(repository.drawer.isSwipeDownNotificationsEnabled)
        repository.drawer.prefs.edit().putBoolean("swipe_down_notifications", true).commit()
        assertTrue(SettingsRepository(context).drawer.isSwipeDownNotificationsEnabled)

        repository.drawer.prefs.edit().remove("swipe_down_notifications").commit()
    }

    @Test
    fun `swipe up for all apps should be off by default and keep what is saved`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = SettingsRepository(context)
        repository.drawer.prefs.edit().remove("swipe_up_all_apps").commit()

        assertFalse(repository.drawer.isSwipeUpAllAppsEnabled)
        repository.drawer.prefs.edit().putBoolean("swipe_up_all_apps", true).commit()
        assertTrue(SettingsRepository(context).drawer.isSwipeUpAllAppsEnabled)

        repository.drawer.prefs.edit().remove("swipe_up_all_apps").commit()
    }
}
