package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.data.model.OnboardingProgress
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The holder of the home areas: one update, the progress saved only when it moved, then the effects. */
class HomeAreasHolderTest {

    private val progress = mutableListOf<OnboardingProgress>()
    private val effects = mutableListOf<HomeAreas>()
    private val holder = HomeAreasHolder(
        writeOnboardingProgress = { progress += it },
        afterUpdate = { effects += it }
    )

    @Test
    fun `an update runs the effects with the areas before it and saves no progress that did not move`() {
        val before = holder.areas

        holder.updateClockState { it.copy(clockFontFamily = FONT) }

        assertEquals(FONT, holder.clockState.value.clockFontFamily)
        assertEquals(listOf(before), effects)
        assertTrue(progress.isEmpty())
    }

    @Test
    fun `a change of the onboarding progress is saved once`() {
        holder.updateAreas {
            it.copy(main = it.main.copy(onboarding = it.main.onboarding.copy(isChecklistExpanded = false)))
        }

        assertTrue(progress.single().isChecklistCollapsed)
    }

    @Test
    fun `a raw update skips the progress and the effects`() {
        holder.updateRaw { it.copy(drawer = it.drawer.copy(isAllAppsDrawerOpen = true)) }

        assertTrue(holder.drawerState.value.isAllAppsDrawerOpen)
        assertTrue(effects.isEmpty())
        assertTrue(progress.isEmpty())
    }

    @Test
    fun `each area helper changes only its own area`() {
        holder.updateWidgetsState { it.copy(isWidgetRowEnabled = !it.isWidgetRowEnabled) }
        holder.updateGroupsState { it }
        holder.updateAppearanceState { it }
        holder.updateWallpaperState { it.copy(isCustomWallpaperSet = true) }
        holder.updateDrawerState { it.copy(isAllAppsDrawerOpen = true) }
        holder.updateSystemState { it.copy(showReleaseNotesBottomSheet = true) }

        assertTrue(holder.wallpaperState.value.isCustomWallpaperSet)
        assertTrue(holder.systemState.value.showReleaseNotesBottomSheet)
        assertTrue(holder.drawerState.value.isAllAppsDrawerOpen)
        assertFalse(holder.mainState.value.isGridEditMode)
        assertEquals(6, effects.size)
    }

    private companion object {
        const val FONT = "Montserrat"
    }
}
