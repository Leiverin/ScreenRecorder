package com.volio.utils

import android.graphics.Bitmap

class BrushToolBitmaps(
    val layerBitmap: Bitmap,
    val strokeBitmap: Bitmap,
    val resultBitmap: Bitmap,
) {
    companion object {
        fun createFromDrawing(drawing: Bitmap): BrushToolBitmaps {
            val layerBitmap = if (drawing.config == Bitmap.Config.ARGB_8888 && drawing.isMutable) {
                drawing
            } else {
                drawing.copy(Bitmap.Config.ARGB_8888, false)
            }
            return BrushToolBitmaps(
                layerBitmap,
                Bitmap.createBitmap(layerBitmap.width, layerBitmap.height, Bitmap.Config.ARGB_8888),
                Bitmap.createBitmap(layerBitmap.width, layerBitmap.height, Bitmap.Config.ARGB_8888),
            )
        }

    }
}