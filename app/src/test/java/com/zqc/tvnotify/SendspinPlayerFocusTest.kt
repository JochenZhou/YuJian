package com.zqc.tvnotify

import android.graphics.Color
import android.graphics.RectF
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [23], qualifiers = "w960dp-h540dp-xhdpi")
class SendspinPlayerFocusTest {
    private fun buildActivity(): SendspinActivity {
        val activity = Robolectric.buildActivity(SendspinActivity::class.java).get()
        val clazz = SendspinActivity::class.java
        clazz.getDeclaredField("theme").apply { isAccessible = true }.set(activity, Theme.DEFAULT)
        clazz.getDeclaredField("playerBase").apply { isAccessible = true }.set(activity, Color.BLACK)
        clazz.getDeclaredField("accent").apply { isAccessible = true }.set(activity, Theme.DEFAULT.accentColor)
        clazz.getDeclaredMethod("buildUi").apply { isAccessible = true }.invoke(activity)
        activity.setContentView(clazz.getDeclaredField("root").apply { isAccessible = true }.get(activity) as View)
        val status = SendspinRuntime.Status(
            state = "connected", playing = true,
            controllerCommands = setOf("play", "pause", "next", "previous"),
            playerCommands = setOf("volume", "mute")
        )
        clazz.getDeclaredMethod("render", SendspinRuntime.Status::class.java).apply { isAccessible = true }.invoke(activity, status)
        return activity
    }

    @Test fun `primary play pause control is not the initial selected focus target`() {
        val activity = buildActivity()
        val clazz = SendspinActivity::class.java
        val playPause = clazz.getDeclaredField("playPause").apply { isAccessible = true }.get(activity) as ImageButton
        val root = clazz.getDeclaredField("root").apply { isAccessible = true }.get(activity) as ViewGroup
        root.measure(View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY))
        root.layout(0, 0, root.measuredWidth, root.measuredHeight)
        playPause.background.setState(intArrayOf(android.R.attr.state_enabled))
        val unfocused = RectF(playPause.background.bounds)
        playPause.background.setState(intArrayOf(android.R.attr.state_enabled, android.R.attr.state_focused))
        assertFalse("Initial focus should not be forced to the primary transport control", playPause.hasFocus())
        assertEquals("Idle primary icon should not render a focused accent ring", unfocused, RectF(playPause.background.bounds))
    }

    @Test fun `playlist detail focuses the first track while keeping actual playing track marked`() {
        PlaylistStore.update(null)
        PlaylistStore.markActivePlaylist(null)
        val catalog = PlaylistCatalog.parse(
            """{"callback":{"url":"http://ha/play","token":"token"},"playlists":[{"id":"playlist/1","name":"Test list","tracks":[{"id":"track/1","name":"First song","artist":"Artist"},{"id":"track/2","name":"Currently playing","artist":"Artist"}]}]}"""
        )!!
        PlaylistStore.update(catalog)
        PlaylistStore.markActivePlaylist(catalog.playlists.first().id)
        val activity = buildActivity()
        val method = SendspinActivity::class.java.getDeclaredMethod("showPlaylistDetailDialog", PlaylistEntry::class.java).apply { isAccessible = true }
        method.invoke(activity, catalog.playlists.first())
        shadowOf(android.os.Looper.getMainLooper()).idle()
        val dialog = SendspinActivity::class.java.getDeclaredField("playerDialog").apply { isAccessible = true }.get(activity) as ThemedDialog
        assertEquals("切换其他歌单", dialog.itemViews.first().let { (it as ViewGroup).let { group -> (group.getChildAt(0) as? android.widget.TextView)?.text?.toString() ?: collectAllTexts(group).first() } })
        val firstTrackIndex = dialog.itemViews.indexOfFirst { collectAllTexts(it).any { text -> text.contains("01. First song") } }
        val playingTrackIndex = dialog.itemViews.indexOfFirst { collectAllTexts(it).any { text -> text.contains("02. Currently playing") } }
        assertTrue(firstTrackIndex >= 0)
        assertTrue(playingTrackIndex >= 0)
        assertTrue("Dialog default focus should be the first track", dialog.itemViews[firstTrackIndex].hasFocus())
        assertFalse("Default selection is not an assertion that first track is already playing", dialog.itemViews[firstTrackIndex].isSelected)
        assertTrue("Actual playing track retains its selected badge", collectAllTexts(dialog.itemViews[playingTrackIndex]).any { it.contains("正在播放") })
        dialog.dismiss()
        PlaylistStore.update(null)
        PlaylistStore.markActivePlaylist(null)
    }

    private fun collectAllTexts(view: View): List<String> = buildList {
        if (view is android.widget.TextView && view.text.isNotEmpty()) add(view.text.toString())
        if (view is ViewGroup) for (i in 0 until view.childCount) addAll(collectAllTexts(view.getChildAt(i)))
    }
}
