package com.volio.brushtool.renderer

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.util.Log

internal class RectRenderer(
    private val rect: Rect,
    color: Int,
): Renderer {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).apply {
        this.color = Color.BLUE
    }

    override fun renderer(canvas: Canvas) {
//        canvas.drawRect(rect, paint)
    }

}