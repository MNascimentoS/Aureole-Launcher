package dev.mnascimentos.aureole.core.data.backup.model

import dev.mnascimentos.aureole.core.data.model.parseWidgetIds

/**
 * What a copy of the home holds, as the backup detail lists it: how many groups, folders, favorites and widgets, and
 * whether the custom background photo is in it. The grid, the clock and the settings are always part of a copy.
 */
data class HomeBackupContents(
    val groups: Int,
    val folders: Int,
    val favorites: Int,
    val widgets: Int,
    val hasWallpaper: Boolean
)

/**
 * How many widgets the widget preferences [values] place on the home: the distinct ids of every key that holds a
 * comma separated list of widget ids ([isWidgetIdsKey]), so a widget kept in two lists counts once.
 */
fun homeWidgetCount(values: Map<String, Any>, isWidgetIdsKey: (String) -> Boolean): Int =
    values.asSequence()
        .filter { (key, value) -> value is String && isWidgetIdsKey(key) }
        .flatMap { (_, value) -> parseWidgetIds(value as String) }
        .toSet()
        .size
