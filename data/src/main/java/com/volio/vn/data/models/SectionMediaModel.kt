package com.volio.vn.data.models

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class SectionMediaModel(
    val id:String,
    val name:String,
    var mediaList:ArrayList<MediaModel>
):Parcelable