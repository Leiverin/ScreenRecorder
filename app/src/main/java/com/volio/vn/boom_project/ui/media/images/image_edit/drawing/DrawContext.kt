package com.volio.vn.boom_project.ui.media.images.image_edit.drawing

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.RectF
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.actions.ChangeBackgroundAction
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.actions.ClearAction
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.brushtool.BrushToolBitmaps
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.brushtool.BrushToolStatus
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.brushtool.model.BrushConfig
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.renderer.DrawRendererFactory
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.state.DrawState

class DrawContext {

    private var nullableBrushToolBitmaps: BrushToolBitmaps? = null
        set(value) {
            require(value != null)
            field = value
        }
    internal val brushToolBitmaps get() = nullableBrushToolBitmaps!!
    var brushToolStatus = BrushToolStatus()
    val hasRasm get() = nullableBrushToolBitmaps != null
    val rasmWidth get() = brushToolBitmaps.layerBitmap.width
    val rasmHeight get() = brushToolBitmaps.layerBitmap.height
    val state = DrawState(this)
    val transformation = Matrix()
    var brushConfig = BrushConfig()
    var brushColor = 0xff2187bb.toInt()
    var rotationEnabled = false
    internal var backgroundColor = -1

    fun setDraw(
        drawingWidth: Int,
        drawingHeight: Int,
    ) = setDraw(Bitmap.createBitmap(drawingWidth, drawingHeight, Bitmap.Config.ARGB_8888))

    private fun setDraw(draw: Bitmap) {
        nullableBrushToolBitmaps = BrushToolBitmaps.createFromDrawing(draw)
        state.reset()
    }

    fun exportDraw(): Bitmap {
        val draw = Bitmap.createBitmap(rasmWidth, rasmHeight, Bitmap.Config.ARGB_8888)
        val drawRenderer = DrawRendererFactory().createOffscreenRenderer(this)
        drawRenderer.render(Canvas(draw))
        return draw
    }

    fun clear() {
        state.update(
            ClearAction(),
        )
    }

    fun setBackgroundColor(color: Int) {
        state.update(
            ChangeBackgroundAction(color),
        )
    }

    internal fun resetTransformation(containerWidth: Int, containerHeight: Int) {
        transformation.setRectToRect(
            RectF(0F, 0F, rasmWidth.toFloat(), rasmHeight.toFloat()),
            RectF(0f, 0f, containerWidth.toFloat(), containerHeight.toFloat()),
            Matrix.ScaleToFit.CENTER,
        )
    }

}