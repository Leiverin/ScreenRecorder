package com.volio.vn.boom_project.ui.media.images.image_edit.drawing.actions

import android.graphics.Bitmap
import android.graphics.Rect
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.DrawContext

internal class ClearAction : Action {

    override fun perform(context: DrawContext) {
        context.brushToolBitmaps.layerBitmap.eraseColor(0)
    }

    override fun getOppositeAction(context: DrawContext): Action {
        val drawingCopy = context.brushToolBitmaps.layerBitmap.copy(Bitmap.Config.ARGB_8888, false)
        val rect = Rect(0, 0, drawingCopy.width, drawingCopy.height)
        return DrawBitmapAction(drawingCopy, rect, rect)
    }

}