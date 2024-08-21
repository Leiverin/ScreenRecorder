package com.volio.brushtool.handler

import android.graphics.Color
import com.volio.model.TouchEvent


internal interface TouchHandler {

    fun handleFirstTouch(event: TouchEvent)

    fun handleTouch(event: TouchEvent, color: Int, size: Float)

    fun handleLastTouch(event: TouchEvent, color: Int, size: Float)

}