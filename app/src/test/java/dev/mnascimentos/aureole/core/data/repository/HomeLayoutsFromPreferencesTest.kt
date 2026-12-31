package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.core.data.db.HomeLayoutEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeLayoutsFromPreferencesTest {

    @Test
    fun `when nothing is saved, should have no rows`() {
        assertEquals(emptyList<HomeLayoutEntity>(), homeLayoutsFromPreferences(emptyMap<String, Any>()))
    }

    @Test
    fun `when portrait has its own layout, should ignore the legacy one`() {
        val rows = homeLayoutsFromPreferences(mapOf("grid_items_json" to "[1]", "grid_items_portrait_json" to "[2]"))

        assertEquals(listOf(HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, "[2]")), rows)
    }

    @Test
    fun `when only landscape is saved, should leave portrait as never saved`() {
        val rows = homeLayoutsFromPreferences(mapOf("grid_items_landscape_json" to "[]"))

        assertEquals(listOf(HomeLayoutEntity(HomeLayoutEntity.LANDSCAPE, "[]")), rows)
    }

    @Test
    fun `when only the unreadable copy is left, should keep it without a layout`() {
        val rows = homeLayoutsFromPreferences(mapOf("grid_items_portrait_unreadable_json" to "{"))

        assertEquals(listOf(HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, unreadableJson = "{")), rows)
    }
}
