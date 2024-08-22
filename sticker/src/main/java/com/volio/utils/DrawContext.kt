package com.volio.utils

import android.graphics.Bitmap
import android.graphics.Bitmap.Config.ARGB_8888
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.RectF
import com.volio.brushtool.BrushToolStatus
import com.volio.brushtool.state.DrawState

class DrawContext internal constructor(){

    private var nullableBrushToolBitmaps: BrushToolBitmaps? = null
        set(value) {
            require(value != null)
            field = value
        }
    var brushColor = 0xff2187bb.toInt()
    internal val brushToolBitmaps get() = nullableBrushToolBitmaps
    var transformation = Matrix()
    val hasDraw get() = nullableBrushToolBitmaps != null
    val drawWidth get() = brushToolBitmaps?.layerBitmap?.width
    val drawHeight get() = brushToolBitmaps?.layerBitmap?.height
    val state = DrawState(this)
    var brushToolStatus = BrushToolStatus()
    internal var backgroundColor = Color.DKGRAY

    fun setBrush(brush: Bitmap){
        nullableBrushToolBitmaps = BrushToolBitmaps.createFromDrawing(brush)
    }

    fun setBrush(drawingWidth: Int, drawingHeight: Int) = setBrush(Bitmap.createBitmap(drawingWidth, drawingHeight, ARGB_8888))

    internal fun resetTransformation(containerWidth: Int, containerHeight: Int) {
        transformation.setRectToRect(
            RectF(0F, 0F, drawWidth?.toFloat() ?: 0f, drawHeight?.toFloat() ?: 0f),
            RectF(0f, 0f, containerWidth.toFloat(), containerHeight.toFloat()),
            Matrix.ScaleToFit.CENTER,
        )
    }

}
