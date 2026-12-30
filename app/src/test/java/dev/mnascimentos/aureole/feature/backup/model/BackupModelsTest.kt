package dev.mnascimentos.aureole.feature.backup.model

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupContents
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupOrigin
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupSource
import dev.mnascimentos.aureole.core.data.backup.model.homeWidgetCount
import dev.mnascimentos.aureole.feature.backup.FakeHomeBackups.Companion.NEW_TIME
import dev.mnascimentos.aureole.feature.backup.FakeHomeBackups.Companion.OLD_TIME
import dev.mnascimentos.aureole.feature.backup.FakeHomeBackups.Companion.backupAt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneOffset
import java.util.Locale

class BackupModelsTest {

    @Test
    fun `should list what a copy holds in order, the photo only when it has one`() {
        val contents = HomeBackupContents(groups = 2, folders = 3, favorites = 4, widgets = 1, hasWallpaper = true)

        val lines = backupInsideLines(contents)

        assertEquals(
            listOf(
                BackupInsideLine(BackupInsideKind.GROUPS, 2),
                BackupInsideLine(BackupInsideKind.FOLDERS, 3),
                BackupInsideLine(BackupInsideKind.FAVORITES, 4),
                BackupInsideLine(BackupInsideKind.GRID),
                BackupInsideLine(BackupInsideKind.WIDGETS, 1),
                BackupInsideLine(BackupInsideKind.CLOCK),
                BackupInsideLine(BackupInsideKind.SETTINGS),
                BackupInsideLine(BackupInsideKind.WALLPAPER)
            ),
            lines
        )
        assertTrue(
            BackupInsideKind.WALLPAPER !in backupInsideLines(contents.copy(hasWallpaper = false)).map { it.kind }
        )
    }

    @Test
    fun `without the counts, should list only what every copy has`() {
        assertEquals(
            listOf(BackupInsideKind.GRID, BackupInsideKind.CLOCK, BackupInsideKind.SETTINGS),
            backupInsideLines(null).map { it.kind }
        )
    }

    @Test
    fun `should show the date and the time of a copy in the phone's language`() {
        val label = backupDateLabel(createdAt = 0L, locale = Locale.US, zone = ZoneOffset.UTC)

        assertTrue(label, label.startsWith("Jan 1, 1970"))
        assertTrue(label, label.contains("12:00"))
    }

    @Test
    fun `should name where each copy came from`() {
        assertEquals(R.string.settings_backup_origin_manual, backupOriginLabel(backupAt(OLD_TIME)))
        assertEquals(
            R.string.settings_backup_origin_before_update,
            backupOriginLabel(backupAt(OLD_TIME, HomeBackupOrigin.BEFORE_UPDATE))
        )
        assertEquals(
            R.string.settings_backup_origin_before_restore,
            backupOriginLabel(backupAt(OLD_TIME, HomeBackupOrigin.BEFORE_RESTORE))
        )
        assertEquals(
            R.string.settings_backup_origin_file,
            backupOriginLabel(backupAt(OLD_TIME, HomeBackupOrigin.BEFORE_UPDATE, HomeBackupSource.IMPORTED))
        )
    }

    @Test
    fun `should count each widget once, from the widget lists only`() {
        val values = mapOf<String, Any>(
            "top" to "1,2",
            "stack_a" to "2,3",
            "height" to 180f,
            "other" to "4,5"
        )

        assertEquals(3, homeWidgetCount(values) { it == "top" || it.startsWith("stack_") })
    }

    @Test
    fun `a late count for another copy should not land on the detail open`() {
        val open = BackupUiState().withDetail(backupAt(NEW_TIME))

        val next = open.withContents(backupAt(OLD_TIME), HomeBackupContents(1, 1, 1, 1, hasWallpaper = false))

        assertSame(open, next)
        val closed = BackupUiState()
        assertSame(closed, closed.withContents(backupAt(OLD_TIME), null))
    }

    @Test
    fun `starting an action should clear the old notice`() {
        val failed = BackupUiState().backedUp(null)

        val next = failed.starting(BackupStatus.BACKING_UP)

        assertEquals(BackupNotice.BACKUP_FAILED, failed.notice)
        assertEquals(null, next.notice)
        assertTrue(next.isBusy)
    }
}
