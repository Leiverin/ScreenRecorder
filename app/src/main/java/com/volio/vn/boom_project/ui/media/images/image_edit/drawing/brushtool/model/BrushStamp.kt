package com.volio.vn.boom_project.ui.media.images.image_edit.drawing.brushtool.model

import android.graphics.Bitmap

sealed class BrushStamp {
    class BitmapStamp(val stamp: Bitmap) : BrushStamp()
    object CircleStamp : BrushStamp()
    object OvalStamp : BrushStamp()
}
