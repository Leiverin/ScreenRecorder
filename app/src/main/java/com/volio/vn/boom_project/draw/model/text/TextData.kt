package com.volio.vn.boom_project.draw.model.text

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class TextData(
    var timeCreated: Long = 0,
    var timeUpdate: Long = 0,
    var text: String = "",
    var centerPercentX: Float = 0.5f,
    var centerPercentY: Float = 0.5f,
    var scalePercentWidth: Float = 0.5f,
    var rotate: Float = 0f,
) : Parcelable {
    fun setData(textData: TextData) {
        timeUpdate = textData.timeUpdate
        text = textData.text
        centerPercentX = textData.centerPercentX
        centerPercentY = textData.centerPercentY
        scalePercentWidth = textData.scalePercentWidth
        rotate = textData.rotate
    }

    fun setCenterX(x: Float, viewWidth: Float) {
        centerPercentX = x / viewWidth
    }

    fun setCenterY(y: Float, viewHeight: Float) {
        centerPercentY = y / viewHeight
    }

    fun getCenterX(viewWidth: Float): Float {
        return centerPercentX * viewWidth
    }

    fun getCenterY(viewHeight: Float): Float {
        return centerPercentY * viewHeight
    }


}
