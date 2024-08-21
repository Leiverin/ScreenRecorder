package com.volio.brushtool.handler

import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.view.MotionEvent
import com.volio.brushtool.BrushToolFactory
import com.volio.model.TouchEvent
import com.volio.utils.DrawContext
import kotlin.math.max
import kotlin.math.min

internal class BrushToolEventHandler(
    private val drawContext: DrawContext,
): MotionEventHandler {

    private val brushTool = drawContext.brushToolBitmaps?.let {
        BrushToolFactory(it)
        .create(drawContext.brushColor)
    }

    private val touchEvent = TouchEvent()
    private var pointerId = 0
    private var ignoreEvents = false
    private var firstEventTime = 0L

    override fun handlerFirstTouch(x: Float, y: Float) {
        drawContext.brushToolStatus.active = true
        firstEventTime = System.currentTimeMillis()
        touchEvent.set(x, y)
        startDrawing(touchEvent)
    }

    override fun handleTouch(x: Float, y: Float) {
        touchEvent.set(x, y)
        brushTool?.continueDrawing(touchEvent)
    }

    override fun handleLastTouch(x: Float, y: Float) {
        touchEvent.set(x, y)
        endDrawing(touchEvent)
    }

    private fun startDrawing(event: TouchEvent) {
//        drawContext.brushToolStatus.active = true
        drawContext.brushToolBitmaps?.resultBitmap?.eraseColor(0)
        drawContext.brushToolBitmaps?.strokeBitmap?.eraseColor(0)
        brushTool?.startDrawing(event)
    }

    private fun endDrawing(event: TouchEvent) {
        brushTool?.endDrawing(event)
        drawContext.brushToolStatus.active = false
//        updateDrawState()
    }

    private fun cancelDrawing() {
        brushTool?.cancel()
        drawContext.brushToolStatus.active = false
        if (System.currentTimeMillis() - firstEventTime > 500) {
//            updateDrawState()
        }
    }

    private var SRC_PAINT = Paint().apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC)
    }

    fun updateDrawState() {
//        val strokeBoundary = Rect(brushTool?.strokeBoundary)
//        val resultBitmap = drawContext.brushToolBitmaps?.resultBitmap
//        strokeBoundary.left = max(strokeBoundary.left, 0)
//        strokeBoundary.top = max(strokeBoundary.top, 0)
//        strokeBoundary.right = min(strokeBoundary.right, resultBitmap.width)
//        strokeBoundary.bottom = min(strokeBoundary.bottom, resultBitmap.height)
//        if (strokeBoundary.width() > 0 && strokeBoundary.height() > 0) {
//            val canvas = Canvas(drawContext.brushToolBitmaps.layerBitmap)
//            canvas.drawBitmap(
//                resultBitmap,
//                strokeBoundary,
//                strokeBoundary,
//                SRC_PAINT
//            )
//        }
    }
}

private fun TouchEvent.set(event: MotionEvent, pointerIdx: Int) {
    x = event.getX(pointerIdx)
    y = event.getY(pointerIdx)
}

private fun TouchEvent.set(x: Float, y: Float) {
    this.x = x
    this.y = y
}
