package dev.mnascimentos.aureole.composable.sheets.model

import dev.mnascimentos.aureole.core.data.model.ReleaseNoteSection
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteVersion

private const val RELEASE_VERSION_PARTS = 3

/** Which chip is selected and which one is the installed version's ("Current"; null when none fits). */
data class VersionChips(val selected: String, val current: String?)

/**
 * The "x.y.z" of a version name as numbers; a 4th part (the commit count of the build) is ignored and a missing or
 * non-numeric part counts as 0, so "0.9.87.1234" gives [0, 9, 87].
 */
fun releaseVersionParts(versionName: String): List<Int> {
    val parts = versionName.split('.').take(RELEASE_VERSION_PARTS)
        .map { part -> part.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
    return parts + List(RELEASE_VERSION_PARTS - parts.size) { 0 }
}

/** Compares two version names part by part, using only "x.y.z". */
fun compareReleaseVersions(first: String, second: String): Int =
    releaseVersionParts(first).zip(releaseVersionParts(second))
        .map { (a, b) -> a.compareTo(b) }
        .firstOrNull { it != 0 } ?: 0

/**
 * The note of the installed version: the newest one whose "x.y.z" is not above [installedVersionName]. Null when no
 * note fits (a `0.1.x` dev build is older than every note).
 */
fun currentReleaseVersionName(versions: List<ReleaseNoteVersion>, installedVersionName: String): String? =
    versions.map { it.versionName }
        .filter { compareReleaseVersions(it, installedVersionName) <= 0 }
        .maxWithOrNull(::compareReleaseVersions)

/** Name of the version the release notes sheet opens on: the current one, else the newest; null without versions. */
fun initialReleaseVersionName(versions: List<ReleaseNoteVersion>, installedVersionName: String): String? =
    currentReleaseVersionName(versions, installedVersionName)
        ?: versions.map { it.versionName }.maxWithOrNull(::compareReleaseVersions)

/** The version called [selectedName], or the initial one when that name is not in [versions] anymore. */
fun resolveReleaseVersion(
    versions: List<ReleaseNoteVersion>,
    selectedName: String?,
    installedVersionName: String
): ReleaseNoteVersion? =
    versions.firstOrNull { it.versionName == selectedName }
        ?: versions.firstOrNull { it.versionName == initialReleaseVersionName(versions, installedVersionName) }

/**
 * Whether an update brought notes not read yet: a note above [lastSeenNoteName] (null = none seen) and not above
 * [installedVersionName].
 */
fun hasUnseenReleaseNotes(
    versions: List<ReleaseNoteVersion>,
    lastSeenNoteName: String?,
    installedVersionName: String
): Boolean {
    val current = currentReleaseVersionName(versions, installedVersionName) ?: return false
    return lastSeenNoteName == null || compareReleaseVersions(current, lastSeenNoteName) > 0
}

/** Section titles only help when a version has more than one section; a lone section just lists its cards. */
fun showsSectionTitles(sections: List<ReleaseNoteSection>): Boolean = sections.size > 1
