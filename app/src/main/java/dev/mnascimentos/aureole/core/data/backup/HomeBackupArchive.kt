package dev.mnascimentos.aureole.core.data.backup

import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupManifest
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** What reading a `.aureole` file found. */
internal sealed interface ArchiveReadResult {
    data class Valid(val manifest: HomeBackupManifest) : ArchiveReadResult
    data object NotABackup : ArchiveReadResult
    data object Newer : ArchiveReadResult
}

/**
 * The `.aureole` file a copy of the home is exported to: a zip with the files of the copy side by side (manifest,
 * preferences, database with its `-wal` and `-shm`, wallpaper). Only those names are read back, never a path, and
 * the whole file is capped in size, so an odd zip can neither write outside its folder nor fill the disk.
 */
internal class HomeBackupArchive(
    private val databaseName: String,
    private val maxBytes: Long = MAX_ARCHIVE_BYTES
) {

    private val knownNames: List<String>
        get() = listOf(HomeBackupStore.MANIFEST_FILE, HomeBackupStore.PREFERENCES_FILE) +
            HomeBackupStore.databaseFiles(File(databaseName)).map { it.name } +
            HomeBackupStore.WALLPAPER_FILE

    /** Writes the copy in [directory] to [output] as a zip, manifest first. */
    fun write(directory: File, output: OutputStream) {
        ZipOutputStream(output).use { zip ->
            knownNames.map { File(directory, it) }.filter { it.isFile }.forEach { file ->
                zip.putNextEntry(ZipEntry(file.name))
                file.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }

    /**
     * Unpacks [input] into [directory] and checks it is a copy of the home that a database on [currentVersion] can
     * take: a manifest of this app, readable preferences and a database file no newer than [currentVersion].
     */
    fun read(input: InputStream, directory: File, currentVersion: Int): ArchiveReadResult {
        val unpacked = runCatching { unpack(input, directory) }.isSuccess
        val manifest = File(directory, HomeBackupStore.MANIFEST_FILE).takeIf { unpacked && it.isFile }
            ?.let { HomeBackupManifest.fromJson(it.readText()) }
        val database = File(directory, databaseName)
        val databaseVersion = DatabaseFiles.readVersion(database)
        return when {
            manifest == null || databaseVersion == null || !hasReadablePreferences(directory) ->
                ArchiveReadResult.NotABackup
            manifest.databaseVersion > currentVersion || databaseVersion > currentVersion -> ArchiveReadResult.Newer
            else -> ArchiveReadResult.Valid(
                manifest.copy(
                    databaseVersion = databaseVersion,
                    hasWallpaper = File(directory, HomeBackupStore.WALLPAPER_FILE).isFile
                )
            )
        }
    }

    private fun unpack(input: InputStream, directory: File) {
        var total = 0L
        ZipInputStream(input).use { zip ->
            generateSequence { zip.nextEntry }
                .filter { !it.isDirectory && it.name in knownNames }
                .forEach { entry -> total = copyEntry(zip, File(directory, entry.name), total) }
        }
    }

    /** Copies the current zip entry to [target]; returns [total] plus what it wrote, and fails past [maxBytes]. */
    private fun copyEntry(zip: InputStream, target: File, total: Long): Long {
        var written = total
        target.outputStream().use { out ->
            val buffer = ByteArray(BUFFER_BYTES)
            var read = zip.read(buffer)
            while (read >= 0) {
                written += read
                if (written > maxBytes) throw IOException("The backup file is too large")
                out.write(buffer, 0, read)
                read = zip.read(buffer)
            }
        }
        return written
    }

    private fun hasReadablePreferences(directory: File): Boolean {
        val file = File(directory, HomeBackupStore.PREFERENCES_FILE)
        return file.isFile && runCatching { PreferencesSnapshot.decode(file.readText()) }.isSuccess
    }

    companion object {
        /** A home is a few megabytes at most (the wallpaper is the largest part); far more is not a backup. */
        const val MAX_ARCHIVE_BYTES = 256L * 1024 * 1024
        private const val BUFFER_BYTES = 64 * 1024
    }
}
