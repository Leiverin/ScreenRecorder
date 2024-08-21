package com.volio.vn.boom_project.ui.media.images.image_edit.drawing.renderer

import android.graphics.Bitmap
import android.graphics.Canvas

internal class BitmapRenderer(
    private val bitmap: Bitmap,
) : Renderer {

    override fun render(canvas: Canvas) {
        canvas.drawBitmap(bitmap, 0f, 0f, null)
    }

}