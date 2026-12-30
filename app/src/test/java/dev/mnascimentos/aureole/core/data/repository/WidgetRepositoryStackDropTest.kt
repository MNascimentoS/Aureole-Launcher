package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import androidx.core.content.edit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** A removed widget group loses its saved widgets and dots; its undo writes them back as they were. */
@RunWith(RobolectricTestRunner::class)
class WidgetRepositoryStackDropTest {

    private val context = RuntimeEnvironment.getApplication()
    private lateinit var repository: WidgetRepository

    @Before
    fun setUp() {
        context.getSharedPreferences(WidgetRepository.PREFS_NAME, Context.MODE_PRIVATE).edit { clear() }
        repository = WidgetRepository(context)
    }

    private fun savedKeys(): Set<String> =
        context.getSharedPreferences(WidgetRepository.PREFS_NAME, Context.MODE_PRIVATE).all.keys

    @Test
    fun `dropping a group erases its widgets and both dots and returns them`() {
        repository.saveWidgetIdsForStack("g", listOf(4, 5))
        repository.setWidgetDotsState("g", false)
        repository.setWidgetDotsState("g_landscape", true)
        repository.saveWidgetIdsForStack("other", listOf(6))

        val saved = repository.dropStack("g")

        assertEquals(listOf(4, 5), saved.widgetIds)
        assertEquals(mapOf("g" to false, "g_landscape" to true), saved.dots)
        assertTrue(repository.getWidgetIdsForStack("g").isEmpty())
        assertFalse(savedKeys().any { it.endsWith("_g") || it.endsWith("_g_landscape") })
        assertEquals(listOf(6), repository.getWidgetIdsForStack("other"))
    }

    @Test
    fun `restoring writes back the widgets and only the dots that were saved`() {
        repository.saveWidgetIdsForStack("g", listOf(4))
        repository.setWidgetDotsState("g", false)
        val saved = repository.dropStack("g")

        repository.restoreStack(saved)

        assertEquals(listOf(4), repository.getWidgetIdsForStack("g"))
        assertFalse(repository.getWidgetDotsState("g"))
        assertFalse(repository.getWidgetDotsState("g_landscape", fallbackKey = "g"))
    }

    @Test
    fun `every saved widget id is listed, from groups not on the grid too`() {
        repository.saveWidgetIdsForStack("top_widgets", listOf(1))
        repository.saveWidgetIdsForStack("a", listOf(2, 3))
        repository.saveWidgetIdsForStack("left_behind", listOf(9))
        repository.saveWidgetRowHeight(200f)

        assertEquals(setOf(1, 2, 3, 9), repository.getAllSavedWidgetIds())
    }
}
