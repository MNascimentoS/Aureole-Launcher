package dev.mnascimentos.aureole.core.data.cache

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.Drawable
import android.util.LruCache
import dev.mnascimentos.aureole.core.data.model.IconCacheNaming
import dev.mnascimentos.aureole.core.data.model.ThemedGlyphRenderer
import java.io.File
import java.io.FileOutputStream

/** Glyphs are small (a 96 px mask each): enough room for every app of a full phone. */
private const val GLYPH_MEMORY_CACHE_SIZE = 600
private const val PNG_QUALITY = 100

/**
 * The themed glyphs of the apps, in memory and in [cacheDir], next to their icons. A glyph is drawn once, from the
 * system icon of the app, which still has its layers (the monochrome one, when the app has it), and only read
 * afterwards: an app looks the same whether its icon is in memory or came back from the disk (themed-icons RF-01).
 */
class ThemedGlyphStore(private val cacheDir: File) {

    private val memory = LruCache<String, Bitmap>(GLYPH_MEMORY_CACHE_SIZE)

    /** Whether the glyph of [packageName] is already stored. */
    fun has(packageName: String): Boolean = fileOf(packageName).exists()

    /** Draws the glyph of [packageName] from its system icon [drawable] and stores it. */
    fun store(packageName: String, drawable: Drawable): Bitmap {
        val glyph = ThemedGlyphRenderer.render(drawable)
        memory.put(packageName, glyph)
        try {
            FileOutputStream(fileOf(packageName)).use { out ->
                glyph.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, out)
            }
        } catch (_: Exception) {
            // Ignore disk write errors: the glyph stays in memory and is drawn again next time.
        }
        return glyph
    }

    /** The stored glyph of [packageName], from memory or from the disk; null when there is none. */
    fun read(packageName: String): Bitmap? = memory[packageName] ?: decode(fileOf(packageName))?.also {
        memory.put(packageName, it)
    }

    fun remove(packageName: String) {
        memory.remove(packageName)
        fileOf(packageName).delete()
    }

    private fun decode(file: File): Bitmap? {
        if (!file.exists()) return null
        val bitmap = try {
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (_: Exception) {
            null
        }
        if (bitmap == null) file.delete()
        return bitmap
    }

    private fun fileOf(packageName: String): File = File(cacheDir, IconCacheNaming.glyphFileName(packageName))
}
