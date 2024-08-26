package com.volio.brushtool.renderer

import android.graphics.Rect
import com.volio.utils.DrawContext

internal class DrawViewRendererFactory {

    fun createOnscreenRenderer(drawContext: DrawContext): Renderer? {
        if (!drawContext.hasDraw) {
            return null
        }
        return if (drawContext.brushToolStatus.active){
            createBrushToolResultRenderer(drawContext)
        } else {
            createLayerRenderer(drawContext)
        }
    }

    private fun createBrushToolResultRenderer(drawContext: DrawContext): Renderer {
        return TransformedRenderer(
            drawContext.transformation,
            ListRenderer(
                BitmapRenderer(
                    drawContext.brushToolBitmaps?.resultBitmap,
                ),
            ),
        )
    }

    private fun createLayerRenderer(drawContext: DrawContext): Renderer {
        return TransformedRenderer(
            drawContext.transformation,
            ListRenderer(
                BitmapRenderer(
                    drawContext.brushToolBitmaps?.layerBitmap,
                ),
            ),
        )
    }

}