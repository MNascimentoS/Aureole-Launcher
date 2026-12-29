package dev.mnascimentos.aureole.feature.backup.model

import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupContents
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** One line of "What's inside" in the backup detail. */
enum class BackupInsideKind { GROUPS, FOLDERS, FAVORITES, GRID, WIDGETS, CLOCK, SETTINGS, WALLPAPER }

/** A line of "What's inside": what it is and, for the counted ones, how many. */
data class BackupInsideLine(val kind: BackupInsideKind, val count: Int? = null)

/**
 * The lines of "What's inside", in this order: the groups, folders and favorites of the database, the grid, the
 * widgets, the clock, the settings and, when the copy has it, the background photo. Without [contents] (not read
 * yet, or unreadable) only the parts every copy has are listed.
 */
fun backupInsideLines(contents: HomeBackupContents?): List<BackupInsideLine> {
    val always = listOf(BackupInsideLine(BackupInsideKind.GRID))
    val settings = listOf(BackupInsideLine(BackupInsideKind.CLOCK), BackupInsideLine(BackupInsideKind.SETTINGS))
    if (contents == null) return always + settings
    return listOf(
        BackupInsideLine(BackupInsideKind.GROUPS, contents.groups),
        BackupInsideLine(BackupInsideKind.FOLDERS, contents.folders),
        BackupInsideLine(BackupInsideKind.FAVORITES, contents.favorites)
    ) + always + BackupInsideLine(BackupInsideKind.WIDGETS, contents.widgets) + settings +
        listOfNotNull(BackupInsideLine(BackupInsideKind.WALLPAPER).takeIf { contents.hasWallpaper })
}

/** When a copy was made, as the sheet shows it: the date and the time, in the phone's language and time zone. */
fun backupDateLabel(createdAt: Long, locale: Locale, zone: ZoneId = ZoneId.systemDefault()): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .withLocale(locale)
        .format(Instant.ofEpochMilli(createdAt).atZone(zone))
