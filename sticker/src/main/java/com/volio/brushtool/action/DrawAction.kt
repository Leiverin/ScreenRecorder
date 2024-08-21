package com.volio.brushtool.action

import com.volio.utils.DrawContext

internal interface DrawAction {

    val size get() = 0

    fun perform(context: DrawContext)

    fun getOppositeAction(context: DrawContext): DrawAction

}
