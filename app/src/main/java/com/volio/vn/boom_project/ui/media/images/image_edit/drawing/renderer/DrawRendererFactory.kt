package com.volio.vn.boom_project.ui.media.images.image_edit.drawing.renderer

import android.graphics.Rect
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.DrawContext

internal class DrawRendererFactory {

    fun createOnscreenRenderer(drawContext: DrawContext): Renderer? {
        if (!drawContext.hasRasm) {
            return null
        }
        return if (drawContext.brushToolStatus.active) {
            createBrushToolResultRenderer(drawContext)
        } else {
            createLayerRenderer(drawContext)
        }
    }

    fun createOffscreenRenderer(drawContext: DrawContext): Renderer {
        return ListRenderer(
            RectRenderer(
                Rect(0, 0, drawContext.rasmWidth, drawContext.rasmHeight),
                drawContext.backgroundColor,
            ),
            BitmapRenderer(
                drawContext.brushToolBitmaps.layerBitmap,
            ),
        )
    }

    private fun createBrushToolResultRenderer(drawContext: DrawContext): Renderer {
        return TransformedRenderer(
            drawContext.transformation,
            ListRenderer(
                RectRenderer(
                    Rect(0, 0, drawContext.rasmWidth, drawContext.rasmHeight),
                    drawContext.backgroundColor,
                ),
                BitmapRenderer(
                    drawContext.brushToolBitmaps.resultBitmap,
                ),
            ),
        )
    }

    private fun createLayerRenderer(drawContext: DrawContext): Renderer {
        return TransformedRenderer(
            drawContext.transformation,
            ListRenderer(
                RectRenderer(
                    Rect(0, 0, drawContext.rasmWidth, drawContext.rasmHeight),
                    drawContext.backgroundColor,
                ),
                BitmapRenderer(
                    drawContext.brushToolBitmaps.layerBitmap,
                ),
            ),
        )
    }

}
