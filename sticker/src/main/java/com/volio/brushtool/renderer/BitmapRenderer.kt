package com.volio.brushtool.renderer

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.Log

internal class BitmapRenderer(
    private val bitmap: Bitmap?,
): Renderer {

    override fun renderer(canvas: Canvas) {
        if (bitmap != null) {
            canvas.drawBitmap(bitmap, 0f, 0f, null)
        }
    }

}