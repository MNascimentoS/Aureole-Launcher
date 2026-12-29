package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.core.content.edit
import androidx.core.net.toUri
import dev.mnascimentos.aureole.core.data.image.decodeWallpaperBitmap
import dev.mnascimentos.aureole.core.data.model.WallpaperAdjustments
import dev.mnascimentos.aureole.core.image.BlurredWallpaperCache
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream

/**
 * The home background: the custom photo, how it is framed and adjusted, and whether it also goes on the lock
 * screen. It has its own preferences file; the keys came from the old settings file ([SettingsAreaMigration]).
 * [systemWallpaper] is the device wallpaper, read on every use so unit tests can replace it.
 */
class WallpaperSettings(
    private val context: Context,
    appearance: AppearanceSettings,
    private val systemWallpaper: () -> SystemWallpaper
) {

    internal val prefs: SharedPreferences
        get() = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isCustomWallpaperSet: Boolean
        get() {
            val isSet = prefs.getBoolean(KEY_IS_CUSTOM_WALLPAPER_SET, false)
            val path = customWallpaperPath
            return isSet && !path.isNullOrEmpty() && File(path).exists()
        }
        set(value) = prefs.edit { putBoolean(KEY_IS_CUSTOM_WALLPAPER_SET, value) }

    var customWallpaperPath: String?
        get() = prefs.getString(KEY_CUSTOM_WALLPAPER_PATH, null)
        set(value) = prefs.edit { putString(KEY_CUSTOM_WALLPAPER_PATH, value) }

    /** "Also use on lock screen"; off until the user turns it on. */
    var applyToLockScreen: Boolean
        get() = prefs.getBoolean(KEY_APPLY_TO_LOCK_SCREEN, false)
        set(value) = prefs.edit { putBoolean(KEY_APPLY_TO_LOCK_SCREEN, value) }

    /** Whether the one-time warning about the lock screen image was already shown. */
    var isLockScreenNoticeSeen: Boolean
        get() = prefs.getBoolean(KEY_LOCK_SCREEN_NOTICE_SEEN, false)
        set(value) = prefs.edit { putBoolean(KEY_LOCK_SCREEN_NOTICE_SEEN, value) }

    var wallpaperScaleType: String
        get() = prefs.getString(KEY_WALLPAPER_SCALE_TYPE, DEFAULT_SCALE_TYPE) ?: DEFAULT_SCALE_TYPE
        set(value) = prefs.edit { putString(KEY_WALLPAPER_SCALE_TYPE, value) }

    /** How the custom photo is framed, dimmed and blurred; absent means the classic look. */
    var wallpaperAdjustments: WallpaperAdjustments
        get() = WallpaperAdjustments.fromJson(prefs.getString(KEY_WALLPAPER_ADJUSTMENTS, null))
        set(value) = prefs.edit {
            val adjustments = value.coerced()
            if (adjustments.isDefault) {
                remove(KEY_WALLPAPER_ADJUSTMENTS)
            } else {
                putString(KEY_WALLPAPER_ADJUSTMENTS, adjustments.toJson())
            }
        }

    /** Puts the home background on the lock screen too, when [applyToLockScreen] is on. */
    val lockScreen: LockScreenWallpaper by lazy { LockScreenWallpaper(context, this, appearance, systemWallpaper) }

    /** Keeps the custom wallpaper aside while a "Restore background" can still be undone. */
    val wallpaperStash: WallpaperUndoStash by lazy { WallpaperUndoStash(context, this, systemWallpaper) }

    /**
     * Makes the blurred copy of the photo on Android 9-11 right after the editor saves, so the home finds it
     * ready. Same radius as the home draws it with: the saved blur in px of this screen. Nothing to do on Android 12+,
     * which blurs live, or without a photo or a blur. Runs on the caller's thread: call it off the main one.
     */
    fun prepareBlurredWallpaper() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return
        val path = customWallpaperPath?.takeIf { isCustomWallpaperSet && it.isNotEmpty() } ?: return
        val blurPx = (wallpaperAdjustments.blurDp * context.resources.displayMetrics.density).toInt()
        BlurredWallpaperCache.obtain(context, File(path), blurPx)
    }

    fun clearCustomWallpaper() {
        val path = customWallpaperPath
        if (!path.isNullOrEmpty()) {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        }
        prefs.edit {
            putBoolean(KEY_IS_CUSTOM_WALLPAPER_SET, false)
            remove(KEY_CUSTOM_WALLPAPER_PATH)
            remove(KEY_WALLPAPER_ADJUSTMENTS)
        }
        BlurredWallpaperCache.clear(context)
    }

    fun saveCustomWallpaper(uriString: String): Boolean = runCatching { writeCustomWallpaper(uriString.toUri()) }
        .onFailure { Timber.tag(TAG).w(it, "Error in saveCustomWallpaper") }
        .getOrDefault(false)

    private fun writeCustomWallpaper(uri: Uri): Boolean {
        val screen = context.resources.displayMetrics
        val bitmap = decodeWallpaperBitmap(
            context.contentResolver,
            uri,
            target = maxOf(screen.widthPixels, screen.heightPixels)
        ) ?: return false
        val file = File(context.filesDir, CUSTOM_WALLPAPER_FILE)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
        }
        bitmap.recycle()
        customWallpaperPath = file.absolutePath
        isCustomWallpaperSet = true
        wallpaperAdjustments = WallpaperAdjustments.DEFAULT
        BlurredWallpaperCache.clear(context)
        return true
    }

    fun restoreDefaultWallpaper() {
        clearCustomWallpaper()
        systemWallpaper().clear()
    }

    companion object {
        const val PREFS_NAME = "aureole_wallpaper_settings_prefs"

        /** The custom photo, in the app files; a factory reset deletes it. */
        const val CUSTOM_WALLPAPER_FILE = "custom_wallpaper.jpg"
        private const val TAG = "WallpaperSettings"
        private const val JPEG_QUALITY = 90
        private const val DEFAULT_SCALE_TYPE = "Crop"
        private const val KEY_IS_CUSTOM_WALLPAPER_SET = "is_custom_wallpaper_set"
        internal const val KEY_CUSTOM_WALLPAPER_PATH = "custom_wallpaper_path"
        private const val KEY_WALLPAPER_SCALE_TYPE = "wallpaper_scale_type"
        private const val KEY_WALLPAPER_ADJUSTMENTS = "wallpaper_adjustments"
        private const val KEY_APPLY_TO_LOCK_SCREEN = "apply_to_lock_screen"
        private const val KEY_LOCK_SCREEN_NOTICE_SEEN = "lock_screen_notice_seen"

        /** Every key this file took over from the old settings file. */
        internal val MIGRATED_KEYS: Set<String> = setOf(
            KEY_IS_CUSTOM_WALLPAPER_SET,
            KEY_CUSTOM_WALLPAPER_PATH,
            KEY_WALLPAPER_SCALE_TYPE,
            KEY_WALLPAPER_ADJUSTMENTS,
            KEY_APPLY_TO_LOCK_SCREEN,
            KEY_LOCK_SCREEN_NOTICE_SEEN
        )
    }
}
