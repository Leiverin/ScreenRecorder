package com.volio.brushtool.handler

import android.view.MotionEvent
import com.volio.utils.DrawContext

class DrawViewEventHandler(
    private val nextHandler: MotionEventHandler,
): MotionEventHandler {

    override fun handlerFirstTouch(x: Float, y: Float) {
        nextHandler.handlerFirstTouch(x, y)
    }

    override fun handleTouch(x: Float, y: Float) {
        nextHandler.handleTouch(x, y)
    }

    override fun handleLastTouch(x: Float, y: Float) {
        nextHandler.handleLastTouch(x, y)
    }

}