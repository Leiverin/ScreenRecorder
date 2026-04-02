package com.volio.vn.boom_project.extension

import android.annotation.SuppressLint
import android.content.Context
import android.media.ExifInterface
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import java.text.SimpleDateFormat
import java.util.Locale

@SuppressLint("DefaultLocale")
fun Long?.toTimeString(): String {
    if (this == null) return "null"
    val seconds = this.div(1000)
    val minutes = seconds.div(60)
    val hours = minutes.div(60)
    return String.format("%02d:%02d:%02d",hours, minutes, seconds)
}

fun Long?.getFormattedDuration(forceShowHours: Boolean = false): String {
    if (this == null) return "null"
    val sb = StringBuilder(8)
    val hours = this / 3600
    val minutes = this % 3600 / 60
    val seconds = this % 60

    if (this >= 3600) {
        sb.append(String.format(Locale.getDefault(), "%02d", hours)).append(":")
    } else if (forceShowHours) {
        sb.append("00:")
    }

    sb.append(String.format(Locale.getDefault(), "%02d", minutes))
    sb.append(":").append(String.format(Locale.getDefault(), "%02d", seconds))
    return sb.toString()
}

fun Long?.toSizeString(): String{
    if (this == null) return "null"
    val kb = this / 1024f
    val mb = kb / 1024f
    val gb = mb / 1024f
    return String.format("%.2f MB", mb)
}

fun Long?.toTimeFormat(pattern: String): String{
    val format = SimpleDateFormat(pattern, Locale.getDefault())
    return format.format(this)
}

fun Int.toOrientationString(context: Context?): String{
    context?.let {
        return when(this){
            ExifInterface.ORIENTATION_ROTATE_90 -> it.resources.getString(com.example.common.R.string.landscape)
            ExifInterface.ORIENTATION_ROTATE_180 -> it.resources.getString(com.example.common.R.string.portrait)
            ExifInterface.ORIENTATION_ROTATE_270 -> it.resources.getString(com.example.common.R.string.landscape)
            else -> it.resources.getString(com.example.common.R.string.portrait)
        }
    }
    return "Null"
}
fun String.toOrientationString(context: Context?): String{
    context?.let {
        return if (MMKVUtils.getListLandscape().contains(this)) context.resources.getString(com.example.common.R.string.landscape) else context.resources.getString(com.example.common.R.string.portrait)
    }
    return "null"
}