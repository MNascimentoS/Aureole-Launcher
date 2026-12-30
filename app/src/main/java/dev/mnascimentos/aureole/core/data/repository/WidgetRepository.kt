package dev.mnascimentos.aureole.core.data.repository

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.edit
import dev.mnascimentos.aureole.core.data.model.SavedWidgetStack
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetAppGroup
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetVariant
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetDotsKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

class WidgetRepository(private val context: Context) {

    fun getSavedWidgetIds(): List<Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedIds = prefs.getString(KEY_TOP_WIDGET_IDS, "") ?: ""
        return savedIds.split(",").mapNotNull { it.toIntOrNull() }
    }

    fun saveWidgetIds(ids: List<Int>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_TOP_WIDGET_IDS, ids.joinToString(","))
        }
    }

    fun getWidgetIdsForStack(stackId: String): List<Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedIds = prefs.getString("${KEY_WIDGET_IDS_PREFIX}_$stackId", null)
        return when {
            savedIds != null -> savedIds.split(",").mapNotNull { it.toIntOrNull() }
            stackId == "top_widgets" -> getSavedWidgetIds()
            else -> emptyList()
        }
    }

    fun saveWidgetIdsForStack(stackId: String, ids: List<Int>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString("${KEY_WIDGET_IDS_PREFIX}_$stackId", ids.joinToString(","))
            if (stackId == "top_widgets") {
                putString(KEY_TOP_WIDGET_IDS, ids.joinToString(","))
            }
        }
    }

    /** Every widget id some saved group or the widget row holds, including groups no longer on the grid. */
    fun getAllSavedWidgetIds(): Set<Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.all
            .filterKeys { it == KEY_TOP_WIDGET_IDS || it.startsWith("${KEY_WIDGET_IDS_PREFIX}_") }
            .values
            .flatMap { value -> (value as? String).orEmpty().split(",").mapNotNull { it.toIntOrNull() } }
            .toSet()
    }

    /**
     * Erases the widget ids and the dots (portrait and landscape) of the group [stackId] and returns what it had,
     * for [restoreStack] to write back.
     */
    fun dropStack(stackId: String): SavedWidgetStack {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val dotsKeys = listOf(widgetDotsKey(stackId, isLandscape = false), widgetDotsKey(stackId, isLandscape = true))
        val saved = SavedWidgetStack(
            stackId = stackId,
            widgetIds = getWidgetIdsForStack(stackId),
            dots = dotsKeys
                .filter { prefs.contains("${KEY_WIDGET_DOTS_PREFIX}_$it") }
                .associateWith { prefs.getBoolean("${KEY_WIDGET_DOTS_PREFIX}_$it", true) }
        )
        prefs.edit {
            remove("${KEY_WIDGET_IDS_PREFIX}_$stackId")
            dotsKeys.forEach { remove("${KEY_WIDGET_DOTS_PREFIX}_$it") }
        }
        return saved
    }

    /** Writes back a group erased by [dropStack]. */
    fun restoreStack(saved: SavedWidgetStack) {
        saveWidgetIdsForStack(saved.stackId, saved.widgetIds)
        saved.dots.forEach { (key, value) -> setWidgetDotsState(key, value) }
    }

    fun getSavedWidgetRowHeight(): Float {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getFloat(KEY_WIDGET_ROW_HEIGHT, DEFAULT_WIDGET_ROW_HEIGHT)
    }

    fun saveWidgetRowHeight(heightDp: Float) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putFloat(KEY_WIDGET_ROW_HEIGHT, heightDp)
        }
    }

    /** Reads the dots of [key]; when it was never saved, inherits [fallbackKey] (or on). */
    fun getWidgetDotsState(key: String, fallbackKey: String? = null): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = "${KEY_WIDGET_DOTS_PREFIX}_$key"
        if (prefs.contains(saved) || fallbackKey == null) return prefs.getBoolean(saved, true)
        return prefs.getBoolean("${KEY_WIDGET_DOTS_PREFIX}_$fallbackKey", true)
    }

    fun setWidgetDotsState(key: String, showDots: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putBoolean("${KEY_WIDGET_DOTS_PREFIX}_$key", showDots)
        }
    }

    /** Saves the dots off, portrait and landscape, of every group in [stackIds] (migration of the old switch). */
    fun turnDotsOff(stackIds: Collection<String>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            stackIds.forEach { id ->
                putBoolean("${KEY_WIDGET_DOTS_PREFIX}_${widgetDotsKey(id, isLandscape = false)}", false)
                putBoolean("${KEY_WIDGET_DOTS_PREFIX}_${widgetDotsKey(id, isLandscape = true)}", false)
            }
        }
    }

    /**
     * The last list [getAvailableWidgets] read, or null before the first read: the widget picker opens on it at once
     * and refreshes behind it, so it never shows an empty screen while the providers load.
     */
    @Volatile
    var cachedAvailableWidgets: List<WidgetAppGroup>? = null
        private set

    suspend fun getAvailableWidgets(): List<WidgetAppGroup> = withContext(Dispatchers.IO) {
        val appWidgetManager = AppWidgetManager.getInstance(context) ?: return@withContext emptyList()
        val installed = appWidgetManager.installedProviders
        val pm = context.packageManager

        val grouped = installed.groupBy { it.provider.packageName }
        grouped.mapNotNull { (packageName, providers) ->
            try {
                val appInfo = pm.getApplicationInfo(packageName, 0)
                val appName = pm.getApplicationLabel(appInfo).toString()
                val appIcon = pm.getApplicationIcon(appInfo)

                val densityDpi = context.resources.displayMetrics.densityDpi
                val variants = providers.map { provider ->
                    val label = provider.loadLabel(pm)
                    val preview = provider.loadPreviewImage(context, densityDpi)
                        ?: provider.loadPreviewImage(context, 0)
                    val previewLayout =
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            provider.previewLayout
                        } else {
                            0
                        }

                    val minWidthAdjusted = provider.minWidth + CELL_MARGIN_ESTIMATE_DP
                    val spanX = Math.max(
                        1,
                        Math.ceil(minWidthAdjusted / CELL_SIZE_ESTIMATE_DP).toInt()
                    )

                    val minHeightAdjusted = provider.minHeight + CELL_MARGIN_ESTIMATE_DP
                    val spanY = Math.max(
                        1,
                        Math.ceil(minHeightAdjusted / CELL_SIZE_ESTIMATE_DP).toInt()
                    )

                    WidgetVariant(
                        widgetId = provider.provider.flattenToString(),
                        title = label,
                        previewImage = preview,
                        previewLayoutRes = previewLayout,
                        minSpanX = spanX,
                        minSpanY = spanY,
                        providerInfo = provider
                    )
                }
                WidgetAppGroup(
                    appId = packageName,
                    appName = appName,
                    appIcon = appIcon,
                    availableWidgets = variants.sortedBy { it.title }
                )
            } catch (e: PackageManager.NameNotFoundException) {
                Timber.tag(TAG).e(e, "Failed to load app info for $packageName")
                null
            }
        }.sortedBy { it.appName }
    }.also { cachedAvailableWidgets = it }

    companion object {
        private const val TAG = "WidgetRepository"
        private const val CELL_MARGIN_ESTIMATE_DP = 30
        private const val CELL_SIZE_ESTIMATE_DP = 70.0
        internal const val PREFS_NAME = "aureole_prefs"
        internal const val KEY_TOP_WIDGET_IDS = "top_widget_ids_list"
        internal const val KEY_WIDGET_IDS_PREFIX = "widget_ids_stack"
        private const val KEY_WIDGET_ROW_HEIGHT = "widget_row_height"
        private const val KEY_WIDGET_DOTS_PREFIX = "widget_dots_stack"
        private const val DEFAULT_WIDGET_ROW_HEIGHT = 160f
    }
}
