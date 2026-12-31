package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.core.data.db.HomeLayoutEntity
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Which groups leave the grid, are created or are erased when the grid and the saved groups do not match. */
class HomeGroupsPlanTest {

    private val codec = GridLayoutCodec()

    private fun group(id: String) = LauncherItemState(id = id, type = LauncherItemType.SHORTCUTS_CONTAINER)

    private fun scroll(vararg children: LauncherItemState) =
        LauncherItemState(id = "scroll", type = LauncherItemType.SCROLL_VIEW, children = children.toList())

    private fun saved(orientation: String, vararg items: LauncherItemState) =
        codec.readStored(HomeLayoutEntity(orientation, itemsJson = codec.encode(items.toList())))

    private fun plan(
        portrait: StoredLayout,
        landscape: StoredLayout,
        groups: Set<String>,
        shown: Set<String> = emptySet(),
        isRestorePending: Boolean = false
    ) = planGroups(listOf(portrait, landscape), groups, shown, isRestorePending)

    private val emptyLandscape = saved(HomeLayoutEntity.LANDSCAPE)
    private val neverSaved = codec.readStored(HomeLayoutEntity(HomeLayoutEntity.LANDSCAPE))

    @Test
    fun `a saved group with nothing saved for it leaves, even from a scrolling group, and an empty one stays`() {
        val portrait = saved(HomeLayoutEntity.PORTRAIT, group("empty"), group("lost"), scroll(group("inside")))

        val plan = plan(portrait, emptyLandscape, groups = setOf("empty"))

        assertEquals(setOf("lost", "inside"), plan.withoutContent)
        assertTrue(plan.leftovers.isEmpty())
        val cleaned = portrait.items.withoutItems(plan.withoutContent)
        assertEquals(listOf("empty", "scroll"), cleaned.map { it.id })
        assertTrue(cleaned.last().safeChildren.isEmpty())
    }

    @Test
    fun `the group of a layout never saved is created and never taken for lost`() {
        val plan = plan(saved(HomeLayoutEntity.PORTRAIT), neverSaved, groups = emptySet())

        assertEquals(setOf(GridDefaults.CONTAINER_ITEM_ID), plan.toCreate)
        assertTrue(plan.withoutContent.isEmpty())
    }

    @Test
    fun `a group lost from the saved layout is not created again by the other one never saved`() {
        val portrait = saved(HomeLayoutEntity.PORTRAIT, group(GridDefaults.CONTAINER_ITEM_ID))

        val plan = plan(portrait, neverSaved, groups = emptySet())

        assertEquals(setOf(GridDefaults.CONTAINER_ITEM_ID), plan.withoutContent)
        assertTrue(plan.toCreate.isEmpty())
    }

    @Test
    fun `a group on no layout is left over unless it is on screen`() {
        val plan = plan(
            saved(HomeLayoutEntity.PORTRAIT, group("a")),
            saved(HomeLayoutEntity.LANDSCAPE, group("b")),
            groups = setOf("a", "b", "old", "editing"),
            shown = setOf("editing")
        )

        assertEquals(setOf("old"), plan.leftovers)
        assertTrue(plan.isTidy)
    }

    @Test
    fun `with a layout that cannot be read nothing is erased or taken off`() {
        val lastGood = codec.encode(listOf(group("g")))
        val broken = codec.readStored(
            HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, itemsJson = "{", lastGoodJson = lastGood)
        )

        val plan = plan(broken, saved(HomeLayoutEntity.LANDSCAPE, group("lost")), groups = setOf("old"))

        assertEquals(StoredSource.Unreadable, broken.source)
        assertEquals(GroupsPlan(toCreate = setOf("g")), plan)
    }

    @Test
    fun `with a restore pending nothing is decided`() {
        val portrait = saved(HomeLayoutEntity.PORTRAIT, group("lost"))

        val plan = plan(portrait, neverSaved, groups = setOf("old"), isRestorePending = true)

        assertEquals(GroupsPlan(), plan)
        assertFalse(plan.isTidy)
    }
}
