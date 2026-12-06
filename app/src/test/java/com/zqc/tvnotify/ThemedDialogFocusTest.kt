package com.zqc.tvnotify

import android.app.Activity
import android.os.Looper
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [23], qualifiers = "w960dp-h540dp-xhdpi")
class ThemedDialogFocusTest {
    @Test
    fun `showing track list focuses first track instead of header action or playing track`() {
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        val controller = Robolectric.buildActivity(Activity::class.java).setup().visible()
        val dialog = ThemedDialogBuilder(controller.get(), Theme.XIUXIAN)
            .setTitle("播放列表")
            .setItems(listOf(
                ThemeDialogItem(title = "切换其他歌单"),
                ThemeDialogItem(title = "从头播放整张歌单"),
                ThemeDialogItem(title = "01. 稻香", defaultFocused = true),
                ThemeDialogItem(title = "02. 晴天", selected = true)
            ))
            .create()
        try {
            dialog.show()
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            val decor = dialog.window!!.decorView
            assertTrue("Dialog must be attached before checking focus", decor.isAttachedToWindow)
            assertTrue("Dialog must have a real layout", decor.width > 0 && decor.height > 0)
            assertFalse("TV focus test must run outside touch mode", decor.isInTouchMode)
            assertSame("Explicit first-track focus must be applied to the shown dialog",
                dialog.itemViews[2], dialog.currentFocus)
            assertTrue(dialog.itemViews[2].hasFocus())
            assertFalse(dialog.itemViews[0].hasFocus())
            assertFalse(dialog.itemViews[3].hasFocus())
            dialog.itemViews[3].requestFocus()
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            assertSame("Initial focus must not prevent later D-pad movement",
                dialog.itemViews[3], dialog.currentFocus)
        } finally {
            dialog.dismiss()
            controller.pause().stop().destroy()
        }
    }

    @Test
    fun `dialog list scrollview clips scrolled items inside viewport and scrolls to initially focused track`() {
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        val controller = Robolectric.buildActivity(Activity::class.java).setup().visible()
        val items = (1..20).map { idx ->
            ThemeDialogItem(
                title = String.format("%02d. 曲目 %d", idx, idx),
                subtitle = "歌手 $idx",
                selected = idx == 15,
                defaultFocused = idx == 15
            )
        }
        val dialog = ThemedDialogBuilder(controller.get(), Theme.XIUXIAN)
            .setTitle("播放列表")
            .setItems(items)
            .create()
        try {
            dialog.show()
            Shadows.shadowOf(Looper.getMainLooper()).idle()

            val playingRow = dialog.itemViews[14]
            assertSame("Playing track must own initial focus", playingRow, dialog.currentFocus)
            assertTrue(playingRow.hasFocus())

            val listColumn = playingRow.parent as android.view.ViewGroup
            val listScroll = listColumn.parent as android.widget.ScrollView
            assertTrue("Dialog list ScrollView must clip children so upper rows never overflow window", listScroll.clipChildren)
            assertTrue("Dialog list ScrollView must clip to padding", listScroll.clipToPadding)
            assertTrue("Long playlist should scroll down to bring playing track into view", listScroll.scrollY > 0)
        } finally {
            dialog.dismiss()
            controller.pause().stop().destroy()
        }
    }
}
