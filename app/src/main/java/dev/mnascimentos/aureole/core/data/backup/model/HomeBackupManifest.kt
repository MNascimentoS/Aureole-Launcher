package dev.mnascimentos.aureole.core.data.backup.model

import org.json.JSONObject

/** Why a copy of the home was taken. */
enum class HomeBackupOrigin {
    BEFORE_UPDATE,
    BEFORE_RESTORE,
    MANUAL
}

/** What a copy of the home is: the database version it holds, the app that wrote it, when and why. */
data class HomeBackupManifest(
    val databaseVersion: Int,
    val appVersionCode: Long,
    val createdAt: Long,
    val origin: HomeBackupOrigin,
    val hasWallpaper: Boolean
) {

    fun toJson(): String = JSONObject()
        .put(KEY_FORMAT, FORMAT_VERSION)
        .put(KEY_DATABASE_VERSION, databaseVersion)
        .put(KEY_APP_VERSION_CODE, appVersionCode)
        .put(KEY_CREATED_AT, createdAt)
        .put(KEY_ORIGIN, origin.name)
        .put(KEY_HAS_WALLPAPER, hasWallpaper)
        .toString()

    companion object {
        const val FORMAT_VERSION = 1
        private const val KEY_FORMAT = "format"
        private const val KEY_DATABASE_VERSION = "databaseVersion"
        private const val KEY_APP_VERSION_CODE = "appVersionCode"
        private const val KEY_CREATED_AT = "createdAt"
        private const val KEY_ORIGIN = "origin"
        private const val KEY_HAS_WALLPAPER = "hasWallpaper"

        /** Reads a manifest; anything that is not one written by this app gives null. */
        fun fromJson(json: String): HomeBackupManifest? = runCatching {
            val obj = JSONObject(json)
            require(obj.getInt(KEY_FORMAT) == FORMAT_VERSION)
            HomeBackupManifest(
                databaseVersion = obj.getInt(KEY_DATABASE_VERSION),
                appVersionCode = obj.getLong(KEY_APP_VERSION_CODE),
                createdAt = obj.getLong(KEY_CREATED_AT),
                origin = HomeBackupOrigin.valueOf(obj.getString(KEY_ORIGIN)),
                hasWallpaper = obj.getBoolean(KEY_HAS_WALLPAPER)
            )
        }.getOrNull()
    }
}
