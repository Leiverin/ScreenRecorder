package com.volio.model.sticker

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class StickerData(
    var timeCreated: Long = 0,
    var timeUpdate: Long = 0,
    var pathImage: String = "",
    var centerPercentX: Float = 0.5f,
    var centerPercentY: Float = 0.5f,
    var scalePercentWidth: Float = 0.5f,
    var rotate: Float = 0f,
    var isBase64: Boolean =  false,
) : Parcelable {

    fun setData(stickerData: StickerData) {
        timeUpdate = stickerData.timeUpdate
        pathImage = stickerData.pathImage
        centerPercentX = stickerData.centerPercentX
        centerPercentY = stickerData.centerPercentY
        scalePercentWidth = stickerData.scalePercentWidth
        rotate = stickerData.rotate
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
