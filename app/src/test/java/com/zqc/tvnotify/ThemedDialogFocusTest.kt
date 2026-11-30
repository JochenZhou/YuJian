package com.zqc.tvnotify

import android.app.Activity
import android.os.Looper
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertSame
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
            assertSame("Explicit first-track focus must be applied to the shown dialog",
                dialog.itemViews[2], dialog.currentFocus)
        } finally {
            dialog.dismiss()
            controller.pause().stop().destroy()
        }
    }
}
