package com.volio.vn.boom_project.ui.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Region
import android.graphics.Shader
import android.os.Build
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView


class OutlineTextView : AppCompatTextView {
    private val mOutlinePaint = Paint()
    private val mOutlinePath = Path()
    private var mStrokeWidth = 0f

    constructor(context: Context) : super(context) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet? = null) : super(
        context, attrs
    ) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int) : super(
        context, attrs, 1
    ) {
        init()
    }

    private fun init() {
        mOutlinePaint.strokeWidth = 0f
        mOutlinePaint.style = Paint.Style.STROKE
        mOutlinePaint.color = Color.WHITE
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)

        val xOffset = layout.getLineLeft(0) + paddingLeft
        val baseline = (layout.getLineBaseline(0) + paddingTop).toFloat()
        paint.getTextPath(text.toString(), 0, text.length, xOffset, baseline, mOutlinePath)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (mStrokeWidth > 0) {
            canvas.save()
            // The following insures that we don't draw inside the characters.
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                canvas.clipPath(mOutlinePath, Region.Op.DIFFERENCE)
            } else {
                canvas.clipOutPath(mOutlinePath)
            }
            canvas.drawPath(mOutlinePath, mOutlinePaint)
            canvas.restore()
        }
    }

    fun setOutlineColor(color: Int) {
        mOutlinePaint.color = color
        postInvalidate()
    }

    fun setStrokeWidth(strokeWidth: Float) {
        mStrokeWidth = strokeWidth
        mOutlinePaint.strokeWidth = strokeWidth
        postInvalidate()
    }

    fun setGradientColor(startColor: Int, endColor: Int) {
        val shader = LinearGradient(
            0f, 0f, width.toFloat(), paint.textSize, intArrayOf(
                startColor,
                endColor
            ), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP
        )
        paint.shader = shader
        postInvalidate()
    }
}