package dev.mnascimentos.aureole.feature.home.components.overlays.model

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import org.junit.Assert.assertEquals
import org.junit.Test

class CustomizeItemsTest {

    @Test
    fun `when listing the rows, should be Layout, Appearance, Behavior, Add widgets to home and Settings`() {
        assertEquals(
            listOf(
                CustomizeAdjustItem.LAYOUT,
                CustomizeAdjustItem.APPEARANCE,
                CustomizeAdjustItem.BEHAVIOR,
                CustomizeAdjustItem.ADD_WIDGETS,
                CustomizeAdjustItem.SETTINGS
            ),
            CustomizeAdjustItem.entries
        )
    }

    @Test
    fun `when reading the rows of the settings' areas, should reuse their titles`() {
        assertEquals(R.string.settings_appearance_title, CustomizeAdjustItem.APPEARANCE.labelRes)
        assertEquals(R.string.settings_behavior_title, CustomizeAdjustItem.BEHAVIOR.labelRes)
    }

    @Test
    fun `when listing the groups, should be Clocks and system before Apps and folders`() {
        assertEquals(
            listOf(CustomizeAddGroup.CLOCKS_AND_SYSTEM, CustomizeAddGroup.APPS_AND_FOLDERS),
            CustomizeAddGroup.entries
        )
    }

    @Test
    fun `when laying out Clocks and system, should be one row with Clock and Quick button`() {
        assertEquals(
            listOf(listOf(CustomizeAddItem.CLOCK, CustomizeAddItem.QUICK_BUTTON)),
            CustomizeAddItem.rowsOf(CustomizeAddGroup.CLOCKS_AND_SYSTEM)
        )
    }

    @Test
    fun `when laying out Apps and folders, should be two rows of two in order`() {
        assertEquals(2, CUSTOMIZE_ADD_COLUMNS)
        assertEquals(
            listOf(
                listOf(CustomizeAddItem.CONTAINER, CustomizeAddItem.APPS_LIST),
                listOf(CustomizeAddItem.SCROLL_GROUP, CustomizeAddItem.WIDGETS)
            ),
            CustomizeAddItem.rowsOf(CustomizeAddGroup.APPS_AND_FOLDERS)
        )
    }

    @Test
    fun `when reading each item, should add today's type`() {
        assertEquals(
            listOf(
                LauncherItemType.CLOCK,
                LauncherItemType.QUICK_BUTTON,
                LauncherItemType.SHORTCUTS_CONTAINER,
                LauncherItemType.APPS_LIST,
                LauncherItemType.SCROLL_VIEW,
                LauncherItemType.WIDGET_LIST
            ),
            CustomizeAddItem.entries.map { it.type }
        )
    }

    @Test
    fun `when reading each item, should have its own name and description`() {
        assertEquals(CustomizeAddItem.entries.size, CustomizeAddItem.entries.map { it.labelRes }.toSet().size)
        assertEquals(CustomizeAddItem.entries.size, CustomizeAddItem.entries.map { it.descriptionRes }.toSet().size)
    }
}
