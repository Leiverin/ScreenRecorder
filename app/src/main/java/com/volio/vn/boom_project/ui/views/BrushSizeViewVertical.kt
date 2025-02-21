package com.volio.vn.boom_project.ui.views

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.intuit.sdp.R

class BrushSizeViewVertical @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private var spaceThumb = resources.getDimension(R.dimen._4sdp)
    private var borderBackgroundPath = resources.getDimension(R.dimen._2sdp)
    private var backgroundColor = Color.parseColor("#5944565B")
    private var thumbBackgroundColor = Color.parseColor("#FF6D00")
    private var padding = resources.getDimension(R.dimen._3sdp)
    private var thumbColor = Color.WHITE
    private var progress: Float = 0f
    private var path = Path()
    private var pathInside = Path()
    private var pathProgress = Path()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintBackground = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5944565B")
        maskFilter = BlurMaskFilter(12f, BlurMaskFilter.Blur.NORMAL)
    }
    private val paintShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = backgroundColor
        maskFilter = BlurMaskFilter(12f, BlurMaskFilter.Blur.INNER)
    }

    var updateProgress: (progress: Float) -> Unit = {}
    fun setProgress(value: Float) {
        progress = value
        postInvalidate()
    }

    @SuppressLint("DrawAllocation")
    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
    }

    override fun onDraw(canvas: Canvas) {
        canvas.save()
        drawBackground(canvas)
        drawProgress(canvas)
        drawThumb(canvas)
        canvas.restore()
    }

    private fun drawThumb(canvas: Canvas?) {
        val radius = width / 2f
        val cy = (height - radius) - (height - width) * progress
        paint.color = thumbBackgroundColor
        canvas?.drawCircle(width / 2f, cy, radius, paint)
        paint.color = thumbColor
        canvas?.drawCircle(width / 2f, cy, radius - spaceThumb, paint)
    }

    private fun drawBackground(canvas: Canvas) {
        val pointToArc = canvas.height / 10f
        // Path background
        path.rewind()
        path.moveTo(canvas.width / 2f, height.toFloat())
        path.lineTo(0f, pointToArc)
        path.arcTo(0f, 0f, width.toFloat(), pointToArc, -180f, 180f, false)

        // Path inside
        pathInside.rewind()
        pathInside.moveTo(canvas.width.toFloat() / 2, height.toFloat() - borderBackgroundPath)
        pathInside.lineTo(borderBackgroundPath, pointToArc)
        pathInside.arcTo(
            borderBackgroundPath,
            0f + borderBackgroundPath,
            canvas.width.toFloat() - borderBackgroundPath,
            pointToArc - borderBackgroundPath,
            -180f,
            180f,
            false
        )

        paint.color = Color.WHITE
        canvas.drawPath(path, paint)
        paint.color = backgroundColor
        canvas.drawPath(pathInside, paintShadow)
        canvas.drawPath(pathInside, paint)
    }

    private fun drawProgress(canvas: Canvas?) {
        val cy = (height - width * 0.5f) - (height - width) * progress
        pathProgress.rewind()
        pathProgress.moveTo(width / 2f, height.toFloat())
        pathProgress.lineTo((width * 0.5f) - (width * 0.5f * progress), cy)
        pathProgress.lineTo((width * 0.5f) + (width * 0.5f * progress), cy)
        pathProgress.close()
        paint.color = Color.WHITE
        canvas?.drawPath(pathProgress, paint)
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (event != null) {
            updateProgress(event.y)
            invalidate()
        }
        return true
    }

    private fun updateProgress(y: Float) {
        progress = (1 - (y - width / 2f) / (height - width))
        if (progress < 0) progress = 0f
        if (progress > 1) progress = 1f
        updateProgress.invoke(progress)
    }

}