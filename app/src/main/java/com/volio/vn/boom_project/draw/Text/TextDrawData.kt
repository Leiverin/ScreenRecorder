package com.volio.vn.boom_project.draw.Text

import android.content.Context
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.PointF
import android.graphics.Rect
import android.graphics.RectF
import android.view.MotionEvent
import com.volio.vn.boom_project.draw.Text.CoordinatesUtils.calculateAngle
import com.volio.vn.boom_project.draw.Text.CoordinatesUtils.calculateScale
import com.volio.vn.boom_project.draw.model.text.TextData
import com.volio.vn.boom_project.draw.utils.MetricsUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TextDrawData(
    private val context: Context,
    var isExport: Boolean,
    var data: TextData,
    private val removeData: (TextData) -> Unit,
    private val updateData: (TextData) -> Unit,
    private val updateView: () -> Unit
) {

    private var rectScr: Rect = Rect()
    private var rectDst: RectF = RectF()
    private var rectBorder: RectF = RectF()


    private var padding: Float = MetricsUtil.convertDpToPixel(4f, context)


    private var pointDown: PointF = PointF()
    private var centerDown: PointF = PointF()
    private var scaleDown: Float = 1f

    private var lastDegrees: Float = 0f


    private var viewWidth: Float = 0f
    private var viewHeight: Float = 0f

    private var typeTouch: TypeTouch = TypeTouch.NONE

    private var matrix: Matrix = Matrix()
    private var matrixInvert: Matrix = Matrix()


    init {
        if (isExport) {
//            loadImage()
        } else {
            CoroutineScope(Dispatchers.IO).launch {
//                loadImage()
                withContext(Dispatchers.Main) {
                    updateView.invoke()
                }
            }
        }
    }

    fun getBorder() = rectBorder

    fun updateData(textData: TextData, isUpdateView: Boolean = true) {
        data.setData(textData)
        if (isUpdateView) {
            updateView.invoke()
        }
    }

    fun setViewSize(width: Float, height: Float) {
        viewWidth = width
        viewHeight = height
    }


    fun draw(canvas: Canvas) {
//        bitmap?.let {
//            updateRect()
//            canvas.save()
//            canvas.rotate(data.rotate, data.getCenterX(viewWidth), data.getCenterY(viewHeight))
//
//            canvas.drawBitmap(it, rectScr, rectDst, paintBitmap)
//            canvas.restore()
//        }

    }

    fun setMatrix(canvas: Canvas) {
        canvas.rotate(data.rotate, data.getCenterX(viewWidth), data.getCenterY(viewHeight))

    }

    private fun updateRect() {
        val width = data.scalePercentWidth * viewWidth
        var height = 0f
        if (rectScr.width() > 0 && rectScr.height() > 0) {
            height = width * rectScr.height() / rectScr.width()
        }
        rectDst.set(
            data.getCenterX(viewWidth) - width / 2f,
            data.getCenterY(viewHeight) - height / 2f,
            data.getCenterX(viewWidth) + width / 2f,
            data.getCenterY(viewHeight) + height / 2f
        )
        rectBorder.set(
            data.getCenterX(viewWidth) - width / 2f - padding,
            data.getCenterY(viewHeight) - height / 2f - padding,
            data.getCenterX(viewWidth) + width / 2f + padding,
            data.getCenterY(viewHeight) + height / 2f + padding
        )
    }

    fun touch(x: Float, y: Float, action: Int, eventTime: Long): Boolean {
        when (action) {
            MotionEvent.ACTION_DOWN -> {
                touchDown(x, y)
            }

            MotionEvent.ACTION_MOVE -> {
                touchMove(x, y)
            }

            MotionEvent.ACTION_UP -> {
                val lastType = typeTouch
                data.timeUpdate = System.currentTimeMillis()
                if (eventTime < 150 && typeTouch == TypeTouch.REMOVE) {
                    removeData.invoke(data)
                }
                typeTouch = TypeTouch.NONE
                if (lastType != TypeTouch.NONE) {
                    updateData.invoke(data)
                }
                return lastType != TypeTouch.NONE

            }
        }
        return typeTouch != TypeTouch.NONE
    }

    private fun touchDown(x: Float, y: Float) {
        updateRect()
        pointDown.set(x, y)
        if (checkTouchText(x, y)) {
            centerDown.set(data.getCenterX(viewWidth), data.getCenterY(viewHeight))
            typeTouch = TypeTouch.MOVE
        }
        if (checkRotate(x, y)) {
            lastDegrees = calculateAngle(
                data.getCenterX(viewWidth),
                data.getCenterY(viewHeight),
                x,
                y
            )
            typeTouch = TypeTouch.ROTATE
        }

        if (checkScale(x, y)) {
            scaleDown = data.scalePercentWidth
            typeTouch = TypeTouch.SCALE
        }

        if (checkRemove(x, y)) {
            typeTouch = TypeTouch.REMOVE
        }
    }

    private fun touchMove(x: Float, y: Float) {
        matrix.setRotate(data.rotate, data.getCenterX(viewWidth), data.getCenterY(viewHeight))
        matrix.invert(matrixInvert)
        when (typeTouch) {
            TypeTouch.MOVE -> {
                moveText(x, y)
                updateView()
            }

            TypeTouch.ROTATE -> {
                rotateText(x, y)
                updateView()
            }

            TypeTouch.SCALE -> {
                scaleText(x, y)
                updateView()
            }

            TypeTouch.SCALE_ROTATE -> {
                scaleText(x, y)
                rotateText(x, y)
                updateView()
            }

            else -> {}
        }
    }

    private fun scaleText(x: Float, y: Float) {
        data.scalePercentWidth = scaleDown * calculateScale(
            data.getCenterX(viewWidth), data.getCenterY(viewHeight), pointDown.x, pointDown.y, x, y
        )
        if (data.scalePercentWidth < 0.1) data.scalePercentWidth = 0.1f

    }

    private fun rotateText(x: Float, y: Float) {
        val deg = calculateAngle(data.getCenterX(viewWidth), data.getCenterY(viewHeight), x, y)
        data.rotate += lastDegrees - deg
        lastDegrees = deg
    }


    private fun moveText(x: Float, y: Float) {
        data.setCenterX(centerDown.x + (x - pointDown.x), viewWidth)
        data.setCenterY(centerDown.y + (y - pointDown.y), viewHeight)
    }

    private fun FloatArray.mapPointInvert(): FloatArray {
        val value: FloatArray = floatArrayOf(x, y)
        matrixInvert.mapPoints(value)
        return value
    }

    private fun FloatArray.mapPoint(): FloatArray {
        val value: FloatArray = floatArrayOf(x, y)
        matrix.mapPoints(value)
        return value
    }

    private fun checkRotate(x: Float, y: Float): Boolean {
        return rectBorder.rightTop.mapPoint().checkTouchPoint(x, y, 50f)
    }

    private fun checkScale(x: Float, y: Float): Boolean {
        return rectBorder.rightBottom.mapPoint().checkTouchPoint(x, y, 50f)
    }

    private fun checkScaleRotate(x: Float, y: Float): Boolean {
        return rectBorder.leftBottom.mapPoint().checkTouchPoint(x, y, 50f)
    }

    private fun checkRemove(x: Float, y: Float): Boolean {
        return rectBorder.leftTop.mapPoint().checkTouchPoint(x, y, 50f)
    }

    fun checkTouchText(x: Float, y: Float): Boolean {
        val value = floatArrayOf(x, y).mapPointInvert()
        return rectDst.contains(value[0], value[1])
    }


}