package com.zqc.tvnotify

import android.graphics.Color
import android.view.View
import android.widget.ImageButton
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [23], qualifiers = "w960dp-h540dp-xhdpi")
class SendspinPlayerFocusTest {
    @Test fun `opening an already-playing player does not focus the selected primary play-pause button`() {
        SendspinRuntime.shutdown()
        val runtime = SendspinRuntime.init(RuntimeEnvironment.getApplication())
        val status = SendspinRuntime.Status(
            state = "connected", playing = true,
            controllerCommands = setOf("pause", "play", "previous", "next"),
            playerCommands = setOf("volume", "mute")
        )
        SendspinRuntime::class.java.getDeclaredField("currentStatus").apply {
            isAccessible = true
            set(runtime, status)
        }
        val controller = Robolectric.buildActivity(SendspinActivity::class.java).create()
        try {
            val activity = controller.get()
            val clazz = SendspinActivity::class.java
            val playPause = clazz.getDeclaredField("playPause").apply { isAccessible = true }.get(activity) as ImageButton
            val playlist = clazz.getDeclaredField("playlistButton").apply { isAccessible = true }.get(activity) as View
            shadowOf(android.os.Looper.getMainLooper()).idle()
            assertTrue("Connected play/pause remains usable", playPause.isEnabled)
            assertFalse("Primary transport action must not be the implicit selected/focused control", playPause.hasFocus())
            assertTrue("Initial focus should land on playlist navigation", playlist.hasFocus())
        } finally {
            runCatching { controller.pause().stop().destroy() }
            SendspinRuntime.shutdown()
        }
    }

    @Test fun `play pause button idle appearance uses the quiet non-primary style`() {
        val context = RuntimeEnvironment.getApplication()
        val button = SendspinIconButton(context, SendspinIcon.PLAY, Color.CYAN, primary = false)
        assertFalse(button.isSelected)
        assertFalse(button.hasFocus())
        assertTrue(button.background is SendspinControlDrawable)
    }
}
