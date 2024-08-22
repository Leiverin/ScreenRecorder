package com.volio.model

import android.os.Parcelable
import com.volio.model.draw.DrawPath
import com.volio.model.sticker.StickerData
import com.volio.model.text.TextData
import kotlinx.parcelize.Parcelize

@Parcelize
data class Data(
    var timeUpdate: Long = 0,
    val listPath: MutableList<DrawPath> = mutableListOf(),
    val listSticker: MutableList<StickerData> = mutableListOf(),
    val listText: MutableList<TextData> = mutableListOf(),
    var lastTimeClearPath: Long = 0,
    var listRemote: MutableList<Long> = mutableListOf(),
    var background: String? = ""
) : Parcelable {
    fun copy(): Data {
        return Data(
            timeUpdate,
            listPath.toMutableList(),
            listSticker.toMutableList(),
            listText.toMutableList(),
            lastTimeClearPath,
            listRemote.toMutableList(),
            background
        )
    }
}