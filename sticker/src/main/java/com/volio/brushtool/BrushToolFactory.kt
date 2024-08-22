package com.volio.brushtool

import android.graphics.Matrix
import com.volio.brushtool.renderer.StampRendererFactory
import com.volio.utils.BrushToolBitmaps
import kotlin.math.max
import kotlin.math.round
import kotlin.math.roundToInt

class BrushToolFactory(
    private val brushToolBitmaps: BrushToolBitmaps,
) {

    private val stampRendererFactory = StampRendererFactory(brushToolBitmaps.strokeBitmap)

    fun create(brushColor: Int):  BrushTool {
        val sizeInPixels = lerp(1, 80, 0.1f)
        return BrushTool(
            stampRendererFactory.create(brushColor),
            ResultBitmapUpdater(
                brushToolBitmaps
            ),
            max(round(sizeInPixels * 0f), 1f),
        )
    }

    private fun lerp(a: Int, b: Int, t: Float) = (a + t * (b - a)).roundToInt()
}