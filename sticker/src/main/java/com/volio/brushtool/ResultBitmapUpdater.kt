package com.volio.brushtool

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.util.Log
import com.volio.utils.BrushToolBitmaps
import kotlin.math.roundToInt

private var SRC_PAINT = Paint().apply {
    xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC)
}

internal class ResultBitmapUpdater(
    brushToolBitmaps: BrushToolBitmaps,
//    private val brushConfig: BrushConfig,
) {

    private val layerBitmap = brushToolBitmaps.layerBitmap
    private val strokeBitmap = brushToolBitmaps.strokeBitmap
    private val resultCanvas = Canvas(brushToolBitmaps.resultBitmap)
    private val strokePaint = createStrokePaint()

    fun update() = update(Rect(0, 0, resultCanvas.width, resultCanvas.height))

    fun update(rect: Rect) {
//        if (brushConfig.isEraser) {
//            resultCanvas.drawBitmap(strokeBitmap, rect, rect, SRC_PAINT)
//        } else {
//            resultCanvas.setMatrix(matrix)
            resultCanvas.drawBitmap(layerBitmap, rect, rect, SRC_PAINT)
            resultCanvas.drawBitmap(strokeBitmap, rect, rect, strokePaint)
//        }
    }

    private fun createStrokePaint(): Paint {
        return Paint().apply {
                alpha = (0.8f * 255).roundToInt()
            }
    }

}