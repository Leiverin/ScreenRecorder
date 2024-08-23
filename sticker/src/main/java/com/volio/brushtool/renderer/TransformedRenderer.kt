package com.volio.brushtool.renderer

import android.graphics.Canvas
import android.graphics.Matrix
import android.util.Log

internal class TransformedRenderer(
    private val matrix: Matrix,
    private val renderer: Renderer,
): Renderer {

    override fun renderer(canvas: Canvas) {
        canvas.save()
        canvas.setMatrix(matrix)
        renderer.renderer(canvas)
        canvas.restore()
    }

}
