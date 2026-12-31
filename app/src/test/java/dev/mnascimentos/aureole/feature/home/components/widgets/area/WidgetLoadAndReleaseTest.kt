package dev.mnascimentos.aureole.feature.home.components.widgets.area

import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.fakes.FakeWidgetAreaLinks
import dev.mnascimentos.aureole.fakes.FakeWidgetMigrationFlags
import dev.mnascimentos.aureole.fakes.FakeWidgetStackStorage
import dev.mnascimentos.aureole.fakes.RecordingUndoOffers
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetDotsKey
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The widget area on start and when widgets leave the home, on the plain JVM: the groups read from the saved
 * layouts, the one-time migrations, the dots, the groups dropped with an item and the widget ids let go.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class WidgetLoadAndReleaseTest {

    private val holder = HomeAreasHolder()
    private val storage = FakeWidgetStackStorage()
    private val links = FakeWidgetAreaLinks()
    private val flags = FakeWidgetMigrationFlags()
    private val undo = RecordingUndoOffers()

    private fun TestScope.area() = WidgetArea(holder, storage, flags, links, undo, backgroundScope)

    private val widgets get() = holder.widgetsState.value

    private fun layout(vararg items: LauncherItemState) = holder.updateAreas {
        it.copy(main = it.main.copy(gridItems = items.toList(), portraitGridItems = items.toList()))
    }

    @Test
    fun `start reads the widget row and every group of the layouts, nested ones too`() = runTest {
        storage.stacks["top_widgets"] = listOf(1)
        storage.stacks[GROUP] = listOf(2, 3)
        storage.stacks[NESTED] = listOf(4)
        storage.dots[GROUP] = false
        storage.rowHeight = HEIGHT
        val nested = LauncherItemState(id = NESTED, type = LauncherItemType.WIDGET_LIST)
        layout(
            LauncherItemState(id = GROUP, type = LauncherItemType.WIDGET_LIST),
            LauncherItemState(id = "scroll", type = LauncherItemType.SCROLL_VIEW, children = listOf(nested))
        )

        area().load.loadWidgetSettings()

        assertEquals(listOf(1), widgets.topWidgetIds)
        assertEquals(
            mapOf("top_widgets" to listOf(1), GROUP to listOf(2, 3), NESTED to listOf(4)),
            widgets.widgetStacks
        )
        assertEquals(HEIGHT.dp, widgets.widgetRowHeight)
        assertEquals(false, widgets.widgetStackDots[GROUP])
        // Landscape inherits portrait until it is toggled.
        assertEquals(false, widgets.widgetStackDots[widgetDotsKey(GROUP, isLandscape = true)])
        assertEquals(true, widgets.widgetStackDots[NESTED])
    }

    @Test
    fun `the old dots switch saved off turns the dots of every group off, once`() = runTest {
        flags.legacyDotsOff = true
        storage.stacks[GROUP] = listOf(2, 3)
        layout(LauncherItemState(id = GROUP, type = LauncherItemType.WIDGET_LIST))

        area().load.loadWidgetSettings()

        assertEquals(false, storage.dots[GROUP])
        assertEquals(false, widgets.widgetStackDots[GROUP])
        assertFalse(flags.legacyDotsOff)
    }

    @Test
    fun `a one-widget item of an older layout becomes a group, once`() = runTest {
        flags.areSingleWidgetsMigrated = false
        layout(LauncherItemState(id = SINGLE, type = LauncherItemType.SINGLE_APP_WIDGET, widgetId = 8))

        area().load.loadWidgetSettings()

        assertTrue(flags.areSingleWidgetsMigrated)
        assertEquals(listOf(8), storage.stacks[SINGLE])
        assertEquals(false, storage.dots[SINGLE])
        assertEquals(LauncherItemType.WIDGET_LIST, holder.mainState.value.gridItems.single().type)
        assertEquals(false, links.savedLayouts.single().second)
    }

    @Test
    fun `start lets go of the host ids nothing uses`() = runTest {
        storage.stacks[GROUP] = listOf(1)
        links.hostIds = listOf(1, 2, 3)
        links.folderIds = listOf(3)
        layout(LauncherItemState(id = GROUP, type = LauncherItemType.WIDGET_LIST))

        area().load.loadWidgetSettings()
        runCurrent()

        assertEquals(listOf(2), widgets.widgetIdsToRelease)
    }

    @Test
    fun `no host ids reads nothing and lets nothing go`() = runTest {
        area().release.releaseOrphanWidgetIds()
        runCurrent()

        assertTrue(widgets.widgetIdsToRelease.isEmpty())
    }

    @Test
    fun `an item taken off drops its groups, and the restore writes them back`() = runTest {
        storage.stacks[GROUP] = listOf(5, 6)
        storage.dots[GROUP] = true
        holder.updateWidgetsState { it.copy(widgetStacks = mapOf(GROUP to listOf(5, 6))) }
        val item = LauncherItemState(id = GROUP, type = LauncherItemType.WIDGET_LIST)

        val dropped = area().release.dropWidgetGroups(listOf(item))

        assertEquals(listOf(5, 6), dropped.widgetIds)
        assertFalse(GROUP in storage.stacks)
        assertFalse(GROUP in widgets.widgetStacks)

        dropped.restore()

        assertEquals(listOf(5, 6), storage.stacks[GROUP])
        assertEquals(true, storage.dots[GROUP])
        assertEquals(listOf(5, 6), widgets.widgetStacks[GROUP])
    }

    @Test
    fun `a group still on the other layout keeps its widgets`() = runTest {
        storage.stacks[GROUP] = listOf(5)
        val item = LauncherItemState(id = GROUP, type = LauncherItemType.WIDGET_LIST)
        holder.updateAreas { it.copy(main = it.main.copy(landscapeGridItems = listOf(item))) }

        val dropped = area().release.dropWidgetGroups(listOf(item))

        assertTrue(dropped.widgetIds.isEmpty())
        assertEquals(listOf(5), storage.stacks[GROUP])
    }

    @Test
    fun `toggling the dots changes only the orientation the home is in`() = runTest {
        storage.stacks[GROUP] = listOf(1, 2)
        holder.updateAreas { it.copy(main = it.main.copy(isLandscape = true)) }
        val dots = area().dots

        dots.toggleDots(GROUP)

        val landscapeKey = widgetDotsKey(GROUP, isLandscape = true)
        assertEquals(false, storage.dots[landscapeKey])
        assertEquals(false, widgets.widgetStackDots[landscapeKey])
        assertFalse(GROUP in storage.dots)
    }

    private companion object {
        const val GROUP = "group"
        const val NESTED = "nested"
        const val SINGLE = "single"
        const val HEIGHT = 180f
    }
}
