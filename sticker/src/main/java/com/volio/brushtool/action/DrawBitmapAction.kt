package com.volio.brushtool.action

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import com.volio.utils.DrawContext

private var SRC_PAINT = Paint().apply {
    xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC)
}

internal class DrawBitmapAction(
    private val srcBitmap: Bitmap,
    private val srcRect: Rect,
    private val dstRect: Rect,
): DrawAction {

    override val size: Int
        get() = srcBitmap.byteCount

    override fun perform(context: DrawContext) {
        context.brushToolBitmaps?.let {
            Canvas(it.layerBitmap)
                .drawBitmap(srcBitmap, srcRect, dstRect, SRC_PAINT)
        }
    }

    override fun getOppositeAction(context: DrawContext): DrawAction {
        val srcBitmap = Bitmap.createBitmap(
            context.brushToolBitmaps?.layerBitmap!!,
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