package dev.mnascimentos.aureole.core.data.backup

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.RandomAccessFile

/** A restore of the whole home that has not ended: the copy it puts back, and whether all of it is in place already. */
internal data class RunningRestore(val source: File?, val isApplied: Boolean)

/**
 * The file in `filesDir/db-backup/` that says a restore of the whole home is running, from before the first change to
 * after the last one. Found when the app opens, it means the restore was cut short. It is not the marker of
 * [DatabaseOpenGuard], which is only about a database update that failed.
 */
internal class HomeRestoreMarker(context: Context) {

    private val root = File(context.filesDir, HomeBackupStore.ROOT_DIR)
    private val file = File(root, HomeBackupStore.RESTORE_RUNNING_FILE)

    val isPresent: Boolean get() = file.exists()

    /** The restore that was running, or null when there is none. */
    fun read(): RunningRestore? {
        if (!isPresent) return null
        val lines = file.readLines()
        val source = lines.getOrNull(1)?.takeIf { it.isNotBlank() }?.let { root.resolve(it).normalize() }
        return RunningRestore(source, isApplied = lines.firstOrNull() == APPLIED)
    }

    /**
     * Says the restore of [source] is about to change the home, whose copy is in [safety]. Both copies are settled on
     * disk first, so they are whole even if the phone goes off right after.
     */
    fun begin(source: File, safety: File) {
        listOf(source, safety).flatMap { copy -> copy.walkTopDown().filter { it.isFile } }
            .forEach { copied -> RandomAccessFile(copied, "rw").use { it.fd.sync() } }
        write(RESTORING, source)
    }

    /** Says the whole copy is in place: only tidying up is left, and [source] must not be put back again. */
    fun markApplied(source: File) = write(APPLIED, source)

    fun clear() {
        file.delete()
    }

    /** Replaces the marker in one step, so it is never found half written. */
    private fun write(stage: String, source: File) {
        root.mkdirs()
        val next = File(root, file.name + HomeBackupStore.STAGING_SUFFIX)
        FileOutputStream(next).use {
            it.write("$stage\n${source.relativeToOrSelf(root).path}".toByteArray())
            it.fd.sync()
        }
        if (!next.renameTo(file)) throw IOException("Could not mark the restore")
    }

    private companion object {
        const val RESTORING = "restoring"
        const val APPLIED = "applied"
    }
}
