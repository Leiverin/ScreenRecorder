package com.volio.vn.boom_project.ui.media.images.image_edit.drawing.touch.handler

import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.DrawContext


internal class DrawViewEventHandlerFactory {

    fun create(drawContext: DrawContext): MotionEventHandler {
        return DrawViewEventHandler(
            TransformationEventHandler(
                drawContext.transformation,
                drawContext.rotationEnabled,
            ),
            TransformerEventHandler(
                drawContext.transformation,
                BrushToolEventHandler(drawContext),
            ),
        )
    }

}