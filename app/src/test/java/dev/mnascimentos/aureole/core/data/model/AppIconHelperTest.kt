package dev.mnascimentos.aureole.core.data.model

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AppIconHelperTest {

    @Test
    fun testDrawableToImageBitmap() {
        val drawable = ColorDrawable(Color.RED)
        val bitmap = AppIconHelper.drawableToImageBitmap(drawable)
        assertNotNull(bitmap)
    }
}
