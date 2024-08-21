package com.volio.vn.boom_project.draw.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix

object BitmapUtils {
    fun Bitmap.resize(width: Int, height: Int): Bitmap {
        val ratioBitmap = this.width.toFloat() / height
        val ratio = width.toFloat() / height
        val matrix = Matrix()
        var scale = 1f
        var tx = 0f
        var ty = 0f
        if (ratio < ratioBitmap) {
            scale = width.toFloat() / this.width
            ty = (height - scale * this.height) / 2f
        } else {
            scale = height.toFloat() / this.height
            tx = (width - scale * this.width) / 2f
        }
        matrix.setScale(scale, scale)
        matrix.postTranslate(tx, ty)
        val newBitmap = Bitmap.createBitmap(width, height, config)
        Canvas(newBitmap).apply {
            drawColor(Color.RED)
        }.drawBitmap(this, matrix, null)
        return newBitmap
    }
    fun Bitmap.resizeWidget(maxByteSize:Long):Bitmap{
        if (byteCount<maxByteSize) return this
        var scale = 1f
        while (true){
            if (width*height*scale*scale*4 < byteCount || scale <= 0.1f){
                break
            }
            scale -= 0.1f
        }
        return resize((width*scale).toInt(), (height*scale).toInt())
    }
}