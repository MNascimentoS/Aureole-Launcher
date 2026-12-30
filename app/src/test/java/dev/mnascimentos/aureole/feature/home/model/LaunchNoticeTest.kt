package dev.mnascimentos.aureole.feature.home.model

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.repository.GridSource
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.launch.LaunchPlace
import dev.mnascimentos.aureole.core.launch.LaunchRequest
import dev.mnascimentos.aureole.core.launch.LaunchResult
import dev.mnascimentos.aureole.core.launch.LaunchTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LaunchNoticeTest {

    private val browser = TextResource.fromString("Browser")
    private val fromHome = LaunchRequest(LaunchTarget.App(BROWSER), LaunchPlace.Home, browser)
    private val fromQuickButton = LaunchRequest(LaunchTarget.App(BROWSER), LaunchPlace.QuickButton, browser)

    @Test
    fun `an app that opened shows no notice and syncs nothing`() {
        assertNull(launchNoticeFor(fromHome, LaunchResult.Opened))
        assertNull(packageToSyncAfter(fromHome, LaunchResult.Opened))
    }

    @Test
    fun `an uninstalled app names what did not open and syncs its package`() {
        assertEquals(
            TextResource.fromResId(R.string.home_launch_could_not_open, browser),
            launchNoticeFor(fromHome, LaunchResult.Uninstalled)
        )
        assertEquals(BROWSER, packageToSyncAfter(fromHome, LaunchResult.Uninstalled))
    }

    @Test
    fun `an installed app that did not open names it and syncs nothing`() {
        assertEquals(
            TextResource.fromResId(R.string.home_launch_could_not_open, browser),
            launchNoticeFor(fromHome, LaunchResult.Failed)
        )
        assertNull(packageToSyncAfter(fromHome, LaunchResult.Failed))
    }

    @Test
    fun `a quick button whose app is gone says the app was uninstalled`() {
        assertEquals(
            TextResource.fromResId(R.string.home_launch_app_uninstalled),
            launchNoticeFor(fromQuickButton, LaunchResult.Uninstalled)
        )
        assertEquals(BROWSER, packageToSyncAfter(fromQuickButton, LaunchResult.Uninstalled))
    }

    @Test
    fun `a quick button that did not open names the button`() {
        assertEquals(
            TextResource.fromResId(R.string.home_launch_could_not_open, browser),
            launchNoticeFor(fromQuickButton, LaunchResult.Failed)
        )
    }

    @Test
    fun `with no name the notice says this app`() {
        val unnamed = LaunchRequest(LaunchTarget.App(BROWSER), LaunchPlace.Folder)

        assertEquals(
            TextResource.fromResId(
                R.string.home_launch_could_not_open,
                TextResource.fromResId(R.string.home_launch_this_app)
            ),
            launchNoticeFor(unnamed, LaunchResult.Failed)
        )
    }

    @Test
    fun `the assistant has no package to sync`() {
        val assistant = LaunchRequest(LaunchTarget.Assistant, LaunchPlace.QuickButton, browser)

        assertNull(packageToSyncAfter(assistant, LaunchResult.Uninstalled))
    }

    @Test
    fun `a layout that read well shows no notice, the other two say what the home shows`() {
        assertNull(gridNoticeFor(GridSource.Read))
        assertEquals(TextResource.fromResId(R.string.home_layout_restored), gridNoticeFor(GridSource.LastGood))
        assertEquals(TextResource.fromResId(R.string.home_layout_unreadable), gridNoticeFor(GridSource.Default))
    }

    private companion object {
        const val BROWSER = "com.example.browser"
    }
}
