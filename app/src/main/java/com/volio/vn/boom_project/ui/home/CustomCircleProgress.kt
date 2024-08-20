package com.volio.vn.boom_project.ui.home

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.Log
import android.view.View
import com.volio.vn.boom_project.R


class CustomCircleProgress(context: Context?, attrs: AttributeSet?) : View(context, attrs) {
    val colorBackground = Color.parseColor("#FFA093")
    val colorProgress = Color.parseColor("#00E841")
    private var bgPaint:Paint = Paint()
    private var whitePaint:Paint = Paint()
    private var progressPaint:Paint = Paint()
    var g = 180f
    init {
        progressPaint.style = Paint.Style.STROKE
        progressPaint.isAntiAlias = true
        progressPaint.color = colorProgress
        progressPaint.strokeWidth = 12f
        bgPaint.color = colorBackground
        bgPaint.strokeWidth = 6f
        whitePaint.color = Color.WHITE
    }
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }
    @SuppressLint("DrawAllocation")
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawCircle((width/2).toFloat(), (height/2).toFloat(), (width/2).toFloat(), bgPaint)
        canvas.drawCircle((width/2).toFloat(), (height/2).toFloat(), (width/2-16).toFloat(), whitePaint)
        val radius = (height / 2).toFloat() - 8f
        val centerX = width / 2
        val centerY = height / 2
        var left = centerX - radius
        val top: Float = centerY - radius
        var right = centerX + radius
        val bottom: Float = centerY + radius
        val oval = RectF(left, top, right, bottom)
        canvas.drawArc(oval, -90f, g, false, progressPaint)
//        val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.ic_phone)
//        val w:Float = bitmap.width/3f
//        val h:Float = w*bitmap.height/bitmap.width
//        canvas.drawBitmap(bitmap, centerX-w/2f, centerY-h/2f, null)
    }
    fun setProgress(progress:Float){
        g = progress*360
        postInvalidate()
    }
}