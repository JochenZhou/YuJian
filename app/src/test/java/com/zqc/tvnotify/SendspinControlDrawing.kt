package com.zqc.tvnotify

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.Drawable
import org.junit.Assert.assertEquals

internal fun captureControlFill(drawable: Drawable, vararg states: Int): Int {
    val fills = mutableListOf<Int>()
    val canvas = object : Canvas() {
        override fun drawRoundRect(rect: RectF, rx: Float, ry: Float, paint: Paint) {
            // Snapshot at draw time: the drawable reuses this Paint for its outline.
            if (paint.style == Paint.Style.FILL) fills.add(paint.color)
        }
    }
    drawable.setBounds(0, 0, 64, 64)
    drawable.state = states
    drawable.draw(canvas)
    assertEquals("Control background must draw exactly one fill", 1, fills.size)
    return fills.single()
}
