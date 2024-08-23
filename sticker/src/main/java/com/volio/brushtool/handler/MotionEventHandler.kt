package com.volio.brushtool.handler

import android.view.MotionEvent

interface MotionEventHandler {

    fun handlerFirstTouch(x: Float, y: Float)

    fun handleTouch(x: Float, y: Float)

    fun handleLastTouch(x: Float, y: Float)

}