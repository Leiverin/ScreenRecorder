package com.volio.vn.boom_project.ui.media.images.image_edit.drawing.actions

import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.DrawContext


internal interface Action {

    val size get() = 0

    /**
     * Move the context from state A to B.
     */
    fun perform(context: DrawContext)

    /**
     * Should be called in state A (before calling perform(context))
     * @return an action that move the context from state B to A.
     */
    fun getOppositeAction(context: DrawContext): Action

}
