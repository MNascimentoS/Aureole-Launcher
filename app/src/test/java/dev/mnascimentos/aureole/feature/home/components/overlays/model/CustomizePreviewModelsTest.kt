package dev.mnascimentos.aureole.feature.home.components.overlays.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CustomizePreviewModelsTest {

    @Test
    fun `the sample month starts on its weekday and fills whole weeks`() {
        val weeks = calendarWeeks(firstWeekday = 4, days = 31, columns = 7)

        assertEquals(listOf(null, null, null, null, 1, 2, 3), weeks.first())
        assertTrue(weeks.all { it.size == 7 })
        assertEquals((1..31).toList(), weeks.flatten().filterNotNull())
    }

    @Test
    fun `a month that ends on the last column has no empty week after it`() {
        val weeks = calendarWeeks(firstWeekday = 0, days = 28, columns = 7)

        assertEquals(4, weeks.size)
    }

    @Test
    fun `every item has its own action sheet sentence`() {
        val sentences = CustomizeAddItem.entries.map { it.sheetTextRes }
        assertEquals(sentences.size, sentences.toSet().size)
    }

    @Test
    fun `the preview draws three different installed apps`() {
        val installed = ('a'..'j').map { it.toString() }

        val drawn = previewApps(installed, Random(7))

        assertEquals(PREVIEW_APPS, drawn.size)
        assertEquals(drawn.distinct(), drawn)
        assertTrue(installed.containsAll(drawn))
    }

    @Test
    fun `the draw is not the first three in order every time`() {
        val installed = ('a'..'j').map { it.toString() }

        val draws = (0 until 20).map { seed -> previewApps(installed, Random(seed)) }.distinct()

        assertTrue(draws.size > 1)
        assertTrue(draws.any { it != installed.take(PREVIEW_APPS) })
    }

    @Test
    fun `with fewer than three apps the preview shows the ones there are, never a fake one (D-04 C)`() {
        assertEquals(listOf("only"), previewApps(listOf("only"), Random(1)))
        assertEquals(setOf("a", "b"), previewApps(listOf("a", "b"), Random(1)).toSet())
    }

    @Test
    fun `with no app the preview shows none`() {
        assertEquals(emptyList<String>(), previewApps(emptyList<String>(), Random(1)))
    }

    @Test
    fun `the folder icon is one of the folder icons, the generic folder when there is none`() {
        val keys = listOf("work", "chat", "movie")

        assertTrue(previewFolderIcon(keys, Random(3)) in keys)
        assertEquals("folder", previewFolderIcon(emptyList(), Random(3)))
    }

    @Test
    fun `the same seed gives the same draw, so the screenshots do not change`() {
        val installed = ('a'..'j').map { it.toString() }
        val keys = listOf("work", "chat", "movie")

        val first = hubPreviewSample(installed, keys, seed = 42)

        assertEquals(first, hubPreviewSample(installed, keys, seed = 42))
        assertEquals(PREVIEW_APPS, first.apps.size)
        assertTrue(first.folderIcon in keys)
    }

    @Test
    fun `the preview sheet draws anew unless a seed is given`() {
        assertEquals(null, AddSheetLook().previewSeed)
        assertEquals(null, AddWidgetsOptions().previewSeed)
        assertEquals(9, AddSheetLook(previewSeed = 9).previewSeed)
    }
}
