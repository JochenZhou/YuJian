package com.zqc.tvnotify

import android.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [23], qualifiers = "w960dp-h540dp-xhdpi")
class SendspinPlayerFocusTest {
    @Test
    fun `play pause primary has the same neutral idle fill as other controls`() {
        val primary = SendspinControlDrawable(1f, Color.CYAN, primary = true)
        val standard = SendspinControlDrawable(1f, Color.CYAN)
        val expected = Color.argb(13, 255, 255, 255)
        assertEquals(expected, captureControlFill(standard, android.R.attr.state_enabled))
        assertEquals("Unfocused play/pause is not persistently selected", expected,
            captureControlFill(primary, android.R.attr.state_enabled))
    }

    @Test
    fun `play pause highlights on focus or press and returns to neutral after losing focus`() {
        val primary = SendspinControlDrawable(1f, Color.CYAN, primary = true)
        assertEquals(Color.argb(24, 0, 255, 255), captureControlFill(primary,
            android.R.attr.state_enabled, android.R.attr.state_focused))
        assertEquals(Color.argb(42, 0, 255, 255), captureControlFill(primary,
            android.R.attr.state_enabled, android.R.attr.state_focused, android.R.attr.state_pressed))
        assertEquals("Moving focus away must restore the neutral fill", Color.argb(13, 255, 255, 255),
            captureControlFill(primary, android.R.attr.state_enabled))
    }

    @Test
    fun `disabled play pause stays dim even with focus or pressed state`() {
        val primary = SendspinControlDrawable(1f, Color.CYAN, primary = true)
        val expected = Color.argb(5, 255, 255, 255)
        assertEquals(expected, captureControlFill(primary))
        assertEquals(expected, captureControlFill(primary,
            android.R.attr.state_focused, android.R.attr.state_pressed))
    }
}
