package com.volio.utils

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import com.volio.model.text.TextData


class DrawView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var onChangeText:(TextData)->Unit = {}

    var onStateImage: (Boolean) -> Unit = {}

    val drawUtils = DrawUtils(context, stateImageLoad = {
        onStateImage.invoke(it)
    }, updateText = { textData ->
        onChangeText(textData)
    }) {
        postInvalidate()
    }
    var isShowLockScreen: Boolean = true
    init {
        setLayerType(LAYER_TYPE_HARDWARE, null)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        drawUtils.setViewSize(w, h)
    }

    override fun dispatchTouchEvent(event: MotionEvent?): Boolean {
        if (event?.action == MotionEvent.ACTION_DOWN && isShowLockScreen) {
            if (event.x >= 0.96f * width || event.x < 0.04 * width || event.y > 0.98 * height || event.y < 0.02f) {
                return false
            }
        }
        return super.dispatchTouchEvent(event)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        drawUtils.onSizeChanged(width, height, width, height)
    }

    override fun onDraw(canvas: Canvas?) {
        if (canvas != null) {
            drawUtils.draw(canvas)
        }
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (event != null) {
            drawUtils.touch(event)
        }
        return true
    }

}