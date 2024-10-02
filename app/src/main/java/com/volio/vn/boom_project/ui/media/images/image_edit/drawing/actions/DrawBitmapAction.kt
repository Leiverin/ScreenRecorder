package com.volio.vn.boom_project.ui.media.images.image_edit.drawing.actions

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.DrawContext

private var SRC_PAINT = Paint().apply {
    xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC)
}

internal class DrawBitmapAction(
    private val srcBitmap: Bitmap,
    private val srcRect: Rect,
    private val dstRect: Rect,
) : Action {

    override val size: Int
        get() = srcBitmap.byteCount

    override fun perform(context: DrawContext) {
        Canvas(context.brushToolBitmaps.layerBitmap)
            .drawBitmap(srcBitmap, srcRect, dstRect, SRC_PAINT)
    }

    override fun getOppositeAction(context: DrawContext): Action {
        val srcBitmap = Bitmap.createBitmap(
            context.brushToolBitmaps.layerBitmap,
            dstRect.left, dstRect.top,
            dstRect.width(), dstRect.height(),
        )
        return DrawBitmapAction(
            srcBitmap,
            Rect(0, 0, srcBitmap.width, srcBitmap.height),
            dstRect,
        )
    }

}