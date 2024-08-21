package com.volio.sticker

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.Rect
import android.graphics.RectF
import android.util.Log
import android.view.MotionEvent
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.volio.model.sticker.StickerData
import com.volio.sticker.CoordinatesUtils.calculateAngle
import com.volio.sticker.CoordinatesUtils.calculateScale
import com.volio.utils.MetricsUtil
import com.volio.utils.TrueTimerUtils
import com.volio.utils.extention.toBitmap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class StickerImage(
    private val context: Context,
    var isExport: Boolean,
    var data: StickerData,
    private val removeData: (StickerData) -> Unit,
    private val updateData: (StickerData) -> Unit,
    private val stateImageLoad: (Boolean) -> Unit,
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

    private var paintBitmap: Paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var bitmap: Bitmap? = null

    init {
        if (isExport) {
            loadImage()
        } else {
            CoroutineScope(Dispatchers.IO).launch {
                loadImage()
                withContext(Dispatchers.Main) {
                    updateView.invoke()
                }
            }
        }
    }

    fun getBorder() = rectBorder

    private fun loadImage() {
        runCatching {
            Glide.with(context).asBitmap().load(data.pathImage).addListener(
                object : RequestListener<Bitmap> {
                    override fun onLoadFailed(p0: GlideException?, p1: Any?, p2: Target<Bitmap>?, p3: Boolean): Boolean {
                        stateImageLoad.invoke(true)
                        return false
                    }
                    override fun onResourceReady(bitmap: Bitmap?, p1: Any?, p2: Target<Bitmap>?, dataSource: DataSource?, isFromMemoryCache: Boolean): Boolean {
                        this@StickerImage.bitmap = bitmap
                        bitmap?.let {
                            rectScr.set(0, 0, it.width, it.height)
                        }
                        if (dataSource == DataSource.REMOTE){
                            stateImageLoad.invoke(true)
                        }
                        return false
                    }
                }
            ).submit().get()
        }
    }

    fun updateData(sticker: StickerData, isUpdateView: Boolean = true) {
        data.setData(sticker)
        if (isUpdateView) {
            updateView.invoke()
        }
    }

    fun setViewSize(width: Float, height: Float) {
        viewWidth = width
        viewHeight = height
    }

    fun draw(canvas: Canvas) {
        bitmap?.let {
            updateRect()
            canvas.save()
            canvas.rotate(data.rotate, data.getCenterX(viewWidth), data.getCenterY(viewHeight))
            canvas.drawBitmap(it, rectScr, rectDst, paintBitmap)
            canvas.restore()
        }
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
                data.timeUpdate = TrueTimerUtils.currentTimeMillis()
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
        if (checkTouchSticker(x, y)) {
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

//        if (checkScaleRotate(x, y)) {
//            scaleDown = data.scalePercentWidth
//            lastDegrees = calculateAngle(
//                data.getCenterX(viewWidth),
//                data.getCenterY(viewHeight),
//                x,
//                y
//            )
//            typeTouch = TypeTouch.SCALE_ROTATE
//        }
        if (checkRemove(x, y)) {
            typeTouch = TypeTouch.REMOVE
        }

    }


    private fun touchMove(x: Float, y: Float) {
        matrix.setRotate(data.rotate, data.getCenterX(viewWidth), data.getCenterY(viewHeight))
        matrix.invert(matrixInvert)
        when (typeTouch) {
            TypeTouch.MOVE -> {
                moveSticker(x, y)
                updateView()
            }

            TypeTouch.ROTATE -> {
                rotateSticker(x, y)
                updateView()
            }

            TypeTouch.SCALE -> {
                scaleSticker(x, y)
                updateView()
            }

            TypeTouch.SCALE_ROTATE -> {
                scaleSticker(x, y)
                rotateSticker(x, y)
                updateView()
            }

            else -> {}
        }
    }

    private fun scaleSticker(x: Float, y: Float) {
        data.scalePercentWidth = scaleDown * calculateScale(
            data.getCenterX(viewWidth), data.getCenterY(viewHeight), pointDown.x, pointDown.y, x, y
        )
        if (data.scalePercentWidth < 0.1) data.scalePercentWidth = 0.1f

    }

    private fun rotateSticker(x: Float, y: Float) {
        val deg = calculateAngle(data.getCenterX(viewWidth), data.getCenterY(viewHeight), x, y)
        data.rotate += lastDegrees - deg
        lastDegrees = deg
    }

    private fun moveSticker(x: Float, y: Float) {
        Log.d("TAGGGGG", "moveSticker: $x + $y")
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

    fun checkTouchSticker(x: Float, y: Float): Boolean {
        val value = floatArrayOf(x, y).mapPointInvert()
        return rectDst.contains(value[0], value[1])
    }


}