package com.volio.vn.boom_project.ui.views

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.volio.vn.boom_project.R
import com.volio.vn.common.utils.dp
import kotlin.math.max
import kotlin.math.roundToInt

class ProgressSoundView @JvmOverloads constructor(
    context: Context?,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paintCircle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        context?.let {
            color = ContextCompat.getColor(context, R.color.color_FF6D00)
            style = Paint.Style.FILL
        }
    }
    private val paintStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        context?.let {
            color = ContextCompat.getColor(context, R.color.white)
            style = Paint.Style.STROKE
            strokeWidth = context.resources.getDimension(com.admob.ads.R.dimen._2sdp)
        }
    }
    private val paintBg = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        context?.let {
            color = ContextCompat.getColor(context, R.color.white)
            style = Paint.Style.FILL
        }
    }

    private var rectBg = RectF()
    private var rectProgress = RectF()

    private val padding = context?.resources?.getDimension(com.admob.ads.R.dimen._8sdp) ?: 8f.dp
    private val paddingDot = context?.resources?.getDimension(com.admob.ads.R.dimen._2sdp) ?: 2f.dp
    private var max = 200f
    private var progress = 0f
    private var dotCount = 4
    private var radiusCircle = 0f

    var onProgressChanged: (Int) -> Unit = {}
    private var enabledTouch = true

    fun setMax(max: Int) {
        this.max = max.toFloat()
    }

    fun enableTouch(isEnabled: Boolean) {
        this.enabledTouch = isEnabled
    }

    fun setProgress(progress: Float) {
        this.progress = progress
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (radiusCircle == 0f) {
            radiusCircle = height / 2f
        }
        drawBg(canvas)
        drawProgress(canvas)
        drawDots(canvas)
        drawCircle(canvas)
    }

    private fun drawBg(canvas: Canvas) {
        context?.let {
            rectBg.set(
                radiusCircle,
                padding,
                canvas.width.toFloat() - radiusCircle,
                canvas.height.toFloat() - padding
            )
            paintBg.color = ContextCompat.getColor(it, R.color.color_E1E1E1)
            canvas.drawRoundRect(rectBg, canvas.height / 2f, canvas.height / 2f, paintBg)
        }
    }

    private fun drawProgress(canvas: Canvas) {
        context?.let {
            val xPos = (progress / max) * canvas.width
            rectProgress.set(
                radiusCircle,
                padding,
                xPos - radiusCircle,
                canvas.height.toFloat() - padding
            )
            paintBg.color = ContextCompat.getColor(it, R.color.color_FF6D00)
            canvas.drawRoundRect(rectProgress, canvas.height / 2f, canvas.height / 2f, paintBg)
        }
    }

    private fun drawDots(canvas: Canvas) {
        val distance = canvas.width / dotCount
        for (i in 1 until dotCount) {
            canvas.drawCircle(
                (distance * i).toFloat(),
                canvas.height / 2f,
                (canvas.height - 2 * padding - paddingDot) / 2f,
                paintDot
            )
        }
    }

    private fun drawCircle(canvas: Canvas) {
        val xPos = max(radiusCircle, (progress / max) * (canvas.width - radiusCircle))
        canvas.drawCircle(xPos, canvas.height / 2f, radiusCircle, paintCircle)
        canvas.drawCircle(xPos, canvas.height / 2f, radiusCircle, paintStroke)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent?): Boolean {
        event?.let {
            if (enabledTouch) {
                if (it.x in 0f..width.toFloat()) {
                    val dx = it.x / width * max
                    when (it.action) {
                        MotionEvent.ACTION_DOWN -> {
                            setProgress(dx)
                            onProgressChanged.invoke(progress.roundToInt())
                        }

                        MotionEvent.ACTION_MOVE -> {
                            setProgress(dx)
                            onProgressChanged.invoke(progress.roundToInt())
                        }

                        MotionEvent.ACTION_UP -> {
                            setProgress(dx)
                            onProgressChanged.invoke(progress.roundToInt())
                        }

                        else -> return false
                    }
                }
            }
        }
        return true
    }

}