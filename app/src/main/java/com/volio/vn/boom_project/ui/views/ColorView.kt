package com.volio.vn.boom_project.ui.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.volio.vn.boom_project.R
import kotlin.math.min

class ColorView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var isSelectColor: Boolean = false
    private val paintColor = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintColorSecond = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D1D1D1")
    }
    private var mColor = Color.BLACK
    private val paintSelect = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
    }

    fun setColor(color: Int) {
        paintColor.color = color
        mColor = color
        postInvalidate()
    }

    fun getColor() = mColor

    fun setSelect(isSelect: Boolean) {
        isSelectColor = isSelect
        postInvalidate()
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        paintSelect.strokeWidth =( (min(width, height) / 2f) - (min(width, height) / 2.6f) ) / 1.5f
    }

    override fun onDraw(canvas: Canvas) {
        val radiusInside = min(width, height) / 2.6f
        val radiusOutside = min(width, height) / 2f
        canvas.drawCircle(width / 2f, height / 2f, radiusOutside, paintColorSecond)
        canvas.drawCircle(width / 2f, height / 2f, radiusInside, paintColor)
        if (isSelectColor) {
            canvas.drawCircle(
                width / 2f,
                height / 2f,
                radiusOutside - (paintSelect.strokeWidth) / 2f,
                paintSelect
            )
        }
    }


}