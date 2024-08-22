package com.volio.model.text

import android.os.Parcelable
import android.util.Log
import com.volio.model.TypeStyleText
import kotlinx.parcelize.Parcelize

@Parcelize
data class TextData (
    var text: String = "",
    var color: Int = -1,
    var textSize: Float = 0f,
    var typeStyleText: TypeStyleText? = null,
    var font: String? = null,
    var backgroundColor: Int = -1,
    var timeCreated: Long = 0,
    var timeUpdated: Long = 0,
    var centerPercentX: Float = 0.5f,
    var centerPercentY: Float = 0.5f,
    var scalePercentWidth: Float = 0.5f,
    var rotate: Float = 0f
): Parcelable{

    fun setData(textData: TextData){
        this.text = textData.text
        this.color = textData.color
        this.textSize = textData.textSize
        this.font = textData.font
        this.typeStyleText = textData.typeStyleText
        this.backgroundColor = textData.backgroundColor
        this.timeCreated = textData.timeCreated
        this.timeUpdated = textData.timeUpdated
        this.centerPercentY = textData.centerPercentY
        this.centerPercentX = textData.centerPercentX
        this.scalePercentWidth = textData.scalePercentWidth
        this.rotate = textData.rotate
    }

    fun setPositionX(x: Float, width: Float){
        centerPercentX = x / width
    }

    fun getPositionX(width: Float): Float{
        return centerPercentX * width
    }

    fun setPositionY(y: Float, height: Float){
        centerPercentY = y / height
    }

    fun getPositionY(height: Float): Float{
        return centerPercentY * height
    }

}