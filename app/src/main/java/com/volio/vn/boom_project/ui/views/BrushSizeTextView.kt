package com.volio.vn.boom_project.ui.media.images.image_edit.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.intuit.sdp.R

class BrushSizeTextView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private var spaceThumb = resources.getDimension(R.dimen._3sdp)
    private var backgroundColor = Color.parseColor("#FFFFFF")
    private var thumbBackgroundColor = Color.parseColor("#0BFAC1")
    private var thumbColor = Color.WHITE
    private var progress: Float = 1f
    private var path = Path()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    var updateProgress: (progress: Float) -> Unit = {}
    fun setProgress(value: Float) {
        progress = value
        postInvalidate()
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        path.moveTo(0f, width / 2f)
        path.lineTo(width.toFloat(), width / 2f)
        path.lineTo(width / 2f, height - width / 2f)
        path.close()
    }

    override fun onDraw(canvas: Canvas) {
        val cy = (height - width / 2f) - (height - width) * progress
        paint.color = backgroundColor
        canvas.drawPath(path, paint)
        paint.color = thumbBackgroundColor
        canvas.drawCircle(width / 2f, cy, width / 2f, paint)
        paint.color = thumbColor
        canvas.drawCircle(width / 2f, cy, width / 2f - spaceThumb, paint)
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (event != null) {
            updateProgress(event.y)
            invalidate()
        }
        return true
    }

    private fun updateProgress(y: Float) {
        progress = 1f - (y - width / 2f) / (height - width)
        if (progress < 0) progress = 0f
        if (progress > 1) progress = 1f
        updateProgress.invoke(progress)
    }

}