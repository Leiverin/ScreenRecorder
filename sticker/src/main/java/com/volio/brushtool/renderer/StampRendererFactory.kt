package com.volio.brushtool.renderer

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import kotlin.math.roundToInt

internal class StampRendererFactory(
    private val destinationBitmap: Bitmap,
) {

    fun create(brushColor: Int): StampRenderer {
        val paint = Paint(Paint.DITHER_FLAG or Paint.ANTI_ALIAS_FLAG)
        paint.color = brushColor
        return OvalStampRenderer(
            destinationBitmap,
            lerp(1, 80, 0.7f),
            paint,
            45,
            0f,
        )
    }

    private fun Int.withAlpha(alpha: Float) = withAlpha((255 * alpha).roundToInt())

    private fun Int.withAlpha(alpha: Int): Int {
        return Color.argb(
            alpha,
            Color.red(this),
            Color.green(this),
            Color.blue(this),
        )
    }


    private fun lerp(a: Int, b: Int, t: Float) = (a + t * (b - a)).roundToInt()
}