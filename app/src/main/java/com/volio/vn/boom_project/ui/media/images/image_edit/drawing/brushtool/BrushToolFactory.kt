package com.volio.vn.boom_project.ui.media.images.image_edit.drawing.brushtool

import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.brushtool.model.BrushConfig
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.brushtool.renderer.StampRendererFactory

class BrushToolFactory(
    private val brushToolBitmaps: BrushToolBitmaps,
) {

    private var stampRendererFactory = StampRendererFactory(brushToolBitmaps.strokeBitmap)

    fun create(brushColor: Int, brushConfig: BrushConfig): BrushTool {
        return BrushTool(
            stampRendererFactory.create(brushColor, brushConfig),
            ResultBitmapUpdater(
                brushToolBitmaps,
                brushConfig,
            ),
            brushConfig.step,
        )
    }

}