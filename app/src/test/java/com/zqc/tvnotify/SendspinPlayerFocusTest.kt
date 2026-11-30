package com.zqc.tvnotify

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [23], qualifiers = "w960dp-h540dp-xhdpi")
class SendspinPlayerFocusTest {
    private fun centerColor(drawable: SendspinControlDrawable, focused: Boolean): Int {
        drawable.setBounds(0, 0, 64, 64)
        drawable.state = if (focused) intArrayOf(android.R.attr.state_enabled, android.R.attr.state_focused)
        else intArrayOf(android.R.attr.state_enabled)
        val bitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        drawable.draw(Canvas(bitmap))
        return bitmap.getPixel(32, 32)
    }

    @Test fun `play pause primary has neutral idle fill and only highlights when focused`() {
        val accent = Color.CYAN
        val primary = SendspinControlDrawable(1f, accent, primary = true)
        val standard = SendspinControlDrawable(1f, accent)
        assertEquals("Unfocused play/pause is not persistently selected", centerColor(standard, false), centerColor(primary, false))
        assertNotEquals("Focused primary control retains its focus highlight", centerColor(primary, false), centerColor(primary, true))
    }
}
