package com.volio.vn.data.models

import android.annotation.SuppressLint
import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import java.text.SimpleDateFormat
import java.time.format.DateTimeFormatter
import java.util.Date

@Parcelize
data class MediaModel(
    var id: Long = 0,
    val name: String,
    val uri: String,
    var path: String,
    var timeCreated: Long,
    val size: Long,
    var typeFile: Int,
    val duration: Long,
    val orientation: Int
) : Parcelable {
    companion object {
        const val PHOTO = 0
        const val VIDEO = 1

        const val IS_VIDEO = 1
        const val IS_IMAGE = 2
        const val IS_ALL = 3
    }
    @SuppressLint("SimpleDateFormat")
    fun getDate():String{
        val format = SimpleDateFormat("dd/MM/yyyy")
        return format.format(Date(timeCreated))
    }
    override fun equals(other: Any?): Boolean {
        other ?: return false
        return if (other !is MediaModel) {
            false
        } else {
            name == other.name && path == other.path && duration == other.duration
        }
    }

    override fun hashCode(): Int {
        return name.hashCode() + path.hashCode() + duration.hashCode()
    }



    var idDrive: String? = null
}