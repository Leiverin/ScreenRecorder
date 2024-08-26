package com.volio.model.draw

import android.graphics.Color
import android.os.Parcelable
import com.volio.model.TypeDraw
import kotlinx.parcelize.Parcelize

@Parcelize
data class DrawPath(
    val timeCreated:Long = 0,
    val listPoint: List<DrawPoint>,
    var size: Float,
    val color: Int,
    var colorNeon: Int = Color.BLUE,
    var colorBrush: Int = Color.BLUE,
    var alpha: Float = 1f,
    var typeDraw: TypeDraw?,
):Parcelable