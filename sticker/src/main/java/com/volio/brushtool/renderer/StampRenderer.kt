package com.volio.brushtool.renderer

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.util.Log
import com.volio.model.TouchEvent
import kotlin.math.ceil

internal abstract class StampRenderer(
    destinationBitmap: Bitmap,
    private val rotation: Int,
    private val rotationRandomness: Float,
) {

    abstract val stampWidth: Int
    abstract val stampHeight: Int

    private val canvas = Canvas(destinationBitmap)
    private val boundaryRectF = RectF()
    private var mMatrix = Matrix()

    fun render(event: TouchEvent, outRenderingBoundary: Rect?) {
        mMatrix.reset()
        mMatrix.setTranslate(event.x, event.y)
        mMatrix.preRotate(rotation + rotationRandomness * (randomFloat() * 360 - 180))
        mMatrix.preTranslate(-stampWidth / 2f, -stampHeight / 2f)

        canvas.setMatrix(mMatrix)
        drawStamp(canvas)

        if (outRenderingBoundary != null) {
            boundaryRectF.set(0f, 0f, stampWidth.toFloat(), stampHeight.toFloat())
            mMatrix.mapRect(boundaryRectF)
            outRenderingBoundary.set(boundaryRectF)
        }
    }

    abstract fun drawStamp(canvas: Canvas)

}

private fun randomFloat() = Math.random().toFloat()

fun Rect.set(rectF: RectF) = set(
    rectF.left.toInt(),
    rectF.top.toInt(),
    ceil(rectF.right).toInt(),
    ceil(rectF.bottom).toInt(),
)
