package com.volio.vn.boom_project.draw.model

import android.os.Parcelable
import com.volio.vn.boom_project.draw.model.draw.DrawPath
import com.volio.vn.boom_project.draw.model.text.TextData
import kotlinx.parcelize.Parcelize

@Parcelize
data class Data(
    var timeUpdate: Long=0,
    val listPath: MutableList<DrawPath> = mutableListOf(),
    val listText: MutableList<TextData> = mutableListOf(),
    var lastTimeClearPath: Long = 0,
    var listRemote: MutableList<Long> = mutableListOf()
) : Parcelable {
    fun copy(): Data {
        return Data(
            timeUpdate,
            listPath.toMutableList(),
            listText.toMutableList(),
            lastTimeClearPath,
            listRemote.toMutableList()
        )
    }
}