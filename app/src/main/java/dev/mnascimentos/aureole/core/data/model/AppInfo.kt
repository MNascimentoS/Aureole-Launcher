package dev.mnascimentos.aureole.core.data.model

import android.content.ComponentName
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import java.text.Normalizer
import androidx.compose.ui.graphics.Color as ComposeColor

private const val DEFAULT_TINT_COLOR_INT = 0xFFE2E2E2.toInt()

/** Accents left as separate marks by NFD: dropping them leaves the plain letter. */
private val COMBINING_MARKS = Regex("\\p{InCombiningDiacriticalMarks}+")

data class AppInfo(
    val label: String,
    val packageName: String,
    val componentName: ComponentName,
    val icon: Drawable,
    /** Where the stored themed glyph of the app comes from; null works it out from [icon] each time. */
    val glyphSource: ThemedGlyphSource? = null,
) {
    @Transient
    private var cachedIconBitmap: ImageBitmap? = null

    @Transient
    private var cachedThemedBitmap: ImageBitmap? = null

    @Transient
    private var cachedThemedColor: Int? = null

    /**
     * The label as the search compares it, without accents and in lower case; worked out once per app instead of on
     * every letter typed.
     */
    @delegate:Transient
    val searchLabel: String by lazy {
        Normalizer.normalize(label, Normalizer.Form.NFD).replace(COMBINING_MARKS, "").lowercase()
    }

    /** The package name in lower case, for the search; worked out once per app. */
    @delegate:Transient
    val searchPackage: String by lazy { packageName.lowercase() }

    val firstLetter: Char
        get() = label.trimStart().firstOrNull()?.uppercaseChar() ?: '#'

    /** True when [getIconBitmap] has no system mask, so the UI can clip it with the user's radius. */
    val isFullBleedIcon: Boolean
        get() = icon is AdaptiveIconDrawable || icon is FullBleedIconDrawable

    fun getIconBitmap(): ImageBitmap {
        cachedIconBitmap?.let { return it }
        val bitmap = AppIconHelper.drawableToImageBitmap(icon)
        cachedIconBitmap = bitmap
        return bitmap
    }

    @Composable
    fun getDisplayIconBitmap(
        isThemed: Boolean,
        tintColor: ComposeColor = ComposeColor(DEFAULT_TINT_COLOR_INT)
    ): ImageBitmap {
        val argb = tintColor.toArgb()
        return remember(packageName, isThemed, argb) {
            if (isThemed) {
                getThemedIconBitmap(argb)
            } else {
                getIconBitmap()
            }
        }
    }

    /**
     * The themed icon: the stored monochrome glyph of the app ([glyphSource], the icon cache) painted in
     * [tintColor]. Without a source (previews, tests) the glyph is worked out from [icon] by the same rule.
     */
    fun getThemedIconBitmap(tintColor: Int): ImageBitmap {
        val cached = if (cachedThemedColor == tintColor) cachedThemedBitmap else null
        if (cached != null) return cached
        val glyph = glyphSource?.glyphFor(packageName, componentName) ?: ThemedGlyphRenderer.render(icon)
        val tinted = ThemedGlyphRenderer.tinted(glyph, tintColor)
        cachedThemedColor = tintColor
        return tinted.asImageBitmap().also { cachedThemedBitmap = it }
    }
}
