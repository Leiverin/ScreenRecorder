package com.volio.vn.data.models

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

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
) : Parcelable {
    companion object {
        const val PHOTO = 0
        const val VIDEO = 1

        const val IS_VIDEO = 1
        const val IS_IMAGE = 2
        const val IS_ALL = 3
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