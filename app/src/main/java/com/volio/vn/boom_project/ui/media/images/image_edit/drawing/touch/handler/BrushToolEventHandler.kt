package com.volio.vn.boom_project.ui.media.images.image_edit.drawing.touch.handler

import android.graphics.Canvas
import android.graphics.Rect
import android.view.MotionEvent
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.DrawContext
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.actions.DrawBitmapAction
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.brushtool.BrushToolFactory
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.brushtool.model.TouchEvent
import kotlin.math.max
import kotlin.math.min

internal class BrushToolEventHandler(
    private val drawContext: DrawContext,
) : MotionEventHandler {

    private val brushTool = BrushToolFactory(drawContext.brushToolBitmaps)
        .create(drawContext.brushColor, drawContext.brushConfig)
    private val touchEvent = TouchEvent()
    private var pointerId = 0
    private var ignoreEvents = false
    private var firstEventTime = 0L

    override fun handleFirstTouch(event: MotionEvent) {
        firstEventTime = System.currentTimeMillis()
        if (event.pointerCount > 1) {
            ignoreEvents = true
            return
        }
        val pointerIdx = 0
        pointerId = event.getPointerId(pointerIdx)

        touchEvent.set(event, pointerIdx)
        startDrawing(touchEvent)
    }

    override fun handleTouch(event: MotionEvent) {
        if (ignoreEvents) {
            return
        }
        val pointerIdx = event.findPointerIndex(pointerId)
        touchEvent.set(event, pointerIdx)
        if (event.actionMasked == MotionEvent.ACTION_POINTER_DOWN) {
            ignoreEvents = true
            cancelDrawing()
        } else {
            brushTool.continueDrawing(touchEvent)
        }
    }

    override fun handleLastTouch(event: MotionEvent) {
        if (ignoreEvents) {
            return
        }
        val pointerIdx = event.findPointerIndex(pointerId)
        touchEvent.set(event, pointerIdx)
        endDrawing(touchEvent)
    }

    override fun cancel() {
        if (!ignoreEvents) {
            cancelDrawing()
        }
    }

    private fun startDrawing(event: TouchEvent) {
        drawContext.brushToolStatus.active = true
        drawContext.brushToolBitmaps.resultBitmap.eraseColor(0)
        drawContext.brushToolBitmaps.strokeBitmap.eraseColor(0)
        if (drawContext.brushConfig.isEraser) {
            Canvas(drawContext.brushToolBitmaps.strokeBitmap)
                .drawBitmap(
                    drawContext.brushToolBitmaps.layerBitmap,
                    0f, 0f, null,
                )
        }
        brushTool.startDrawing(event)
    }

    private fun endDrawing(event: TouchEvent) {
        brushTool.endDrawing(event)
        drawContext.brushToolStatus.active = false
        updateRasmState()
    }

    private fun cancelDrawing() {
        brushTool.cancel()
        drawContext.brushToolStatus.active = false
        if (System.currentTimeMillis() - firstEventTime > 500) {
            updateRasmState()
        }
    }

    private fun updateRasmState() {
        val strokeBoundary = Rect(brushTool.strokeBoundary)
        val resultBitmap = drawContext.brushToolBitmaps.resultBitmap
        strokeBoundary.left = max(strokeBoundary.left, 0)
        strokeBoundary.top = max(strokeBoundary.top, 0)
        strokeBoundary.right = min(strokeBoundary.right, resultBitmap.width)
        strokeBoundary.bottom = min(strokeBoundary.bottom, resultBitmap.height)
        if (strokeBoundary.width() > 0 && strokeBoundary.height() > 0) {
            drawContext.state.update(
                DrawBitmapAction(
                    resultBitmap,
                    strokeBoundary,
                    strokeBoundary,
                ),
            )
        }
    }

}

private fun TouchEvent.set(event: MotionEvent, pointerIdx: Int) {
    x = event.getX(pointerIdx)
    y = event.getY(pointerIdx)
}
