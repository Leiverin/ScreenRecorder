package com.volio.brushtool.handler

import android.graphics.Color
import com.volio.model.TouchEvent


internal class FlexibleTouchHandler(
    private val nextHandler: TouchHandler,
): TouchHandler {

    private var unhandledEvent: TouchEvent? = null
    private val firstEvent = TouchEvent()

    override fun handleFirstTouch(event: TouchEvent) {
        nextHandler.handleFirstTouch(event)
        firstEvent.set(event)
    }

    override fun handleTouch(event: TouchEvent, color: Int, size: Float) {
        if (unhandledEvent != null) {
            nextHandler.handleTouch(unhandledEvent!!, color, size)
        } else {
            unhandledEvent = TouchEvent()
        }
        unhandledEvent!!.set(event)
    }

    override fun handleLastTouch(event: TouchEvent, color: Int, size: Float) {
        if (unhandledEvent != null) {
            nextHandler.handleTouch(unhandledEvent!!, color, size)
        }
        nextHandler.handleLastTouch(event, color, size)
    }

    fun flush() {
        var color = Color.TRANSPARENT
        nextHandler.handleLastTouch(unhandledEvent ?: firstEvent, color, 0f)
    }

}

internal fun TouchHandler.asFlexibleHandler() = FlexibleTouchHandler(this)
