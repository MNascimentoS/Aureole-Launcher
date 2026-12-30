package dev.mnascimentos.aureole.core.data.backup

import android.content.Context
import android.content.SharedPreferences
import dev.mnascimentos.aureole.core.data.repository.ClockConfigRepository
import dev.mnascimentos.aureole.core.data.repository.FolderRepository
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.core.data.repository.SettingsAreaMigration
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

/**
 * The home preferences (settings of every area, onboarding, grid in both orientations, widgets, clocks and the old
 * folders list) as JSON, keeping each value's type so it can be written back exactly as it was.
 */
internal object PreferencesSnapshot {

    /** Every preferences file that makes up the home. */
    val homePrefsFiles: List<String>
        get() = listOf(SettingsAreaMigration.LEGACY_PREFS_NAME) + SettingsAreaMigration.areaPrefsNames + listOf(
            GridRepository.PREFS_NAME,
            WidgetRepository.PREFS_NAME,
            ClockConfigRepository.PREFS_NAME,
            FolderRepository.PREFS_NAME
        )

    fun capture(context: Context, files: List<String> = homePrefsFiles): String =
        encode(files.associateWith { context.getSharedPreferences(it, Context.MODE_PRIVATE).all.orEmpty() })

    /**
     * Writes [files] back: each file of [names] is cleared and gets the values of the snapshot (none when the snapshot
     * does not have it), after [adjust] had its say on them. Every file is committed before the next one starts.
     */
    fun write(
        context: Context,
        files: Map<String, Map<String, Any>>,
        names: List<String> = homePrefsFiles,
        adjust: (String, Map<String, Any>) -> Map<String, Any> = { _, values -> values }
    ) {
        names.forEach { name ->
            val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
            val values = adjust(name, files[name].orEmpty())
            val editor = prefs.edit().clear()
            values.forEach { (key, value) -> editor.putValue(key, value) }
            if (!editor.commit()) throw IOException("Could not write $name")
        }
    }

    private fun SharedPreferences.Editor.putValue(key: String, value: Any) {
        when (value) {
            is String -> putString(key, value)
            is Boolean -> putBoolean(key, value)
            is Int -> putInt(key, value)
            is Long -> putLong(key, value)
            is Float -> putFloat(key, value)
            is Set<*> -> putStringSet(key, value.filterIsInstance<String>().toSet())
        }
    }

    fun encode(files: Map<String, Map<String, *>>): String {
        val root = JSONObject()
        files.forEach { (file, values) ->
            val entries = JSONObject()
            values.forEach { (key, value) -> encodeValue(value)?.let { entries.put(key, it) } }
            root.put(file, entries)
        }
        return JSONObject().put(KEY_FORMAT, FORMAT_VERSION).put(KEY_FILES, root).toString()
    }

    /** The values of each file, typed as `SharedPreferences` gives them; a value of an unknown type is skipped. */
    fun decode(json: String): Map<String, Map<String, Any>> {
        val files = JSONObject(json).getJSONObject(KEY_FILES)
        return files.keys().asSequence().associateWith { file ->
            val entries = files.getJSONObject(file)
            entries.keys().asSequence().mapNotNull { key ->
                decodeValue(entries.getJSONObject(key))?.let { key to it }
            }.toMap()
        }
    }

    private fun encodeValue(value: Any?): JSONObject? {
        val (type, encoded) = when (value) {
            is String -> TYPE_STRING to value
            is Boolean -> TYPE_BOOLEAN to value
            is Int -> TYPE_INT to value
            is Long -> TYPE_LONG to value
            is Float -> TYPE_FLOAT to value.toDouble()
            is Set<*> -> TYPE_STRING_SET to JSONArray(value.filterIsInstance<String>().sorted())
            else -> return null
        }
        return JSONObject().put(KEY_TYPE, type).put(KEY_VALUE, encoded)
    }

    private fun decodeValue(entry: JSONObject): Any? = when (entry.getString(KEY_TYPE)) {
        TYPE_STRING -> entry.getString(KEY_VALUE)
        TYPE_BOOLEAN -> entry.getBoolean(KEY_VALUE)
        TYPE_INT -> entry.getInt(KEY_VALUE)
        TYPE_LONG -> entry.getLong(KEY_VALUE)
        TYPE_FLOAT -> entry.getDouble(KEY_VALUE).toFloat()
        TYPE_STRING_SET -> entry.getJSONArray(KEY_VALUE).let { array ->
            (0 until array.length()).map { array.getString(it) }.toSet()
        }
        else -> null
    }

    private const val FORMAT_VERSION = 1
    private const val KEY_FORMAT = "format"
    private const val KEY_FILES = "files"
    private const val KEY_TYPE = "t"
    private const val KEY_VALUE = "v"
    private const val TYPE_STRING = "string"
    private const val TYPE_BOOLEAN = "boolean"
    private const val TYPE_INT = "int"
    private const val TYPE_LONG = "long"
    private const val TYPE_FLOAT = "float"
    private const val TYPE_STRING_SET = "stringSet"
}
