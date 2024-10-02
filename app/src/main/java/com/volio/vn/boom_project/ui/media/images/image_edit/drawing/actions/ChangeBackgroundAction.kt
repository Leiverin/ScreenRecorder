package com.volio.vn.boom_project.ui.media.images.image_edit.drawing.actions

import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.DrawContext


internal class ChangeBackgroundAction(
    private val newColor: Int,
) : Action {

    override fun perform(context: DrawContext) {
        context.backgroundColor = newColor
    }

    override fun getOppositeAction(context: DrawContext): Action {
        return ChangeBackgroundAction(context.backgroundColor)
    }

}
