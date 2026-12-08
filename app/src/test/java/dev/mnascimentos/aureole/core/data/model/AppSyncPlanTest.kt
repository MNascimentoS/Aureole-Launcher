package dev.mnascimentos.aureole.core.data.model

import dev.mnascimentos.aureole.core.data.db.AppInfoEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** A sync touches only what changed, so returning to the home with nothing new writes and reloads nothing. */
class AppSyncPlanTest {

    private fun app(pkg: String, label: String = pkg, updated: Long = 1L, activity: String = "$pkg.Main") =
        AppInfoEntity(packageName = pkg, label = label, activityName = activity, lastUpdated = updated)

    @Test
    fun `nothing installed, updated or removed changes nothing`() {
        val stored = listOf(app("mail"), app("notes"))

        val plan = planAppSync(stored, listOf(app("notes"), app("mail")))

        assertFalse(plan.isChanged)
        assertTrue(plan.changedIcons.isEmpty())
        assertTrue(plan.removed.isEmpty())
    }

    @Test
    fun `a new or updated app reloads its icon, the others keep theirs`() {
        val plan = planAppSync(
            stored = listOf(app("mail"), app("notes")),
            installed = listOf(app("mail", updated = 2L), app("notes"), app("maps"))
        )

        assertTrue(plan.isChanged)
        assertEquals(setOf("mail", "maps"), plan.changedIcons)
    }

    @Test
    fun `a renamed app (another language) is written, without reloading its icon`() {
        val plan = planAppSync(listOf(app("mail", label = "Mail")), listOf(app("mail", label = "Correio")))

        assertTrue(plan.isChanged)
        assertTrue(plan.changedIcons.isEmpty())
    }

    @Test
    fun `a removed app is dropped and its icon can go`() {
        val plan = planAppSync(listOf(app("mail"), app("notes")), listOf(app("mail")))

        assertTrue(plan.isChanged)
        assertEquals(setOf("notes"), plan.removed)
        assertEquals(listOf("mail"), plan.entities.map { it.packageName })
    }

    @Test
    fun `a package with two launcher activities keeps the last one, as before`() {
        val plan = planAppSync(emptyList(), listOf(app("mail", activity = "A"), app("mail", activity = "B")))

        assertEquals(listOf("B"), plan.entities.map { it.activityName })
    }
}
