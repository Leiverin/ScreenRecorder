package com.volio.brushtool

import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Rect
import android.util.Log
import com.volio.brushtool.handler.CubicInterpolationTouchHandler
import com.volio.brushtool.handler.LinearInterpolationTouchHandler
import com.volio.brushtool.handler.TouchHandler
import com.volio.brushtool.renderer.StampRenderer
import com.volio.model.TouchEvent

class BrushTool internal constructor(
    private val stampRenderer: StampRenderer,
    private val resultBitmapUpdater: ResultBitmapUpdater?,
    private val step: Float
) {

    private val boundaryRect = Rect()
    val strokeBoundary = Rect()
    private var touchHandler = createTouchHandler()

    private val lastEvent = TouchEvent()

    fun startDrawing(event: TouchEvent) {
        strokeBoundary.setEmpty()
        touchHandler.handleFirstTouch(event)
        resultBitmapUpdater?.update()
        lastEvent.set(event)
    }

    fun continueDrawing(event: TouchEvent) {
        boundaryRect.setEmpty()
        val color = Color.TRANSPARENT
        touchHandler.handleTouch(event, color, 1f)
        resultBitmapUpdater?.update(boundaryRect)
        lastEvent.set(event)
    }

    fun endDrawing(event: TouchEvent) {
        val color = Color.TRANSPARENT
        touchHandler.handleLastTouch(event, color, 1f)
        resultBitmapUpdater?.update()
    }

    fun cancel() {
        val color = Color.TRANSPARENT
        touchHandler.handleLastTouch(lastEvent, color, 1f)
    }

    private fun createTouchHandler(): TouchHandler {
        /*return LinearInterpolationTouchHandler(
            step,
            createRenderingTouchHandler(),
        )*/
        return CubicInterpolationTouchHandler(
            step,
            LinearInterpolationTouchHandler(
                step,
                createRenderingTouchHandler(),
            ),
        )
    }

    private fun createRenderingTouchHandler() = object : TouchHandler {

        private val stampBoundary = Rect()

        override fun handleFirstTouch(event: TouchEvent) { }

        override fun handleTouch(event: TouchEvent, color: Int, size: Float) {
            stampRenderer.render(event, stampBoundary)
            boundaryRect.union(stampBoundary)
            strokeBoundary.union(stampBoundary)
        }

        override fun handleLastTouch(event: TouchEvent, color: Int, size: Float) {
            stampRenderer.render(event, stampBoundary)
            strokeBoundary.union(stampBoundary)
        }
    }

}