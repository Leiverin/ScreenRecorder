package com.volio.text

import android.content.Context
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Log
import android.view.MotionEvent
import androidx.core.graphics.toRect
import com.volio.model.text.TextData
import com.volio.sticker.CoordinatesUtils
import com.volio.sticker.TypeTouch
import com.volio.sticker.checkTouchPoint
import com.volio.sticker.leftBottom
import com.volio.sticker.leftTop
import com.volio.sticker.rightBottom
import com.volio.sticker.rightTop
import com.volio.sticker.x
import com.volio.sticker.y
import com.volio.utils.MetricsUtil
import com.volio.utils.TrueTimerUtils
import kotlin.math.log
import kotlin.math.min

class TextStyleDrawing(
    private val context: Context,
    val textData: TextData,
    private val removeData: (TextData) -> Unit,
    private val updateData: (TextData) -> Unit,
    private val updateEditText:(TextData)->Unit,
    private val updateView:()->Unit,
) {
    private var rectBorder: RectF = RectF()
    private var rectDst: RectF = RectF()
    private var padding: Float = MetricsUtil.convertDpToPixel(4f, context)

    private var pointDown = PointF()
    private var pointTextPos = PointF()

    private var typeTouch = TypeTouch.NONE

    private var viewWidth = 0f
    private var viewHeight = 0f

    private var widthText = 0f
    private var heightText = 0f

    private val matrix = Matrix()
    private var matrixInvert: Matrix = Matrix()

    private val paintText = TextPaint()
    private val paintRect = Paint()

    private var lastDegrees: Float = 0f
    private var scaleDown: Float = 1f
    private var staticLayout: StaticLayout? = null

    init {
        setUpTextPaint()
        widthText = paintText.measureText(textData.text)
        paintText.getTextBounds(textData.text, 0, textData.text.length, rectBorder.toRect())
        heightText = rectBorder.height()
    }

    private fun setUpTextPaint() {
        paintText.apply {
            this.color = textData.color
            this.flags = Paint.ANTI_ALIAS_FLAG
            this.textSize = textData.textSize
            this.setTypeface(Typeface.createFromAsset(context.assets, textData.font))
        }
        paintRect.apply {
            this.color = textData.backgroundColor
            this.flags = Paint.ANTI_ALIAS_FLAG
            this.style = Paint.Style.FILL
        }
    }

    fun setMatrix(canvas: Canvas){
        canvas.rotate(textData.rotate, textData.getPositionX(viewWidth), textData.getPositionY(viewHeight))
    }

    fun setViewSize(mWidth: Float, height: Float){
        this.viewWidth = mWidth
        this.viewHeight = height

        val width = min(widthText, (viewWidth * 0.8).toFloat()).toInt()
        staticLayout = StaticLayout.Builder
            .obtain(textData.text, 0, textData.text.length, paintText, (width + padding).toInt())
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .build()
        widthText = width + padding
        textData.scalePercentWidth = widthText / viewWidth
        heightText = staticLayout?.height?.toFloat() ?: heightText
    }

    fun touch(x: Float, y: Float, action: Int, eventTime: Long): Boolean{
        when(action){
            MotionEvent.ACTION_DOWN -> {
                actionDown(x, y)
            }
            MotionEvent.ACTION_MOVE -> {
                actionMove(x, y)
            }
            MotionEvent.ACTION_UP -> {
                val lastType = typeTouch
                textData.timeUpdated = TrueTimerUtils.currentTimeMillis()
                if (eventTime < 150 && typeTouch == TypeTouch.REMOVE) {
                    removeData.invoke(textData)
                }
                typeTouch = TypeTouch.NONE
                if (lastType != TypeTouch.NONE) {
                    updateData.invoke(textData)
                }
                return lastType != TypeTouch.NONE
            }
        }
        return typeTouch != TypeTouch.NONE
    }

    fun draw(canvas: Canvas){
        canvas.save()
        canvas.rotate(textData.rotate, textData.getPositionX(viewWidth), textData.getPositionY(viewHeight))
        setRect()
        canvas.drawRect(rectBorder, paintRect)
        canvas.translate(rectBorder.left, rectBorder.top)
        staticLayout?.draw(canvas)
        canvas.restore()
    }

    fun draw2(canvas: Canvas){
//        canvas.drawText(textData.text,
//            rectBorder.left.toFloat() + (rectBorder.right - rectBorder.left).toFloat() / 2 - widthText / 2,
//            rectBorder.bottom.toFloat() - (rectBorder.bottom - rectBorder.top).toFloat() / 2 + heightText / 2,
//            paintText
//        )
    }

    private fun setRect(){
        val width = textData.scalePercentWidth * viewWidth
        staticLayout = StaticLayout.Builder
            .obtain(textData.text, 0, textData.text.length, paintText, width.toInt())
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .build()
        val height = (staticLayout?.height ?: heightText).toFloat()
        rectBorder.set(
            textData.getPositionX(viewWidth) - padding - width / 2,
            textData.getPositionY(viewHeight) - padding - height / 2,
            textData.getPositionX(viewWidth) + padding + width / 2,
            textData.getPositionY(viewHeight) + padding + height / 2
        )
        rectDst.set(
            textData.getPositionX(viewWidth) - width / 2,
            textData.getPositionY(viewHeight) - height / 2,
            textData.getPositionX(viewWidth) + width / 2,
            textData.getPositionY(viewHeight) + height / 2
        )
    }

    fun getRectBorder() = rectBorder

    private fun actionMove(x: Float, y: Float) {
        matrix.setRotate(textData.rotate, textData.getPositionX(viewWidth), textData.getPositionY(viewHeight))
        matrix.invert(matrixInvert)
        when(typeTouch){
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
            TypeTouch.NONE -> {}
            TypeTouch.REMOVE -> {}
            TypeTouch.EDIT -> {
            }
        }
    }

    private fun scaleText(x: Float, y: Float) {
        textData.scalePercentWidth = scaleDown * CoordinatesUtils.calculateScale(
            textData.getPositionX(viewWidth), textData.getPositionY(viewHeight), pointDown.x, pointDown.y, x, y
        )
        paintText.textSize = textData.textSize + textData.scalePercentWidth * textData.textSize
        if (textData.scalePercentWidth < 0.1) textData.scalePercentWidth = 0.1f
    }

    private fun rotateText(x: Float, y: Float) {
        val deg = CoordinatesUtils.calculateAngle(textData.getPositionX(viewWidth), textData.getPositionY(viewHeight), x, y)
        textData.rotate += lastDegrees - deg
        lastDegrees = deg
    }

    private fun moveText(x: Float, y: Float) {
        textData.setPositionX(pointTextPos.x + (x - pointDown.x), viewWidth)
            textData.setPositionY(pointTextPos.y + (y - pointDown.y), viewHeight)
    }

    private fun actionDown(x: Float, y: Float) {
        setRect()
        pointDown.set(x, y)
        if (checkTouchText(x, y)){
            pointTextPos.set(textData.getPositionX(viewWidth), textData.getPositionY(viewHeight))
            typeTouch = TypeTouch.MOVE
        }
        if (checkTouchRotate(x, y)){
            lastDegrees = CoordinatesUtils.calculateAngle(textData.getPositionX(viewWidth), textData.getPositionY(viewHeight), x, y)
            typeTouch = TypeTouch.ROTATE
        }
        if (checkTouchScale(x, y)) {
            scaleDown = textData.scalePercentWidth
            typeTouch = TypeTouch.SCALE
        }
        if (checkTouchRemove(x, y)) {
            typeTouch = TypeTouch.REMOVE
        }
        if (checkTouchEdit(x, y)){
            updateEditText(textData)
        }
    }

    private fun setPainUpdate(){
        paintText.apply {
            this.color = textData.color
            this.flags = Paint.ANTI_ALIAS_FLAG
            this.setTypeface(Typeface.createFromAsset(context.assets, textData.font))
        }
        paintRect.apply {
            this.color = textData.backgroundColor
            this.flags = Paint.ANTI_ALIAS_FLAG
            this.style = Paint.Style.FILL
        }
    }

    fun updateData(textData: TextData, isUpdateView: Boolean = true) {
        this.textData.setData(textData)
        setPainUpdate()
        if (isUpdateView) {
            updateView.invoke()
        }
    }

    fun checkTouchText(x: Float, y: Float): Boolean{
        val posTouch = floatArrayOf(x, y).mapPointInvert()
        return rectDst.contains(posTouch[0], posTouch[1])
    }

    private fun checkTouchRemove(x: Float, y: Float): Boolean{
        return rectBorder.leftTop.mapPoint().checkTouchPoint(x, y, 50f)
    }
    private fun checkTouchEdit(x: Float, y: Float): Boolean{
        return rectBorder.leftBottom.mapPoint().checkTouchPoint(x, y, 50f)
    }

    private fun checkTouchScale(x: Float, y: Float): Boolean{
        return rectBorder.rightBottom.mapPoint().checkTouchPoint(x, y, 50f)
    }

    private fun checkTouchRotate(x: Float, y: Float): Boolean{
        return rectBorder.rightTop.mapPoint().checkTouchPoint(x, y, 50f)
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
}