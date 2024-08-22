package com.volio.vn.boom_project.ui.media.images.image_edit.views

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

class BrushSizeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private var spaceThumb = resources.getDimension(R.dimen._4sdp)
    private var borderBackgroundPath = resources.getDimension(R.dimen._2sdp)
    private var backgroundColor = Color.parseColor("#5944565B")
    private var thumbBackgroundColor = Color.parseColor("#FF472E")
    private var padding = resources.getDimension(R.dimen._3sdp)
    private var thumbColor = Color.WHITE
    private var progress: Float = 1f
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
        val radius = height / 2f
        val cy = (width - radius) - (width - height) * (1 - progress)
        paint.color = thumbBackgroundColor
        canvas?.drawCircle(cy, height / 2f, radius, paint)
        paint.color = thumbColor
        canvas?.drawCircle(cy, height / 2f, radius - spaceThumb, paint)
    }

    private fun drawBackground(canvas: Canvas?) {
        val pointToArc = width.toFloat() - (width / 10f)
        // Path background
        path.rewind()
        path.moveTo(0f, height.toFloat() / 2f)
        path.lineTo(pointToArc, 0f)
        path.arcTo(pointToArc, 0f, width.toFloat(), height.toFloat(), -90f, 180f, false)

        // Path inside
        pathInside.rewind()
        pathInside.moveTo(borderBackgroundPath, height.toFloat() / 2f)
        pathInside.lineTo(pointToArc, borderBackgroundPath)
        pathInside.arcTo(
            pointToArc + borderBackgroundPath,
            0f + borderBackgroundPath,
            width.toFloat() - borderBackgroundPath,
            height.toFloat() - borderBackgroundPath,
            -90f,
            180f,
            false
        )

        paint.color = Color.WHITE
        canvas?.drawPath(path, paint)
        paint.color = backgroundColor
        canvas?.drawPath(pathInside, paintShadow)
        canvas?.drawPath(pathInside, paint)
    }

    private fun drawProgress(canvas: Canvas?) {
        val cy = (width - height * 0.5f) - (width - height) * (1 - progress)
        pathProgress.rewind()
        pathProgress.moveTo(0f, height.toFloat() * 0.5f)
        pathProgress.lineTo(cy, (height.toFloat() * 0.5f) - ((height.toFloat() * 0.5f) * progress))
        pathProgress.lineTo(cy, (height.toFloat() * 0.5f) + ((height.toFloat() * 0.5f) * progress))
        pathProgress.close()
        paint.color = Color.WHITE
        canvas?.drawPath(pathProgress, paint)
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (event != null) {
            updateProgress(event.x)
            invalidate()
        }
        return true
    }

    private fun updateProgress(x: Float) {
        progress = (x - height / 2f) / (width - height)
        if (progress < 0) progress = 0f
        if (progress > 1) progress = 1f
        updateProgress.invoke(progress)
    }

}