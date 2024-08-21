package com.volio.vn.boom_project.draw.model.draw

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class DrawPath(
    val timeCreated:Long,
    val listPoint: List<DrawPoint>,
    var size: Float,
    val color: Int,
    var isErase: Boolean
):Parcelable